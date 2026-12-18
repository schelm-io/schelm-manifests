// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class PersistentVolumeClaimVolumeSource {
    /** claimName is the name of a PersistentVolumeClaim in the same namespace as the pod using this volume. More info: https://kubernetes.io/docs/concepts/storage/persistent-volumes#persistentvolumeclaims */
    @TargetField(name="claimName", operation="claimName", presence="claimNamePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource/properties/claimName", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="claimNameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String claimNameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState claimNamePresence = PresenceState.ABSENT
    String getClaimName() { claimNamePresence == PresenceState.VALUE ? claimNameSlot : null }
    @Builder.Method void claimName(String supplied) {
        if (supplied == null) { nullClaimName(); return }
        claimNameSlot = supplied
        claimNamePresence = PresenceState.VALUE
    }
    @Builder.Method void nullClaimName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource/properties/claimName: field is not nullable") }
    @Builder.Method void omitClaimName() { claimNameSlot = null; claimNamePresence = PresenceState.ABSENT }

    /** readOnly Will force the ReadOnly setting in VolumeMounts. Default false. */
    @TargetField(name="readOnly", operation="readOnly", presence="readOnlyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource/properties/readOnly", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="readOnlyItem")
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
    @Builder.Method void nullReadOnly() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource/properties/readOnly: field is not nullable") }
    @Builder.Method void omitReadOnly() { readOnlySlot = null; readOnlyPresence = PresenceState.ABSENT }

}
