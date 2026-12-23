// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import example.supplier.Credentials
import example.supplier.Truststore
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.PodSpec
import io.schelm.manifests.kubernetes.workload.Volume
import io.schelm.manifests.kubernetes.workload.VolumeMount
import io.schelm.manifests.kubernetes.workload.VolumeProvider
import spock.lang.Issue
import spock.lang.See
import spock.lang.Specification
import spock.lang.Tag

class VolumeCompositionSpec extends Specification {
    @Tag("documentary")
    @See("https://github.com/schelm-io/schelm-manifests/blob/main/docs/authoring-style.md#share-a-volume-between-two-containers")
    @Issue("https://github.com/schelm-io/schelm-manifests/issues/22")
    def 'share a Supplier volume between two containers'() {
        given:
        VolumeProvider truststore = new Truststore('shared-truststore', 'platform-ca')
        VolumeProvider credentials = new Credentials('worker-credentials', 'inventory-worker')

        def deployment = Deployment.Create.With {
            metadata { name 'inventory' }
            spec {
                matchPodLabels([app: 'inventory'])
                template {
                    spec {
                        volumes { volume(truststore) }
                        containers {
                            container {
                                name 'gateway'
                                image 'example/inventory-gateway:1'
                                volumeMounts { volumeMount(truststore, '/etc/ssl/certs') }
                            }
                        }
                        volumes {
                            volume(truststore)
                            volume(credentials)
                        }
                        containers {
                            container {
                                name 'worker'
                                image 'example/inventory-worker:1'
                                volumeMounts {
                                    volumeMount(truststore, '/opt/app/truststore')
                                    volumeMount(credentials, '/opt/app/credentials').readOnly(true)
                                }
                            }
                        }
                    }
                }
            }
        }
        def pod = deployment.spec.template.spec
        def authored = pod.volumes

        String truststoreName = 'shared-truststore'
        String credentialsName = 'worker-credentials'
        def explicitDeployment = Deployment.Create.With {
            metadata { name 'inventory' }
            spec {
                matchPodLabels([app: 'inventory'])
                template {
                    spec {
                        volumes {
                            volume {
                                name truststoreName
                                configMap { name 'platform-ca' }
                            }
                            volume {
                                name credentialsName
                                secret { secretName 'inventory-worker' }
                            }
                        }
                        containers {
                            container {
                                name 'gateway'
                                image 'example/inventory-gateway:1'
                                volumeMounts {
                                    volumeMount {
                                        name truststoreName
                                        mountPath '/etc/ssl/certs'
                                    }
                                }
                            }
                            container {
                                name 'worker'
                                image 'example/inventory-worker:1'
                                volumeMounts {
                                    volumeMount {
                                        name truststoreName
                                        mountPath '/opt/app/truststore'
                                    }
                                    volumeMount {
                                        name credentialsName
                                        mountPath '/opt/app/credentials'
                                        readOnly true
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Map expected = [
            apiVersion: 'apps/v1', kind: 'Deployment', metadata: [name: 'inventory'], spec: [
                selector: [matchLabels: [app: 'inventory']],
                template: [
                    metadata: [labels: [app: 'inventory']],
                    spec: [
                        containers: [
                            [name: 'gateway', image: 'example/inventory-gateway:1',
                             volumeMounts: [[name: truststoreName, mountPath: '/etc/ssl/certs']]],
                            [name: 'worker', image: 'example/inventory-worker:1',
                             volumeMounts: [[name: truststoreName, mountPath: '/opt/app/truststore'],
                                            [name: credentialsName, mountPath: '/opt/app/credentials', readOnly: true]]]
                        ],
                        volumes: [[name: truststoreName, configMap: [name: 'platform-ca']],
                                  [name: credentialsName, secret: [secretName: 'inventory-worker']]]
                    ]
                ]
            ]
        ]

        expect:
        authored*.name == [truststoreName, truststoreName, credentialsName]
        !authored[0].is(authored[1])
        !authored[0].configMap.is(authored[1].configMap)
        explicitDeployment.spec.template.spec.volumes*.name == [truststoreName, credentialsName]
        TargetWire.resourceDocument(explicitDeployment) == expected
        TargetWire.resourceDocument(deployment) == expected
        TargetWire.resourceDocument(deployment) == expected
        pod.volumes.withIndex().every { volume, index -> volume.is(authored[index]) }
        TargetWire.document(pod).volumes*.name == [truststoreName, truststoreName, credentialsName]
    }

    def 'projection keeps explicit empty volumes distinct from omission'() {
        expect:
        !project(deployment { emptyContainers() }).containsKey('volumes')
        project(deployment { emptyContainers(); emptyVolumes() }).volumes == []
    }

    def 'source-less and same-source differently named declarations are retained independently'() {
        given:
        def target = deployment {
            emptyContainers()
            volumes {
                volume { name 'zeta'; emptyDir {} }
                volume { name 'alpha'; emptyDir {} }
                volume { name 'zeta'; emptyDir {} }
                volume { name 'standalone' }
                volume { name 'standalone' }
            }
        }

        expect:
        project(target).volumes == [[name: 'zeta', emptyDir: [:]], [name: 'alpha', emptyDir: [:]], [name: 'standalone']]
    }

    def 'completed nested volume differences report the original indices and field #field'() {
        given:
        def target = deployment {
            emptyContainers()
            volumes {
                volume { name 'config'; configMap { name 'source'; first.call(delegate) } }
                volume { name 'other'; emptyDir {} }
                volume { name 'config'; configMap { name 'source'; second.call(delegate) } }
            }
        }

        when:
        project(target)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message == "/spec/template/spec: volume 'config' differs at $field between volumes[0] and volumes[2]"
        !failure.message.contains('sensitive-sentinel')

        where:
        first                                    | second                                  | field
        ({})                                     | ({ it.optional(false) })                | '/configMap/optional'
        ({})                                     | ({ it.defaultMode(0) })                 | '/configMap/defaultMode'
        ({})                                     | ({ it.emptyItems() })                   | '/configMap/items'
        ({ addItems(it, ['a', 'b']) })            | ({ addItems(it, ['b', 'a']) })           | '/configMap/items/0/key'
        ({ addItems(it, ['a']) })                 | ({ addItems(it, ['a', 'b']) })           | '/configMap/items/1'
        ({ addItems(it, ['a']) })                 | ({ addItems(it, ['sensitive-sentinel']) }) | '/configMap/items/0/key'
    }

    def 'source-less differs from emptyDir and multiple source branches fail'() {
        given:
        def target = deployment {
            emptyContainers()
            volumes {
                volume { name 'config' }
                volume { name 'config'; emptyDir {} }
            }
        }
        def invalid = deployment {
            emptyContainers()
            volumes { volume { name 'config'; emptyDir {}; secret { secretName 'hidden' } } }
        }

        when:
        project(target)

        then:
        def conflict = thrown(IllegalArgumentException)
        conflict.message.contains("volume 'config' differs at /emptyDir between volumes[0] and volumes[1]")

        when:
        project(invalid)

        then:
        def shape = thrown(IllegalArgumentException)
        shape.message.contains("volume 'config' at volumes[0] selects multiple sources [emptyDir, secret]")
        !shape.message.contains('hidden')
    }

    def 'completed volume names reject invalid DNS labels'() {
        given:
        def target = deployment {
            emptyContainers()
            volumes { volume { name invalidName } }
        }

        when:
        project(target)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains("/spec/template/spec: volumes[0] has invalid DNS label '$invalidName'")

        where:
        invalidName << ['', 'bad.name', 'Uppercase', '-leading', 'trailing-', 'a' * 64]
    }

    def 'each Pod and container has its own mount scope'() {
        given:
        def first = deployment {
            containers {
                container {
                    name 'app'
                    volumeMounts {
                        volumeMount { name 'cache'; mountPath '/shared' }
                        volumeMount { name 'cache'; mountPath '/shared/inner' }
                    }
                }
                container { name 'sidecar'; volumeMounts { volumeMount { name 'cache'; mountPath '/shared' } } }
            }
            initContainers { initContainer { name 'prepare'; volumeMounts { volumeMount { name 'cache'; mountPath '/shared' } } } }
            volumes { volume { name 'cache'; emptyDir {} } }
        }
        def second = deployment { emptyContainers(); volumes { volume { name 'cache'; configMap { name 'other' } } } }
        def missing = deployment {
            containers { container { name 'app'; volumeMounts { volumeMount { name 'cache'; mountPath '/shared' } } } }
        }

        expect:
        project(first).containers[0].volumeMounts*.mountPath == ['/shared', '/shared/inner']
        project(first).containers[1].volumeMounts*.mountPath == ['/shared']
        project(first).initContainers[0].volumeMounts*.mountPath == ['/shared']
        project(second).volumes == [[name: 'cache', configMap: [name: 'other']]]

        when:
        project(missing)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains("containers[0] ('app') volumeMounts[0] for volume 'cache' references a volume absent from this Pod")
    }

    def 'mount validation identifies #collection, container and mount positions for #diagnostic'() {
        given:
        Closure containerBody = {
            name 'runner'
            volumeMounts {
                volumeMount { name 'cache'; mountPath '/same' }
                volumeMount { name secondName; mountPath secondPath }
            }
        }
        def target = deployment {
            if (collection == 'containers') {
                containers { container(containerBody) }
            } else {
                emptyContainers()
                initContainers { initContainer(containerBody) }
            }
            volumes { volume { name 'cache'; emptyDir {} } }
        }

        when:
        project(target)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains("/spec/template/spec: ${collection}[0] ('runner') volumeMounts[1] for volume '$secondName'")
        failure.message.contains(diagnostic)

        where:
        collection       | secondName | secondPath  | diagnostic
        'containers'     | 'cache'    | '/same'     | "repeats mountPath '/same' from volumeMounts[0]"
        'initContainers' | 'cache'    | '/same'     | "repeats mountPath '/same' from volumeMounts[0]"
        'initContainers' | 'missing'  | '/else'     | 'references a volume absent from this Pod'
        'containers'     | 'cache'    | '   '       | 'requires a nonblank mountPath'
        'initContainers' | 'cache'    | '/bad:path' | "mountPath without ':'"
    }

    def 'late edits to an attached contribution remain visible at projection'() {
        given:
        VolumeProvider provider = new Truststore('config', 'source')
        def target = deployment {
            emptyContainers()
            volumes {
                volume { name 'config'; configMap { name 'source' } }
                def last = volume(provider)
                last.configMap { optional false }
            }
        }

        when:
        project(target)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains("differs at /configMap/optional between volumes[0] and volumes[1]")
    }

    def 'equivalent mixed and independently supplied volumes project once in either order'() {
        given:
        VolumeProvider provider = new Truststore('shared', 'ca')
        VolumeProvider equivalent = new Truststore('shared', 'ca')
        def target = deployment {
            emptyContainers()
            volumes {
                if (explicitFirst) volume { name 'shared'; configMap { name 'ca' } }
                volume(provider)
                volume(equivalent)
                if (!explicitFirst) volume { name 'shared'; configMap { name 'ca' } }
            }
        }

        expect:
        def authored = target.spec.template.spec.volumes
        authored.size() == 3
        !authored[0].configMap.is(authored[1].configMap)
        project(target).volumes == [[name: 'shared', configMap: [name: 'ca']]]

        where:
        explicitFirst << [true, false]
    }

    def 'a copied mixed Pod rejects an overlaid source conflict without changing its donor'() {
        given:
        VolumeProvider provider = new Truststore('shared', 'ca')
        def donor = deployment {
            emptyContainers()
            volumes {
                volume { name 'shared'; configMap { name 'ca' } }
                volume(provider)
            }
        }
        def authored = TargetWire.document(donor.spec.template.spec)

        when:
        def overlaid = Deployment.Create.With {
            copyFrom donor
            spec { template { spec { volumes {
                elements[1].omitConfigMap()
                elements[1].secret { secretName 'other' }
            } } } }
        }
        project(overlaid)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains("differs at /configMap between volumes[0] and volumes[1]")
        TargetWire.document(donor.spec.template.spec) == authored
        project(donor).volumes == [[name: 'shared', configMap: [name: 'ca']]]
    }

    def 'typed mount snapshots can rebind after conversion and Pod projection checks the new name'() {
        given:
        VolumeProvider provider = new Truststore('shared', 'ca')
        def mountSnapshot = VolumeMount.fromProvider(provider, '/original')
        def target = deployment {
            volumes {
                volume(provider)
                volume { name 'other'; emptyDir {} }
            }
            containers { container {
                name 'worker'
                volumeMounts {
                    def active = volumeMount(provider, '/initial')
                    active.copyFrom(mountSnapshot)
                    active.omitName()
                    active.name('other')
                    active.mountPath('/edited')
                }
            } }
        }

        expect:
        project(target).containers[0].volumeMounts == [[name: 'other', mountPath: '/edited']]
        TargetWire.document(mountSnapshot) == [name: 'shared', mountPath: '/original']

        when:
        def overlaid = Deployment.Create.With {
            copyFrom target
            spec { template { spec {
                containers { elements[0].volumeMounts { elements[0].name('missing') } }
            } } }
        }
        project(overlaid)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains("for volume 'missing' references a volume absent from this Pod")
        project(target).containers[0].volumeMounts == [[name: 'other', mountPath: '/edited']]
    }

    def 'named template and copy keep authored order while a later overlay can rebind names and paths'() {
        given:
        def cacheTemplate = Volume.Create.Template.With { name 'cache'; emptyDir {} }
        def donor = Volume.Template.With(cacheTemplate) {
            deployment {
                containers { container { name 'app'; volumeMounts { volumeMount { name 'cache'; mountPath '/first' } } } }
                volumes { volume {}; volume {} }
            }
        }
        def prior = TargetWire.document(donor.spec.template.spec)
        assert project(donor).volumes == [[name: 'cache', emptyDir: [:]]]
        def copied = Deployment.Create.With {
            copyFrom donor
            spec { template { spec { volumes { assert elements.size() == 2 } } } }
        }
        def overlaid = Deployment.Create.With {
            copyFrom donor
            spec {
                template {
                    spec {
                        emptyVolumes()
                        volumes {
                            volume { name 'cache'; omitName(); name 'renamed'; emptyDir {} }
                            volume { name 'renamed'; emptyDir {} }
                        }
                        emptyContainers()
                        containers { container {
                            name 'app'
                            volumeMounts { volumeMount {
                                name 'cache'; omitName(); name 'renamed'
                                mountPath '/first'; mountPath '/updated'
                            } }
                        } }
                    }
                }
            }
        }

        expect:
        project(copied) == project(donor)
        TargetWire.document(copied.spec.template.spec) == prior
        TargetWire.document(donor.spec.template.spec) == prior
        prior.volumes*.name == ['cache', 'cache']
        cacheTemplate.name == 'cache'
        overlaid.spec.template.spec.volumes*.name == ['renamed', 'renamed']
        project(overlaid).volumes == [[name: 'renamed', emptyDir: [:]]]
        project(overlaid).containers[0].volumeMounts == [[name: 'renamed', mountPath: '/updated']]
    }

    private static void addItems(def source, List<String> keys) {
        source.items {
            keys.each { supplied -> item { key supplied; path 'item-path' } }
        }
    }

    private static Deployment deployment(@DelegatesTo(PodSpec.Builder) Closure body) {
        Deployment.Create.With {
            spec {
                matchPodLabels([app: 'composition-test'])
                template { spec(body) }
            }
        }
    }

    private static Map project(Deployment target) {
        TargetWire.resourceDocument(target).spec.template.spec
    }
}
