// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import io.schelm.manifests.kubernetes.networking.ServicePort
import spock.lang.Issue
import spock.lang.See
import spock.lang.Specification
import spock.lang.Tag

/** ServicePort wire conversion and the public KlumAST scalar-union FromStruct reproducer. */
class ScalarUnionTriageSpec extends Specification {
    @Tag("documentary")
    @See("https://github.com/schelm-io/schelm-manifests/blob/main/docs/authoring-style.md#choose-a-numeric-or-named-service-port")
    @Issue("https://github.com/schelm-io/schelm-manifests/issues/4")
    def 'ServicePort preserves the selected arm through its public overloads'() {
        given:
        def canonical = ServicePort.Create.With { port 80; targetPort IntOrString.of(8080) }
        def converted = ServicePort.Create.With { port 80; targetPort 8080 }
        def named = ServicePort.Create.With { port 80; targetPort '8080' }

        expect:
        TargetWire.document(canonical) == [port: 80, targetPort: 8080]
        TargetWire.document(converted) == TargetWire.document(canonical)
        TargetWire.document(canonical).targetPort instanceof Integer
        TargetWire.document(converted).targetPort instanceof Integer
        TargetWire.document(named) == [port: 80, targetPort: '8080']
    }

    def 'rejected ServicePort conversion #supplied preserves the previous value'() {
        given:
        IllegalArgumentException rejection = null
        def target = ServicePort.Create.With {
            port 80
            targetPort 8080
            try {
                targetPort supplied
            } catch (IllegalArgumentException failure) {
                rejection = failure
            }
        }

        expect:
        rejection?.message?.contains(diagnostic)
        TargetWire.presence(target, 'targetPort') == PresenceState.VALUE
        TargetWire.document(target) == [port: 80, targetPort: 8080]

        where:
        supplied    | diagnostic
        2147483648G | 'outside int32 range'
        8080.5G     | 'expected integral JVM number'
    }

    def 'public overloaded Builder preserves both scalar arms but FromStruct reports an external-name collision'() {
        expect:
        MinimalScalarUnion.Create.With { port 8080 }.numericPort == 8080
        MinimalScalarUnion.Create.With { port 'http' }.namedPort == 'http'
        when:
        MinimalScalarUnion.Create.FromStruct([port: value])
        then:
        def failure = thrown(Exception)
        failure.message.contains("external-name collision for 'port'")
        failure.message.contains('java.lang.Integer')
        failure.message.contains('java.lang.String')
        where:
        value << [8080, 'http']
    }
}
