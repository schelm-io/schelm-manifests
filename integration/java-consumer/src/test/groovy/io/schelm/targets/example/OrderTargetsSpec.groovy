// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper
import io.schelm.manifests.kubernetes.configuration.ConfigMap
import io.schelm.manifests.strimzi.user.KafkaUser
import io.schelm.manifests.strimzi.user.KafkaUserAclOperation
import io.schelm.manifests.strimzi.user.KafkaUserSpecAuthentication
import io.schelm.targets.TargetWire
import io.schelm.targets.PresenceState
import io.schelm.targets.yaml.TargetYamlBackend
import spock.lang.Issue
import spock.lang.See
import spock.lang.Specification
import spock.lang.Tag

class OrderTargetsSpec extends Specification {
    def 'ConfigMap map presence copy and actual backend output retain the existing runtime configuration'() {
        given:
        def donor = ConfigMap.Create.With {
            metadata { name 'order-runtime' }
            data([EMPTY:'', FEATURE:'false', COUNT:'0'])
        }
        def copied = ConfigMap.Create.With { copyFrom donor; emptyData() }
        def absent = ConfigMap.Create.With { copyFrom donor; omitData() }

        expect:
        TargetWire.document(donor).data == [EMPTY:'', FEATURE:'false', COUNT:'0']
        TargetWire.document(copied).data == [:]
        !TargetWire.document(absent).containsKey('data')
        TargetWire.presence(absent, 'data') == PresenceState.ABSENT
        export('configmap', donor)
    }

    @Tag("documentary")
    @See("https://github.com/schelm-io/schelm-manifests/blob/main/docs/authoring-style.md#store-serialized-application-yaml")
    @Issue("https://github.com/schelm-io/schelm-manifests/issues/4")
    def 'store serialized application YAML with its final newline'() {
        given:
        String applicationYaml = 'server:\n  port: 8080\n'
        def entry = ConfigMap.Create.With {
            metadata { name 'inventory-settings' }
            dataEntry('application.yaml', applicationYaml)
        }
        def wholeMap = ConfigMap.Create.With {
            metadata { name 'inventory-settings' }
            data(['application.yaml': applicationYaml])
        }
        def backend = new TargetYamlBackend()
        def yaml = new YAMLMapper()

        expect:
        TargetWire.document(entry) == TargetWire.document(wholeMap)
        String entryYaml = backend.render(entry).first().content()
        entryYaml == backend.render(wholeMap).first().content()
        yaml.readValue(entryYaml, Map) == [
            apiVersion: 'v1', kind: 'ConfigMap', metadata: [name: 'inventory-settings'],
            data: ['application.yaml': applicationYaml]
        ]
    }

    def 'ConfigMap copies and templates inherit payload while projecting intrinsic identity'() {
        given:
        def donor = ConfigMap.Create.With { data([mode: 'test']) }
        def defaults = ConfigMap.Template.Create { data([mode: 'test']) }

        when:
        def copied = ConfigMap.Create.With { copyFrom donor; dataEntry 'extra', 'on' }
        def materialized = ConfigMap.Template.With(defaults) { ConfigMap.Create.With {} }

        then:
        TargetWire.document(materialized) == TargetWire.document(donor)
        TargetWire.document(copied) == [apiVersion: 'v1', data: [mode: 'test', extra: 'on'], kind: 'ConfigMap']
        TargetWire.document(copied).keySet().toList() == ['apiVersion', 'data', 'kind']
        TargetWire.presence(materialized, 'data') == PresenceState.VALUE
    }

    def 'ConfigMap named arguments and structured input reject removed identity key #field'() {
        when:
        create([(field): value])

        then:
        def failure = thrown(Exception)
        failure.message.contains(field)

        where:
        field        | value         | create
        'kind'       | 'ConfigMap'   | { ConfigMap.Create.With(it) }
        'apiVersion' | 'v1'          | { ConfigMap.Create.With(it) }
        'kind'       | 'Deployment' | { ConfigMap.Create.FromStruct(it) }
        'apiVersion' | 'wrong/v2'    | { ConfigMap.Create.FromStruct(it) }
    }

    def 'ConfigMap dataEntry keeps other entries while data replaces the map'() {
        given:
        def entry = ConfigMap.Create.With {
            data([mode: 'production', 'application.yaml': 'old'])
            dataEntry('application.yaml', 'new')
        }
        def wholeMap = ConfigMap.Create.With {
            data([mode: 'production', 'application.yaml': 'old'])
            data(['application.yaml': 'new'])
        }

        expect:
        TargetWire.document(entry).data == [mode: 'production', 'application.yaml': 'new']
        TargetWire.document(wholeMap).data == ['application.yaml': 'new']
    }

    def 'KafkaUser nested ACL and optional secret references survive public factory copy and YAML serialization'() {
        given:
        def target = KafkaUser.Create.With {
            metadata { name 'orders'; labels(['strimzi.io/cluster':'shared']); annotations([owner:'ops']) }
            spec {
                authentication {
                    type 'scram-sha-512'
                    password { valueFrom { secretKeyRef { name 'orders-password'; key 'password' } } }
                }
                authorization {
                    type 'simple'
                    acls { acl {
                        resource { type 'topic'; name 'orders'; patternType 'literal' }
                        operations { operation KafkaUserAclOperation.Read; operation KafkaUserAclOperation.Describe }
                        host '*'
                    } }
                }
            }
        }
        def copy = KafkaUser.Create.With { copyFrom target }

        expect:
        TargetWire.document(copy) == TargetWire.document(target)
        TargetWire.document(copy).spec.authorization.acls[0].operations == ['Read', 'Describe']
        export('kafkauser', target)
    }

    def 'selected enum and nonnullable values reject illegal authoring'() {
        when:
        KafkaUserSpecAuthentication.Create.With { type 'none' }
        then:
        def invalidEnum = thrown(IllegalArgumentException)
        invalidEnum.message.contains('unsupported value')

        when:
        ConfigMap.Create.With { data(null) }
        then:
        thrown(IllegalArgumentException)
    }

    private static boolean export(String name, Object target) {
        File destination = new File(System.getProperty('targets.root'), "integration/java-consumer/build/rendered/order-targets/${name}.yaml")
        destination.parentFile.mkdirs()
        destination.text = new TargetYamlBackend().render(target).first().content()
        destination.isFile()
    }
}
