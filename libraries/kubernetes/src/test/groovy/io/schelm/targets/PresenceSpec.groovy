// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import groovy.transform.CompileStatic
import io.schelm.manifests.kubernetes.*
import io.schelm.targets.semantics.*
import org.codehaus.groovy.control.CompilerConfiguration
import org.codehaus.groovy.control.MultipleCompilationErrorsException
import spock.lang.Specification
import spock.lang.Unroll

class PresenceSpec extends Specification {
    def 'valid field names matching un-emitted scalar and object empty operations compile and render'() {
        given:
        def target = SemanticProbe.Create.With {
            apiVersion 'research.schelm.test/v1'; kind 'SemanticProbe'
            emptySpec 'root'
            spec { externalName 'x'; enabled false; count 0; emptyCount 'child' }
        }
        expect:
        TargetWire.document(target) == [apiVersion:'research.schelm.test/v1', kind:'SemanticProbe', emptySpec:'root', spec:['external-name':'x', enabled:false, count:BigInteger.ZERO, emptyCount:'child']]
    }

    @Unroll
    def 'generated integer operations accept #supplied.class.simpleName through dynamic and typed Number calls'(Number supplied) {
        given:
        def dynamic = DeploymentSpec.Create.With { replicas supplied }
        def typed = typedNumber(supplied)
        expect:
        dynamic.replicas == 7
        typed.replicas == 7
        dynamic.replicas instanceof Integer
        typed.replicas instanceof Integer
        where:
        supplied << [Byte.valueOf((byte)7), Short.valueOf((short)7), 7, 7L, 7G]
    }

    def 'revisionHistoryLimit keeps an explicit zero and container resources keep quantity strings'() {
        given:
        def spec = DeploymentSpec.Create.With { revisionHistoryLimit 0 }
        def container = Container.Create.With { resources { requests cpu: '250m', memory: '256Mi'; limits cpu: '1' } }
        expect:
        spec.revisionHistoryLimit == 0
        container.resources.requests == [cpu: '250m', memory: '256Mi']
        container.resources.limits == [cpu: '1']
    }

    def 'secretKeyRef optional distinguishes false from omission'() {
        given:
        def explicitFalse = SecretKeySelector.Create.With { name 's'; key 'k'; optional false }
        def explicitTrue = SecretKeySelector.Create.With { name 's'; key 'k'; optional true }
        def omitted = SecretKeySelector.Create.With { name 's'; key 'k' }
        def reset = SecretKeySelector.Create.With { name 's'; key 'k'; optional true; omitOptional() }
        expect:
        explicitFalse.optional == false
        explicitTrue.optional == true
        omitted.optional == null
        reset.optional == null
    }

    def 'empty requests are written while omitted requests stay absent, and the stored maps are independent copies'() {
        given:
        Map supplied = [cpu: '250m']
        def empty = ResourceRequirements.Create.With { emptyRequests(); limits cpu: '1' }
        def omitted = ResourceRequirements.Create.With { limits cpu: '1' }
        def sized = ResourceRequirements.Create.With { requests supplied }
        def donor = ResourceRequirements.Create.With { requests cpu: '100m' }
        def copy = ResourceRequirements.Create.With { copyFrom donor; requestsEntry 'memory', 'copy-only' }

        when:
        supplied.cpu = 'changed'

        then:
        empty.requests == [:]
        omitted.requests == null
        sized.requests == [cpu: '250m']
        copy.requests == [cpu: '100m', memory: 'copy-only']
        donor.requests == [cpu: '100m']
    }

    def 'a Secret selector without its key is rejected when the resource is exported'() {
        given:
        def deployment = Deployment.Create.With {
            apiVersion 'apps/v1'; kind 'Deployment'
            metadata { name 'sample' }
            spec {
                selector { matchLabel 'app', 'sample' }
                template { spec { containers { container {
                    name 'app'
                    env { entry { name 'TOKEN'; valueFrom { secretKeyRef { name 'credentials' } } } }
                } } } }
            }
        }

        when:
        TargetWire.document(deployment)
        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('secretKeyRef/key')
        failure.message.contains('required field is absent')
    }

    @CompileStatic
    private static DeploymentSpec typedNumber(Number supplied) {
        DeploymentSpec.Create.With { replicas supplied }
    }

