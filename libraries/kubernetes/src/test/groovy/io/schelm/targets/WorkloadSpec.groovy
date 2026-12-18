// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import io.schelm.manifests.kubernetes.networking.ServicePort
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.DeploymentSpec
import io.schelm.manifests.kubernetes.workload.PodSpec
import groovy.transform.CompileStatic
import spock.lang.Issue
import spock.lang.See
import spock.lang.Specification
import spock.lang.Tag
import spock.lang.Unroll

class WorkloadSpec extends Specification {
    @Tag("documentary")
    @See("https://github.com/schelm-io/schelm-manifests/blob/main/docs/authoring-style.md#match-a-deployments-pod-labels")
    @Issue("https://github.com/schelm-io/schelm-manifests/issues/4")
    def 'match Deployment Pod identity and keep decorative labels'() {
        given:
        Map<String, String> identity = [app: 'inventory', component: 'web']
        def deployment = Deployment.Create.With {
            apiVersion 'apps/v1'
            kind 'Deployment'
            metadata { name 'inventory' }
            spec {
                template { metadata { label 'track', 'stable' } }
                matchPodLabels(identity)
                template {
                    metadata { label 'version', '1.2.0' }
                    spec { containers { container { name 'app'; image 'example/inventory:1' } } }
                }
            }
        }

        expect:
        TargetWire.document(deployment) == [
            apiVersion: 'apps/v1', kind: 'Deployment', metadata: [name: 'inventory'],
            spec: [
                selector: [matchLabels: identity],
                template: [
                    metadata: [labels: [track: 'stable', app: 'inventory', component: 'web', version: '1.2.0']],
                    spec: [containers: [[name: 'app', image: 'example/inventory:1']]]
                ]
            ]
        ]
    }

    def 'matchPodLabels can run before decoration and repeat after it'() {
        given:
        Map<String, String> identity = [app: 'inventory']
        def spec = DeploymentSpec.Create.With {
            matchPodLabels(identity)
            template { metadata { label 'track', 'stable' } }
            matchPodLabels(identity)
        }

        expect:
        TargetWire.document(spec) == [
            selector: [matchLabels: identity],
            template: [metadata: [labels: [app: 'inventory', track: 'stable']]]
        ]
    }

    def 'matchPodLabels fills empty equality labels and retains explicitly empty expressions'() {
        given:
        def spec = DeploymentSpec.Create.With {
            selector { emptyMatchLabels(); emptyMatchExpressions() }
            template { metadata { label 'app', 'inventory' } }
            matchPodLabels app: 'inventory'
        }
        def updated = DeploymentSpec.Create.With {
            copyFrom spec
            template { metadata { labels([maintenance: 'true']) } }
        }

        expect:
        TargetWire.document(spec) == [
            selector: [matchLabels: [app: 'inventory'], matchExpressions: []],
            template: [metadata: [labels: [app: 'inventory']]]
        ]
        TargetWire.document(updated).template.metadata.labels == [maintenance: 'true']
    }

    @Unroll
    def 'matchPodLabels rejects identity #identity without changing either populated branch'() {
        given:
        IllegalArgumentException failure = null
        def spec = DeploymentSpec.Create.With {
            selector { matchLabel 'app', 'inventory' }
            template { metadata { label 'track', 'stable' } }
            try {
                matchPodLabels(identity)
            } catch (IllegalArgumentException ex) {
                failure = ex
            }
        }

        expect:
        failure.message.contains(message)
        TargetWire.document(spec) == [
            selector: [matchLabels: [app: 'inventory']],
            template: [metadata: [labels: [track: 'stable']]]
        ]

        where:
        identity                           | message
        null                               | 'nonempty identity map'
        [:]                                | 'nonempty identity map'
        [app: 'inventory', (1): 'invalid'] | 'String keys'
        [app: 'inventory', (null): 'bad']  | 'String keys'
        [app: 'inventory', component: 1]   | 'non-null String values'
        [app: 'inventory', component: null] | 'non-null String values'
    }

