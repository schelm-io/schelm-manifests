// SPDX-License-Identifier: Apache-2.0
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.DeploymentSpec
import io.schelm.manifests.kubernetes.workload.DeploymentSpec_DSL
import io.schelm.targets.example.InventoryLabels

Map<String, String> identity = [app: 'inventory', component: 'web']
render(Deployment) {
    apiVersion 'apps/v1'
    kind 'Deployment'
    metadata { name 'inventory' }
    spec {
        template { metadata { label 'track', 'stable' } }
        InventoryLabels.apply((DeploymentSpec_DSL.Builder<DeploymentSpec>) delegate, identity)
        template {
            metadata { label 'version', '1.2.0' }
            spec { containers { container { name 'app'; image 'example/inventory:1' } } }
        }
    }
}
