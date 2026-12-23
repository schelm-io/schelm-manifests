// SPDX-License-Identifier: Apache-2.0
package example.supplier

import com.blackbuild.klum.ast.runtime.KlumBuilder
import groovy.transform.CompileStatic
import io.schelm.manifests.kubernetes.workload.Volume
import io.schelm.manifests.kubernetes.workload.VolumeProvider

@CompileStatic
record Truststore(String volumeName, String configMapName) implements VolumeProvider {
    @Override
    void configureVolume(KlumBuilder<Volume> builder) {
        String sourceName = configMapName()
        def volume = Volume.Create.narrowBuilder(builder)
        volume.configMap { name sourceName }
    }
}
