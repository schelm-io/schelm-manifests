// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import io.schelm.manifests.kubernetes.workload.Container
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.DeploymentSpec
import io.schelm.manifests.kubernetes.workload.ExecAction
import io.schelm.manifests.kubernetes.workload.HTTPGetAction
import io.schelm.manifests.kubernetes.workload.HTTPHeader
import io.schelm.manifests.kubernetes.workload.KeyToPath
import io.schelm.manifests.kubernetes.workload.LabelSelector
import io.schelm.manifests.kubernetes.workload.LabelSelectorRequirement
import io.schelm.manifests.kubernetes.workload.NodeSelectorRequirement
import io.schelm.manifests.kubernetes.workload.NodeSelectorTerm
import io.schelm.manifests.kubernetes.workload.PodAffinityTerm
import io.schelm.manifests.kubernetes.workload.Probe
import io.schelm.manifests.kubernetes.workload.TCPSocketAction
import io.schelm.manifests.kubernetes.workload.WeightedPodAffinityTerm
import spock.lang.Specification
import com.fasterxml.jackson.databind.ObjectMapper

class SharedKubernetesTypesSpec extends Specification {
    def 'three probe fields share the upstream Probe type while owning independent presence and copied payloads'() {
        given:
        def donor = Probe.Create.With {
            httpGet { path '/ready'; port 'http'; httpHeaders { header { name 'X-Probe'; value 'ready' } } }
            periodSeconds 5
        }
        Map original = TargetWire.document(donor)
        def container = Container.Create.With {
            name 'app'
            readinessProbe { copyFrom donor }
            livenessProbe { copyFrom donor; omitHttpGet(); tcpSocket { port 8080 }; periodSeconds 0 }
            startupProbe { copyFrom donor; httpGet { emptyHttpHeaders() } }
        }
        def omitted = Container.Create.With { copyFrom container; omitLivenessProbe() }
        expect:
        [container.readinessProbe, container.livenessProbe, container.startupProbe]*.class == [Probe, Probe, Probe]
        !container.readinessProbe.is(container.startupProbe)
        TargetWire.document(container.readinessProbe) == original
        TargetWire.document(container.livenessProbe) == [tcpSocket:[port:8080], periodSeconds:0]
        TargetWire.document(container.startupProbe).httpGet.httpHeaders == []
        TargetWire.presence(omitted, 'livenessProbe') == PresenceState.ABSENT
        TargetWire.document(donor) == original
        when:
        Probe.Create.With { nullHttpGet() }
        then:
        thrown(IllegalArgumentException)
    }

    def 'node requirements share their exact upstream type across expression and field terms with independent list copies'() {
        given:
        def requirement = NodeSelectorRequirement.Create.With {
            key 'kubernetes.io/os'; operator 'In'; values { valuesItem 'linux' }
        }
        def term = NodeSelectorTerm.Create.With {
            matchExpressions { matchExpressionsItem { copyFrom requirement } }
            matchFields { matchFieldsItem { copyFrom requirement; key 'metadata.name'; emptyValues(); values { valuesItem 'node-a' } } }
        }
        def copied = NodeSelectorTerm.Create.With { copyFrom term; emptyMatchExpressions() }
        expect:
        term.matchExpressions[0].class == NodeSelectorRequirement
        term.matchFields[0].class == NodeSelectorRequirement
        term.matchExpressions[0].values == ['linux']
        term.matchFields[0].values == ['node-a']
        copied.matchExpressions == []
        copied.matchFields[0].values == ['node-a']
        requirement.values == ['linux']
        LabelSelectorRequirement != NodeSelectorRequirement
    }

    def 'Deployment and pod-affinity selectors reuse LabelSelector without sharing mutable ownership'() {
        given:
        def sharedSelector = LabelSelector.Create.With {
            matchLabel 'app', 'sample'
            matchExpressions { matchExpressionsItem { key 'tier'; operator 'In'; values { valuesItem 'backend' } } }
        }
        def deployment = DeploymentSpec.Create.With { selector { copyFrom sharedSelector } }
        def term = PodAffinityTerm.Create.With {
            topologyKey 'kubernetes.io/hostname'
            labelSelector { copyFrom sharedSelector; emptyMatchLabels() }
        }
        expect:
        deployment.selector.class == LabelSelector
        term.labelSelector.class == LabelSelector
        deployment.selector.matchLabels == [app:'sample']
        term.labelSelector.matchLabels == [:]
        sharedSelector.matchLabels == [app:'sample']
        TargetWire.document(deployment.selector).matchExpressions[0] == [key:'tier', operator:'In', values:['backend']]
    }

    def 'shared fields retain exact original schema pointers rather than a single resource usage path'() {
        given:
        def stream = getClass().getResourceAsStream('/META-INF/schelm/targets/kubernetes-v1.35.0-swagger.json')
        def original = stream.withCloseable { new ObjectMapper().readTree(it) }
        expect:
        [Probe, HTTPGetAction, TCPSocketAction, ExecAction, HTTPHeader, NodeSelectorRequirement,
         LabelSelectorRequirement, LabelSelector, PodAffinityTerm, WeightedPodAffinityTerm, KeyToPath].every { type ->
            TargetWire.fields(type).every { field ->
                String location = field.getAnnotation(TargetField).schemaPath()
                location.startsWith('kubernetes-v1.35.0-swagger.json#/definitions/') &&
                    !original.at(location.substring(location.indexOf('#') + 1)).missingNode
            }
        }
    }
}
