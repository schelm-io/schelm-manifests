// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example;

import com.blackbuild.klum.ast.runtime.KlumBuilder;
import groovy.lang.Closure;
import io.schelm.manifests.kubernetes.workload.ContainerVolumeMountsItems;
import io.schelm.manifests.kubernetes.workload.ContainerVolumeMountsItems_DSL;
import io.schelm.manifests.kubernetes.workload.PodSpecVolumesItems;
import io.schelm.manifests.kubernetes.workload.PodSpecVolumesItems_DSL;
import io.schelm.manifests.kubernetes.workload.Volume;
import io.schelm.manifests.kubernetes.workload.VolumeMount;
import io.schelm.manifests.kubernetes.workload.VolumeMount_DSL;
import io.schelm.manifests.kubernetes.workload.VolumeProvider;
import io.schelm.manifests.kubernetes.workload.Volume_DSL;

public record JavaVolumeProvider(String volumeName) implements VolumeProvider {
    @Override
    public void configureVolume(KlumBuilder<Volume> builder) {
        Volume_DSL.Builder<Volume> volume = Volume.Create.narrowBuilder(builder);
        if (volume != builder || !volumeName.equals(volume.authoredName())) {
            throw new AssertionError("Expected the same active Builder with the assigned physical name");
        }
        volume.emptyDir(new Closure<Void>(null) {
            public Void doCall() {
                return null;
            }
        });
    }

    public static PodSpecVolumesItems volumeAdder(VolumeProvider provider) {
        return PodSpecVolumesItems.Create.With(new Closure<Void>(null) {
            @SuppressWarnings("unchecked")
            public Void doCall() {
                var volumes = (PodSpecVolumesItems_DSL.Builder<PodSpecVolumesItems>) getDelegate();
                Volume_DSL.Builder<Volume> volume = volumes.volume(provider);
                volume.name("edited");
                return null;
            }
        });
    }

    public static ContainerVolumeMountsItems mountAdder(VolumeProvider provider) {
        return ContainerVolumeMountsItems.Create.With(new Closure<Void>(null) {
            @SuppressWarnings("unchecked")
            public Void doCall() {
                var mounts = (ContainerVolumeMountsItems_DSL.Builder<ContainerVolumeMountsItems>) getDelegate();
                VolumeMount_DSL.Builder<VolumeMount> mount = mounts.volumeMount(provider, "/initial");
                mount.mountPath("/edited");
                mount.readOnly(true);
                return null;
            }
        });
    }
}
