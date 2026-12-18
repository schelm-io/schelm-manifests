// SPDX-License-Identifier: Apache-2.0
import io.schelm.manifests.kubernetes.configuration.ConfigMap
import io.schelm.manifests.kubernetes.networking.Service
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.Probe
import io.schelm.manifests.strimzi.topic.KafkaTopic
import io.schelm.manifests.strimzi.user.KafkaUser
import io.schelm.manifests.strimzi.user.KafkaUserAclOperation

// Technical target-layer fixture. Application/Supplier domain design remains upstream of this projection.
String workloadName = model.name
String runtimeConfigName = workloadName + '-runtime'
render(Deployment) {
    apiVersion 'apps/v1'; kind 'Deployment'
    metadata { name workloadName }
    spec {
        replicas 2
        revisionHistoryLimit 2
        strategy { type 'RollingUpdate'; rollingUpdate { maxSurge '25%'; maxUnavailable 0 } }
        selector { matchLabel 'app', workloadName }
        template {
            metadata { label 'app', workloadName }
            spec {
                serviceAccountName 'sample-runner'
                securityContext { runAsNonRoot true; runAsUser 1000; runAsGroup 1000; fsGroup 1000 }
                volumes {
                    volume { name 'config'; configMap { name runtimeConfigName; defaultMode 420; items { item { key 'APP_MODE'; path 'mode' } } } }
                    volume { name 'scratch'; emptyDir { medium '' } }
                    volume { name 'credentials'; secret { secretName 'app-credentials'; optional false } }
                    volume { name 'data'; persistentVolumeClaim { claimName 'app-data'; readOnly false } }
                }
                initContainers { initContainer {
                    name 'prepare'; image 'busybox:1.37'
                    resources { emptyRequests(); limits cpu: '100m', memory: '64Mi' }
                    env { entry { name 'SEED'; valueFrom { secretKeyRef { name 'app-credentials'; key 'seed'; optional false } } } }
                    command { commandItem 'sh'; commandItem '-c' }
                    args { argsItem 'echo prepared > /scratch/ready' }
                    volumeMounts { volumeMount { name 'scratch'; mountPath '/scratch' } }
                    securityContext { allowPrivilegeEscalation false; readOnlyRootFilesystem true }
                } }
                containers { container {
                    name 'app'; image 'example/application:1'
                    ports { port { name 'http'; containerPort 8080; protocol 'TCP' } }
                    resources { requests cpu: '250m', memory: '256Mi'; limits cpu: '1', memory: '512Mi' }
                    env {
                        entry { name 'APP_MODE'; value 'production' }
                        entry { name 'DB_PASSWORD'; valueFrom { secretKeyRef { name 'app-credentials'; key 'db-password' } } }
                        entry { name 'API_TOKEN'; valueFrom { secretKeyRef { name 'app-credentials'; key 'api-token'; optional true } } }
                    }
                    volumeMounts {
                        volumeMount { name 'config'; mountPath '/etc/app'; readOnly true }
                        volumeMount { name 'scratch'; mountPath '/scratch' }
                    }
                    readinessProbe { httpGet { path '/ready'; port 'http'; httpHeaders { header { name 'X-Probe'; value 'ready' } } }; periodSeconds 5; timeoutSeconds 2 }
                    livenessProbe { tcpSocket { port 8080 }; initialDelaySeconds 10; failureThreshold 3 }
                    startupProbe { exec { command { commandItem 'test'; commandItem '-f'; commandItem '/scratch/ready' } }; successThreshold 1 }
                    securityContext {
                        runAsNonRoot true; allowPrivilegeEscalation false; readOnlyRootFilesystem true
                        capabilities { drop { dropItem 'ALL' } }
                    }
                } }
                affinity {
                    nodeAffinity {
                        requiredDuringSchedulingIgnoredDuringExecution { nodeSelectorTerms { nodeSelectorTermsItem {
                            matchExpressions { matchExpressionsItem { key 'kubernetes.io/os'; operator 'In'; values { valuesItem 'linux' } } }
                        } } }
                        preferredDuringSchedulingIgnoredDuringExecution { preferredDuringSchedulingIgnoredDuringExecutionItem {
                            weight 10; preference { matchExpressions { matchExpressionsItem { key 'workload'; operator 'In'; values { valuesItem 'application' } } } }
                        } }
                    }
                    podAffinity { requiredDuringSchedulingIgnoredDuringExecution { requiredDuringSchedulingIgnoredDuringExecutionItem {
                        topologyKey 'topology.kubernetes.io/zone'; labelSelector { matchLabel 'app', workloadName }
                    } } }
                    podAntiAffinity { preferredDuringSchedulingIgnoredDuringExecution { preferredDuringSchedulingIgnoredDuringExecutionItem {
                        weight 50; podAffinityTerm { topologyKey 'kubernetes.io/hostname'; labelSelector { matchLabel 'app', workloadName } }
                    } } }
                }
            }
        }
    }
}
render(Service) {
    apiVersion 'v1'; kind 'Service'; metadata { name workloadName }
    spec {
        type 'ClusterIP'; selectorEntry 'app', workloadName
        ports { port { name 'http'; port 80; targetPort 'http'; protocol 'TCP' } }
    }
}
// Additional standalone fixture resources; packaged Order tests use its own Domain projections for these kinds.
render(ConfigMap) {
    apiVersion 'v1'; kind 'ConfigMap'; metadata { name runtimeConfigName }
    immutable false; dataEntry 'APP_MODE', 'production'; binaryDataEntry 'BINARY', 'AAE='
}
render(KafkaTopic) {
    apiVersion 'kafka.strimzi.io/v1'; kind 'KafkaTopic'
    metadata { name workloadName + '-events'; label 'strimzi.io/cluster', 'shared' }
    spec { topicName workloadName + '.events'; partitions 3; replicas 1; config 'retention.ms', 86400000 }
}
render(KafkaUser) {
    apiVersion 'kafka.strimzi.io/v1'; kind 'KafkaUser'
    metadata { name workloadName; label 'strimzi.io/cluster', 'shared' }
    spec {
        authentication { type 'tls' }
        authorization { type 'simple'; acls { acl {
            resource { type 'topic'; name workloadName + '.events'; patternType 'literal' }
            operations { operation KafkaUserAclOperation.Read; operation KafkaUserAclOperation.Write }
            host '*'
        } } }
    }
}
