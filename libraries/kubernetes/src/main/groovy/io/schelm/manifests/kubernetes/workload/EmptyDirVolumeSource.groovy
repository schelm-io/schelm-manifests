// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class EmptyDirVolumeSource {
    /** medium represents what type of storage medium should back this directory. The default is "" which means to use the node's default medium. Must be an empty string (default) or Memory. More info: https://kubernetes.io/docs/concepts/storage/volumes#emptydir */
    @TargetField(name="medium", operation="medium", presence="mediumPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EmptyDirVolumeSource/properties/medium", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="mediumItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String mediumSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState mediumPresence = PresenceState.ABSENT
    String getMedium() { mediumPresence == PresenceState.VALUE ? mediumSlot : null }
    @Builder.Method void medium(String supplied) {
        if (supplied == null) { nullMedium(); return }
        mediumSlot = supplied
        mediumPresence = PresenceState.VALUE
    }
    @Builder.Method void nullMedium() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EmptyDirVolumeSource/properties/medium: field is not nullable") }
    @Builder.Method void omitMedium() { mediumSlot = null; mediumPresence = PresenceState.ABSENT }

}
