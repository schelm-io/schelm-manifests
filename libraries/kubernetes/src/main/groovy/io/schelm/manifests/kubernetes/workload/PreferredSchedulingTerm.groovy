// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class PreferredSchedulingTerm {
    /** Weight associated with matching the corresponding nodeSelectorTerm, in the range 1-100. */
    @TargetField(name="weight", operation="weight", presence="weightPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PreferredSchedulingTerm/properties/weight", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=true, itemOperation="weightItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer weightSlot
    PresenceState getWeightPresence() { weightSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    Integer getWeight() { weightSlot }
    @Builder.Method void weight(Integer supplied) {
        if (supplied == null) { nullWeight(); return }
        weightSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PreferredSchedulingTerm/properties/weight")
    }
    @Builder.Method void weight(Number supplied) { if (supplied == null) { nullWeight(); return }; weight(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PreferredSchedulingTerm/properties/weight")) }
    @Builder.Method void nullWeight() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PreferredSchedulingTerm/properties/weight: field is not nullable") }
    @Builder.Method void omitWeight() { weightSlot = null }

    /** A node selector term, associated with the corresponding weight. */
    @TargetField(name="preference", operation="preference", presence="preferencePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm", shape=FieldShape.OBJECT, valueType=NodeSelectorTerm, nullable=false, required=true, itemOperation="preferenceItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    NodeSelectorTerm preferenceSlot
    PresenceState getPreferencePresence() { preferenceSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    NodeSelectorTerm getPreference() { preferenceSlot }
    @Builder.Method void preference(@DelegatesToBuilder(NodeSelectorTerm) Closure<?> body) {
        if (body == null) { nullPreference(); return }
        preferenceSlot(body)
    }
    @Builder.Method void nullPreference() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm: field is not nullable") }
    @Builder.Method void omitPreference() { preferenceSlot = null }

}