    @Unroll
    def 'matchPodLabels rejects #conflict before writing either branch'() {
        given:
        def original = DeploymentSpec.Create.With {
            selector {
                matchLabels(existingSelector)
                if (expression) {
                    matchExpressions { matchExpressionsItem { key 'track'; operator 'Exists' } }
                }
            }
            template { metadata { labels(existingPodLabels) } }
        }
        Map before = TargetWire.document(original)
        IllegalArgumentException failure = null
        def spec = DeploymentSpec.Create.With {
            copyFrom original
            try {
                matchPodLabels(app: 'inventory')
            } catch (IllegalArgumentException ex) {
                failure = ex
            }
        }

        expect:
        failure.message.contains(conflict)
        TargetWire.document(spec) == before

        where:
        existingSelector                   | expression | existingPodLabels                  | conflict
        [app: 'other']                     | false      | [track: 'stable']                  | 'selector.matchLabels'
        [app: 'inventory', tier: 'web']     | false      | [track: 'stable']                  | 'selector.matchLabels'
        [:]                                | true       | [track: 'stable']                  | 'selector.matchExpressions'
        [:]                                | false      | [track: 'stable', app: 'other']    | "Pod label 'app'"
    }

    @Unroll
    def 'IntOrString accepts #supplied with exact scalar wire meaning through the approved Builder API'() {
        given:
        def target = ServicePort.Create.With { port 80; targetPort supplied }
        expect:
        TargetWire.document(target) == [port:80, targetPort:supplied]
        target.targetPort instanceof IntOrString
        TargetWire.document(target).targetPort.class == supplied.class
        where:
        supplied << [8080, 'http', '8080']
    }

    @CompileStatic
    private static ServicePort typed(Number value) {
        ServicePort.Create.With { port 80; targetPort value }
    }

    def 'IntOrString integer conversion and copy omit reset preserve immutable donor and presence'() {
        given:
        def donor = typed(8080G)
        def copied = ServicePort.Create.With { copyFrom donor; targetPort 'http' }
        def omitted = ServicePort.Create.With { copyFrom donor; omitTargetPort() }
        expect:
        TargetWire.document(donor) == [port:80, targetPort:8080]
        TargetWire.document(copied) == [port:80, targetPort:'http']
        TargetWire.document(omitted) == [port:80]
        TargetWire.presence(omitted, 'targetPort') == PresenceState.ABSENT
        when:
        ServicePort.Create.With { nullTargetPort() }
        then:
        thrown(IllegalArgumentException)
    }

    @Unroll
    def 'IntOrString rejects unsupported Builder input #supplied'() {
        when:
        ServicePort.Create.With { targetPort supplied }
        then:
        thrown(Exception)
        where:
        supplied << [true, [:], [], new Object(), 1.5G, 1.0d, 2147483648G]
    }

    @Unroll
    def 'deferred scalar-union FromStruct rejects #input without selecting a last writer'() {
        when:
        ServicePort.Create.FromStruct([port:80] + input)
        then:
        def fromStructFailure = thrown(Exception)
        fromStructFailure.message.contains(input.keySet().first())
        when:
        ServicePort.Create.With { port 80; targetPort 'existing'; applyStruct input }
        then:
        def overlayFailure = thrown(Exception)
        overlayFailure.message.contains(input.keySet().first())
        where:
        input << [[targetPort:8080], [targetPort:'http'], [targetPort:true], [targetPort:[:]], [targetPort:[]],
                  [targetPortNumber:8080], [targetPortString:'http'],
                  [targetPortNumber:8080, targetPortString:'http'],
                  [targetPortString:'http', targetPortNumber:8080]]
    }

    def 'new lists append copy reset and omit without changing donor'() {
        given:
        def donor = PodSpec.Create.With {
            containers { container { name 'app'; image 'example/app:1'; volumeMounts { volumeMount { name 'config'; mountPath '/etc/app' } } } }
            initContainers { initContainer { name 'init'; image 'example/init:1'; command { commandItem 'prepare' } } }
            volumes { volume { name 'config'; configMap { name 'runtime' } } }
        }
        Map original = TargetWire.document(donor)
        def appended = PodSpec.Create.With {
            copyFrom donor
            volumes { volume { name 'scratch'; emptyDir {} } }
        }
        def empty = PodSpec.Create.With { copyFrom donor; emptyVolumes(); emptyInitContainers() }
        def absent = PodSpec.Create.With { copyFrom empty; omitVolumes(); omitInitContainers() }
        expect:
        TargetWire.document(appended).volumes*.name == ['config','scratch']
        TargetWire.document(empty).volumes == []
        TargetWire.document(empty).initContainers == []
        !TargetWire.document(absent).containsKey('volumes')
        !TargetWire.document(absent).containsKey('initContainers')
        TargetWire.document(donor) == original
    }
}
