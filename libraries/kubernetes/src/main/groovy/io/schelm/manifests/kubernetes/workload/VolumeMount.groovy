// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class VolumeMount {
    /**
     * Creates a mount reference to the provider's physical name at the caller's container-local path.
     * The source callback runs only when creating the volume contribution.
     *
     * @param provider a nonnull value whose physical name identifies a volume in this Pod
     * @param path nonblank path in the container, without a colon
     * @return the completed mount when called directly
     * @throws IllegalArgumentException if the provider, name or path is invalid
     */
    static VolumeMount fromProvider(VolumeProvider provider, String path) {
        String physicalName = Volume.requireProviderName(provider)
        if (path == null || path.isBlank() || path.contains(':')) {
            throw new IllegalArgumentException("Invalid container mount path '${path}'")
        }
        return VolumeMount.Create.With {
            name physicalName
            mountPath path
        }
    }

    /** This must match the Name of a Volume. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nameSlot
    PresenceState getNamePresence() { nameSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getName() { nameSlot }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null }

    /** Path within the container at which the volume should be mounted.  Must not contain ':'. */
    @TargetField(name="mountPath", operation="mountPath", presence="mountPathPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/mountPath", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="mountPathItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String mountPathSlot
    PresenceState getMountPathPresence() { mountPathSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getMountPath() { mountPathSlot }
    @Builder.Method void mountPath(String supplied) {
        if (supplied == null) { nullMountPath(); return }
        mountPathSlot = supplied
    }
    @Builder.Method void nullMountPath() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/mountPath: field is not nullable") }
    @Builder.Method void omitMountPath() { mountPathSlot = null }

    /** Path within the volume from which the container's volume should be mounted. Defaults to "" (volume's root). */
    @TargetField(name="subPath", operation="subPath", presence="subPathPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/subPath", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="subPathItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String subPathSlot
    PresenceState getSubPathPresence() { subPathSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getSubPath() { subPathSlot }
    @Builder.Method void subPath(String supplied) {
        if (supplied == null) { nullSubPath(); return }
        subPathSlot = supplied
    }
    @Builder.Method void nullSubPath() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/subPath: field is not nullable") }
    @Builder.Method void omitSubPath() { subPathSlot = null }

    /** Mounted read-only if true, read-write otherwise (false or unspecified). Defaults to false. */
    @TargetField(name="readOnly", operation="readOnly", presence="readOnlyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/readOnly", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="readOnlyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean readOnlySlot
    PresenceState getReadOnlyPresence() { readOnlySlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    Boolean getReadOnly() { readOnlySlot }
    @Builder.Method void readOnly(Boolean supplied) {
        if (supplied == null) { nullReadOnly(); return }
        readOnlySlot = supplied
    }
    @Builder.Method void nullReadOnly() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/readOnly: field is not nullable") }
    @Builder.Method void omitReadOnly() { readOnlySlot = null }

}