    def 'copying a complete snapshot replaces existing empty and absent payloads'() {
        given:
        def empty = SemanticProbeSpec.Create.With {
            externalName 'empty'; enabled false; count 0
            emptyLabels(); emptyItems()
        }
        def absent = SemanticProbeSpec.Create.With {
            externalName 'absent'; enabled false; count 0
        }
        def replaced = SemanticProbeSpec.Create.With {
            label 'before', 'x'; items { item 'before' }; nullable 'before'
            copyFrom empty
        }
        def removed = SemanticProbeSpec.Create.With {
            label 'before', 'x'; items { item 'before' }; nullable 'before'
            copyFrom absent
        }
        expect:
        TargetWire.document(replaced) == ['external-name':'empty', enabled:false, count:BigInteger.ZERO, labels:[:], items:[]]
        TargetWire.document(removed) == ['external-name':'absent', enabled:false, count:BigInteger.ZERO]
        removed.nullableSlot == null
    }

    def 'nullable fixture output is exported for independent original schema validation'() {
        given:
        def target = SemanticProbe.Create.With {
            apiVersion 'research.schelm.test/v1'; kind 'SemanticProbe'
            spec {
                externalName 'wide'; enabled false; count new BigInteger('18446744073709551616')
                mode SemanticProbeSpecMode.V0; nullable(null); emptyLabels(); emptyItems()
            }
        }
        when:
        def file = new File('build/rendered/semantic.json')
        file.parentFile.mkdirs()
        new com.fasterxml.jackson.databind.ObjectMapper().writeValue(file, TargetWire.document(target))
        then:
        file.isFile()
    }

    def 'completed target preserves false zero empty values nullable value and external spellings'() {
        given:
        def target = SemanticProbe.Create.With {
            apiVersion 'research.schelm.test/v1'
            kind 'SemanticProbe'
            spec {
                externalName 'selected'
                enabled false
                count BigInteger.ZERO
                mode SemanticProbeSpecMode.V0
                nullable(null)
                labels([:])
                items {}
                opaque 'nested/key', [values: [0, false, null], nullable: null]
            }
        }

        when:
        Map document = TargetWire.document(target)

        then:
        document.spec == ['external-name': 'selected', enabled: false, count: BigInteger.ZERO,
                          mode: 'fast-mode', nullable: null, labels: [:], items: [],
                          opaque: ['nested/key': [values: [0, false, null], nullable: null]]]
        TargetWire.presence(target.spec, 'enabled') == PresenceState.VALUE
        TargetWire.presence(target.spec, 'count') == PresenceState.VALUE
        TargetWire.presence(target.spec, 'nullable') == PresenceState.NULL
        TargetWire.presence(target.spec, 'labels') == PresenceState.VALUE
        TargetWire.presence(target.spec, 'items') == PresenceState.VALUE
    }

    def 'unassigned optional fields stay absent and unformatted integer is not narrowed to int32'() {
        given:
        BigInteger wide = new BigInteger('18446744073709551616')
        def target = SemanticProbeSpec.Create.With {
            externalName 'wide'
            enabled false
            count wide
        }

        expect:
        TargetWire.document(target) == ['external-name': 'wide', enabled: false, count: wide]
        TargetWire.presence(target, 'nullable') == PresenceState.ABSENT
        TargetWire.presence(target, 'labels') == PresenceState.ABSENT
        TargetWire.presence(target, 'items') == PresenceState.ABSENT
        target.count == wide
    }

    def 'copy reset omit and list append retain state without changing the finished donor'() {
        given:
        def donor = SemanticProbeSpec.Create.With {
            externalName 'donor'
            enabled false
            count BigInteger.ZERO
            nullable 'old'
            label 'old', 'entry'
            items { item 'first' }
        }
        Map original = TargetWire.document(donor)

        when:
        def reset = SemanticProbeSpec.Create.With {
            copyFrom donor
            nullNullable()
            emptyLabels()
            emptyItems()
        }
        def omitted = SemanticProbeSpec.Create.With {
            copyFrom reset
            omitNullable()
            omitLabels()
            omitItems()
        }
        def appended = SemanticProbeSpec.Create.With {
            copyFrom donor
            items { item 'second' }
        }
        def resetAndAppended = SemanticProbeSpec.Create.With {
            copyFrom donor
            emptyItems()
            items { item 'replacement' }
            nullable 'new'
        }

        then:
        TargetWire.document(reset) == ['external-name': 'donor', enabled: false, count: BigInteger.ZERO,
                                      nullable: null, labels: [:], items: []]
        TargetWire.presence(reset, 'nullable') == PresenceState.NULL
        TargetWire.document(omitted) == ['external-name': 'donor', enabled: false, count: BigInteger.ZERO]
        ['nullable', 'labels', 'items'].every { TargetWire.presence(omitted, it) == PresenceState.ABSENT }
        TargetWire.document(appended).items == ['first', 'second']
        TargetWire.document(resetAndAppended).items == ['replacement']
        TargetWire.document(resetAndAppended).nullable == 'new'
        TargetWire.document(donor) == original
        TargetWire.presence(donor, 'nullable') == PresenceState.VALUE

        when:
        donor.labels.put('later', 'mutation')
        then:
        thrown(UnsupportedOperationException)

        when:
        donor.items.add('mutation')
        then:
        thrown(UnsupportedOperationException)
        TargetWire.document(donor) == original
    }

