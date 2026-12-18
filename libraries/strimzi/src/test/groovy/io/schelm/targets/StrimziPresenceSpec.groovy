// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import io.schelm.manifests.strimzi.topic.KafkaTopic
import io.schelm.manifests.strimzi.topic.KafkaTopicSpec
import spock.lang.Specification
import spock.lang.Unroll

class StrimziPresenceSpec extends Specification {

    def 'KafkaTopic replaces an owned ObjectMeta snapshot before re-authoring'() {
        given:
        def donor = KafkaTopic.Create.With { metadata { emptyAnnotations() } }
        def absent = KafkaTopic.Create.With {}

        when:
        def replaced = KafkaTopic.Create.With {
            metadata { label 'stale', 'value' }
            copyFrom donor
            metadata { label 'fresh', 'value' }
        }
        def reauthored = KafkaTopic.Create.With {
            metadata { label 'stale', 'value' }
            copyFrom absent
            metadata { name 'fresh' }
        }
        def omitted = KafkaTopic.Create.With {
            metadata { label 'stale', 'value' }
            copyFrom absent
        }

        then:
        TargetWire.document(replaced.metadata) == [labels: [fresh: 'value'], annotations: [:]]
        TargetWire.document(reauthored.metadata) == [name: 'fresh']
        TargetWire.presence(omitted, 'metadata') == PresenceState.ABSENT
        omitted.metadata == null
        TargetWire.document(donor.metadata) == [annotations: [:]]
        TargetWire.presence(absent, 'metadata') == PresenceState.ABSENT
    }

    def 'map replacement entry upsert and explicit empty states are independent'() {
        given:
        def target = KafkaTopicSpec.Create.With {
            config 'old', 1
            config(['new': [nested: [false, 0, null]]])
            config 'new', [updated: true]
        }
        def copied = KafkaTopicSpec.Create.With { copyFrom target }
        def empty = KafkaTopicSpec.Create.With { copyFrom target; emptyConfig() }
        def omitted = KafkaTopicSpec.Create.With { copyFrom empty; omitConfig() }

        expect:
        TargetWire.document(target) == [config: ['new': [updated: true]]]
        TargetWire.document(copied) == TargetWire.document(target)
        TargetWire.document(empty) == [config: [:]]
        TargetWire.document(omitted) == [:]
        TargetWire.presence(empty, 'config') == PresenceState.VALUE
        TargetWire.presence(omitted, 'config') == PresenceState.ABSENT

        when:
        target.config['new'].put('mutated', true)
        then:
        thrown(UnsupportedOperationException)
        TargetWire.document(copied) == TargetWire.document(target)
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
        'KafkaTopic config'   | { KafkaTopicSpec.Create.With { config(null) } }           | '/KafkaTopic/spec/config'
        'KafkaTopic replicas' | { KafkaTopicSpec.Create.With { nullReplicas() } }         | '/KafkaTopic/spec/replicas'
    }

    def 'resource identity is checked separately from type identity'() {
        given:
        def target = KafkaTopic.Create.With {
            apiVersion 'kafka.strimzi.io/v2'
            kind 'KafkaTopic'
            spec {}
        }

        when:
        TargetWire.document(target)
        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('expected GVK kafka.strimzi.io/v1/KafkaTopic')
    }

    def 'dynamic trees are copied recursively and finished target payloads cannot be mutated'() {
        given:
        Map source = [branch: [items: [0, false, null]]]
        def target = KafkaTopicSpec.Create.With { config source }

        when:
        source.branch.items.add('later')
        source.extra = 'later'

        then:
        TargetWire.document(target) == [config: [branch: [items: [0, false, null]]]]

        when:
        target.config.branch.items.add('mutation')
        then:
        thrown(UnsupportedOperationException)
    }

    @Unroll
    def 'dynamic map rejects #label'() {
        when:
        KafkaTopicSpec.Create.With { config supplied }
        then:
        def failure = thrown(Exception)
        messages(failure).contains(diagnostic)

        where:
        label              | supplied                     | diagnostic
        'arbitrary object' | [bad: new Object()]          | 'not a JSON value tree'
        'closure'          | [bad: { -> 'value' }]        | 'not a JSON value tree'
        'nonfinite double' | [bad: Double.NaN]            | 'non-finite number'
        'nonfinite float'  | [bad: Float.POSITIVE_INFINITY] | 'non-finite number'
        'nonstring key'    | [(1): 'bad']                 | 'non-String Map key'
    }

    def 'dynamic map rejects cycles with pointer diagnostics'() {
        given:
        Map cyclic = [:]
        cyclic['self/key'] = cyclic
        when:
        KafkaTopicSpec.Create.With { config cyclic }
        then:
        def failure = thrown(Exception)
        messages(failure).contains('/self~1key: cyclic value tree')
    }

    private static String messages(Throwable failure) {
        List<String> result = []
        for (Throwable current = failure; current != null; current = current.cause) result.add(current.message ?: '')
        result.join('\n')
    }
}
