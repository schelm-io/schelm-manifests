// SPDX-License-Identifier: Apache-2.0
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.strimzi.topic.KafkaTopic

// A checkout-local projection; no target-library rebuild is needed to edit this class.
class WorkloadView {
    String resourceName
    String namespace
    String image
    List<String> topics
}
Map source = model
WorkloadView view = new WorkloadView(resourceName: source.name,
    namespace: source.namespace, image: source.image, topics: source.topics)

render(Deployment) {
    apiVersion 'apps/v1'
    kind 'Deployment'
    metadata {
        name view.resourceName
        namespace view.namespace
        label 'app.kubernetes.io/name', view.resourceName
        emptyAnnotations()
    }
    spec {
        replicas 0
        paused false
        selector { matchLabel 'app', view.resourceName }
        template {
            metadata { label 'app', view.resourceName }
            spec {
                containers {
                    container {
                        name 'app'
                        image view.image
                        ports { port { name 'http'; containerPort 8080 } }
                        env {
                            for (String mode in ['active', 'disabled']) {
                                if (mode == 'active') {
                                    entry { name 'MODE'; value 'safe' }
                                } else {
                                    entry { name 'FEATURE_ENABLED'; value 'false' }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
for (int index = 0; index < view.topics.size(); index++) {
    String topicName = view.topics[index]
    render(KafkaTopic) {
        apiVersion 'kafka.strimzi.io/v1'
        kind 'KafkaTopic'
        metadata {
            name topicName
            namespace view.namespace
            label 'strimzi.io/cluster', 'shared'
        }
        spec {
            if (index % 2 == 0) partitions 3
            else partitions 1
            replicas 1
            for (String key in ['retention.ms', 'unclean.leader.election.enable']) {
                if (key == 'retention.ms') config key, 0
                else config key, false
            }
            config 'custom/nested', [items: [0, false, 'x'], nullable: null,
                                      emptyMap: [:], emptyList: []]
        }
    }
}
