// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import io.schelm.manifests.kubernetes.*
import io.schelm.manifests.strimzi.*
import io.schelm.targets.TargetWire
import io.schelm.targets.PresenceState
import io.schelm.targets.yaml.TargetYamlBackend
import spock.lang.Specification

class OrderTargetsSpec extends Specification {
    def 'ConfigMap map presence copy and actual backend output retain the existing runtime configuration'() {
        given:
        def donor = ConfigMap.Create.With {
            apiVersion 'v1'; kind 'ConfigMap'; metadata { name 'order-runtime' }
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

    def 'KafkaUser nested ACL and optional secret references survive public factory copy and YAML serialization'() {
        given:
        def target = KafkaUser.Create.With {
            apiVersion 'kafka.strimzi.io/v1'; kind 'KafkaUser'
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
