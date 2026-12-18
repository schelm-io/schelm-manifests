// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import groovy.transform.CompileStatic
import io.schelm.manifests.kubernetes.workload.DeploymentSpec
import io.schelm.manifests.kubernetes.workload.DeploymentSpec_DSL

@CompileStatic
class InventoryLabels {
    static void apply(DeploymentSpec_DSL.Builder<DeploymentSpec> builder,
                      Map<String, String> identity) {
        builder.selector { matchLabels identity }
        builder.template {
            metadata {
                for (Map.Entry<String, String> entry : identity.entrySet()) {
                    label(entry.key, entry.value)
                }
            }
        }
    }
}
