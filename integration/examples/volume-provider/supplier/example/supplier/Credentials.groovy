// SPDX-License-Identifier: Apache-2.0
package example.supplier

import com.blackbuild.klum.ast.runtime.KlumBuilder
import groovy.transform.CompileStatic
import io.schelm.manifests.kubernetes.workload.Volume
import io.schelm.manifests.kubernetes.workload.VolumeProvider

@CompileStatic
record Credentials(String volumeName, String sourceSecretName) implements VolumeProvider {
    @Override
    void configureVolume(KlumBuilder<Volume> builder) {
        String sourceName = sourceSecretName()
        def volume = Volume.Create.narrowBuilder(builder)
        volume.secret { secretName sourceName }
    }
}
