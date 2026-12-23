// SPDX-License-Identifier: Apache-2.0
import io.schelm.manifests.kubernetes.workload.Deployment

String truststoreName = 'shared-truststore'
String credentialsName = 'worker-credentials'

render(Deployment) {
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
