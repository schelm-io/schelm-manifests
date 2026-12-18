// SPDX-License-Identifier: Apache-2.0
import io.schelm.manifests.kubernetes.workload.Deployment

Map<String, String> identity = [app: 'inventory', component: 'web']
render(Deployment) {
    apiVersion 'apps/v1'
    kind 'Deployment'
    metadata { name 'inventory' }
    spec {
        template { metadata { label 'track', 'stable' } }
        selector { matchLabels identity }
        template {
            metadata {
                label 'app', identity.get('app')
                label 'component', identity.get('component')
            }
        }
        template {
            metadata { label 'version', '1.2.0' }
            spec { containers { container { name 'app'; image 'example/inventory:1' } } }
        }
    }
}
