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
    PresenceState getClaimNamePresence() { claimNameSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getClaimName() { claimNameSlot }
    @Builder.Method void claimName(String supplied) {
        if (supplied == null) { nullClaimName(); return }
        claimNameSlot = supplied
    }
    @Builder.Method void nullClaimName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource/properties/claimName: field is not nullable") }
    @Builder.Method void omitClaimName() { claimNameSlot = null }

    /** readOnly Will force the ReadOnly setting in VolumeMounts. Default false. */
    @TargetField(name="readOnly", operation="readOnly", presence="readOnlyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource/properties/readOnly", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="readOnlyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean readOnlySlot
    PresenceState getReadOnlyPresence() { readOnlySlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    Boolean getReadOnly() { readOnlySlot }
    @Builder.Method void readOnly(Boolean supplied) {
        if (supplied == null) { nullReadOnly(); return }
        readOnlySlot = supplied
    }
    @Builder.Method void nullReadOnly() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource/properties/readOnly: field is not nullable") }
    @Builder.Method void omitReadOnly() { readOnlySlot = null }

}
