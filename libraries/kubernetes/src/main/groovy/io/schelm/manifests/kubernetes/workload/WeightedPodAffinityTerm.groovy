// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class WeightedPodAffinityTerm {
    /** weight associated with matching the corresponding podAffinityTerm, in the range 1-100. */
    @TargetField(name="weight", operation="weight", presence="weightPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.WeightedPodAffinityTerm/properties/weight", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=true, itemOperation="weightItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer weightSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState weightPresence = PresenceState.ABSENT
    Integer getWeight() { weightPresence == PresenceState.VALUE ? weightSlot : null }
    @Builder.Method void weight(Integer supplied) {
        if (supplied == null) { nullWeight(); return }
        weightSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.WeightedPodAffinityTerm/properties/weight")
        weightPresence = PresenceState.VALUE
    }
    @Builder.Method void weight(Number supplied) { if (supplied == null) { nullWeight(); return }; weight(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.WeightedPodAffinityTerm/properties/weight")) }
    @Builder.Method void nullWeight() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.WeightedPodAffinityTerm/properties/weight: field is not nullable") }
    @Builder.Method void omitWeight() { weightSlot = null; weightPresence = PresenceState.ABSENT }

    /** Required. A pod affinity term, associated with the corresponding weight. */
    @TargetField(name="podAffinityTerm", operation="podAffinityTerm", presence="podAffinityTermPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm", shape=FieldShape.OBJECT, valueType=PodAffinityTerm, nullable=false, required=true, itemOperation="podAffinityTermItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodAffinityTerm podAffinityTermSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState podAffinityTermPresence = PresenceState.ABSENT
    PodAffinityTerm getPodAffinityTerm() { podAffinityTermPresence == PresenceState.VALUE ? podAffinityTermSlot : null }
    @Builder.Method void podAffinityTerm(@DelegatesToBuilder(PodAffinityTerm) Closure<?> body) {
        if (body == null) { nullPodAffinityTerm(); return }
        podAffinityTermSlot(body)
        podAffinityTermPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPodAffinityTerm() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm: field is not nullable") }
    @Builder.Method void omitPodAffinityTerm() { podAffinityTermSlot = null; podAffinityTermPresence = PresenceState.ABSENT }

}
