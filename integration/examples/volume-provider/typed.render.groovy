// SPDX-License-Identifier: Apache-2.0
import example.supplier.Credentials
import example.supplier.Truststore
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.VolumeProvider

VolumeProvider truststore = new Truststore('shared-truststore', 'platform-ca')
VolumeProvider credentials = new Credentials('worker-credentials', 'inventory-worker')

render(Deployment) {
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
