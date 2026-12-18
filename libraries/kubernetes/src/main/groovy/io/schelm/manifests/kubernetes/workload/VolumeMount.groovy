// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class VolumeMount {
    /** This must match the Name of a Volume. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState namePresence = PresenceState.ABSENT
    String getName() { namePresence == PresenceState.VALUE ? nameSlot : null }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
        namePresence = PresenceState.VALUE
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** Path within the container at which the volume should be mounted.  Must not contain ':'. */
    @TargetField(name="mountPath", operation="mountPath", presence="mountPathPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/mountPath", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="mountPathItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String mountPathSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState mountPathPresence = PresenceState.ABSENT
    String getMountPath() { mountPathPresence == PresenceState.VALUE ? mountPathSlot : null }
    @Builder.Method void mountPath(String supplied) {
        if (supplied == null) { nullMountPath(); return }
        mountPathSlot = supplied
        mountPathPresence = PresenceState.VALUE
    }
    @Builder.Method void nullMountPath() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/mountPath: field is not nullable") }
    @Builder.Method void omitMountPath() { mountPathSlot = null; mountPathPresence = PresenceState.ABSENT }

    /** Path within the volume from which the container's volume should be mounted. Defaults to "" (volume's root). */
    @TargetField(name="subPath", operation="subPath", presence="subPathPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/subPath", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="subPathItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String subPathSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState subPathPresence = PresenceState.ABSENT
    String getSubPath() { subPathPresence == PresenceState.VALUE ? subPathSlot : null }
    @Builder.Method void subPath(String supplied) {
        if (supplied == null) { nullSubPath(); return }
        subPathSlot = supplied
        subPathPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSubPath() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/subPath: field is not nullable") }
    @Builder.Method void omitSubPath() { subPathSlot = null; subPathPresence = PresenceState.ABSENT }

    /** Mounted read-only if true, read-write otherwise (false or unspecified). Defaults to false. */
    @TargetField(name="readOnly", operation="readOnly", presence="readOnlyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/readOnly", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="readOnlyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean readOnlySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState readOnlyPresence = PresenceState.ABSENT
    Boolean getReadOnly() { readOnlyPresence == PresenceState.VALUE ? readOnlySlot : null }
    @Builder.Method void readOnly(Boolean supplied) {
        if (supplied == null) { nullReadOnly(); return }
        readOnlySlot = supplied
        readOnlyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullReadOnly() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.VolumeMount/properties/readOnly: field is not nullable") }
    @Builder.Method void omitReadOnly() { readOnlySlot = null; readOnlyPresence = PresenceState.ABSENT }

}