    @Unroll
    def 'production nonnullable field rejects #label'() {
        when:
        action.call()
        then:
        def failure = thrown(Exception)
        messages(failure).contains(path)
        messages(failure).contains('not nullable')

        where:
        label                 | action                                                   | path
        'Deployment metadata' | { Deployment.Create.With { metadata(null) } }            | '/Deployment/metadata'
        'Deployment replicas' | { DeploymentSpec.Create.With { nullReplicas() } }         | '/Deployment/spec/replicas'
        'Deployment history'  | { DeploymentSpec.Create.With { nullRevisionHistoryLimit() } } | '/Deployment/spec/revisionHistoryLimit'
        'Deployment account'  | { PodSpec.Create.With { nullServiceAccountName() } }      | '/Deployment/spec/template/spec/serviceAccountName'
        'container list'      | { PodSpec.Create.With { containers(null) } } | '/definitions/io.k8s.api.core.v1.PodSpec/properties/containers'
    }

    @Unroll
    def 'dynamic integer operation rejects #supplied before narrowing into int32'() {
        when:
        DeploymentSpec.Create.With { replicas supplied }
        then:
        def failure = thrown(Exception)
        messages(failure).contains('/Deployment/spec/replicas')
        messages(failure).contains('outside int32 range')

        where:
        supplied << [2147483648G, 4294967296G, -2147483649G]
    }

    @Unroll
    def 'integer fields reject decimal number #supplied rather than truncating it'() {
        when:
        SemanticProbeSpec.Create.With { count supplied }
        then:
        def failure = thrown(Exception)
        messages(failure).contains('/SemanticProbe/spec/count')
        messages(failure).contains('expected integral JVM number')

        where:
        supplied << [1.5G, 1.0d]
    }

    def 'requiredness is checked using presence even after false was explicitly omitted'() {
        given:
        def target = SemanticProbeSpec.Create.With {
            externalName 'required'
            enabled false
            count BigInteger.ZERO
            omitEnabled()
        }

        when:
        TargetWire.document(target)
        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('/enabled: required field is absent')
        failure.message.contains('/SemanticProbe/spec/enabled')
    }

    def 'null in typed scalar map fails at the wire boundary'() {
        given:
        def target = DeploymentMetadata.Create.With { label 'null/value', null }
        when:
        TargetWire.document(target)
        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('/labels/null~1value: null collection/object value is not allowed')
    }

    @Unroll
    def 'static compiler rejects invalid generated #label contract'() {
        given:
        CompilerConfiguration configuration = new CompilerConfiguration()
        configuration.warningLevel = 0
        GroovyClassLoader loader = new GroovyClassLoader(getClass().classLoader, configuration)

        when:
        loader.parseClass('''
            import groovy.transform.CompileStatic
            import groovy.transform.CompileStatic
import io.schelm.manifests.kubernetes.*
            import io.schelm.targets.semantics.*
            @CompileStatic
            class InvalidAuthoring {
                static Object build() { ''' + expression + ''' }
            }
        ''', 'InvalidAuthoring.groovy')

        then:
        def failure = thrown(MultipleCompilationErrorsException)
        failure.message.contains(diagnostic)

        cleanup:
        loader.close()

        where:
        label           | expression                                                                            | diagnostic
        'field'         | 'Deployment.Create.With { metadtaa { name "bad" } }'                                 | 'metadtaa'
        'nested type'   | 'Deployment.Create.With { spec { replicas "three" } }'                                | 'replicas'
        'enum argument' | 'SemanticProbeSpec.Create.With { mode "fast-mode" }'                                  | 'mode'
        'enum constant' | 'SemanticProbeSpec.Create.With { mode SemanticProbeSpecMode.NOT_A_TOKEN }'              | 'NOT_A_TOKEN'
    }

    private static String messages(Throwable failure) {
        List<String> result = []
        for (Throwable current = failure; current != null; current = current.cause) result.add(current.message ?: '')
        result.join('\n')
    }
}
