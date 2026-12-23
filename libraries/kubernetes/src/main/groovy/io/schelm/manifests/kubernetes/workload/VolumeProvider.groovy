// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload

import com.blackbuild.klum.ast.runtime.KlumBuilder

/** A reusable Supplier value that supplies the identity and source of a Pod volume. */
interface VolumeProvider {
    /** @return the stable physical DNS-label name for the volume and its mounts */
    String volumeName()

    /**
     * Selects and configures one maintained source synchronously. The owning factory assigns
     * the physical name before this call and verifies it on return. Create source children
     * through the supplied Builder and retain neither the Builder nor any attached child.
     * Use {@code Volume.Create.narrowBuilder(builder)} to access the typed source operations.
     *
     * @param builder fresh owned volume Builder available only during this callback
     */
    void configureVolume(KlumBuilder<Volume> builder)
}
