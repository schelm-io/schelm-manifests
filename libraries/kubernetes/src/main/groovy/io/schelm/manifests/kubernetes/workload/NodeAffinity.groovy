// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class NodeAffinity {
    /** If the affinity requirements specified by this field are not met at scheduling time, the pod will not be scheduled onto the node. If the affinity requirements specified by this field cease to be met at some point during pod execution (e.g. due to an update), the system may or may not try to eventually evict the pod from its node. */
    @TargetField(name="requiredDuringSchedulingIgnoredDuringExecution", operation="requiredDuringSchedulingIgnoredDuringExecution", presence="requiredDuringSchedulingIgnoredDuringExecutionPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelector", shape=FieldShape.OBJECT, valueType=NodeSelector, nullable=false, required=false, itemOperation="requiredDuringSchedulingIgnoredDuringExecutionItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    NodeSelector requiredDuringSchedulingIgnoredDuringExecutionSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState requiredDuringSchedulingIgnoredDuringExecutionPresence = PresenceState.ABSENT
    NodeSelector getRequiredDuringSchedulingIgnoredDuringExecution() { requiredDuringSchedulingIgnoredDuringExecutionPresence == PresenceState.VALUE ? requiredDuringSchedulingIgnoredDuringExecutionSlot : null }
    @Builder.Method void requiredDuringSchedulingIgnoredDuringExecution(@DelegatesToBuilder(NodeSelector) Closure<?> body) {
        if (body == null) { nullRequiredDuringSchedulingIgnoredDuringExecution(); return }
        requiredDuringSchedulingIgnoredDuringExecutionSlot(body)
        requiredDuringSchedulingIgnoredDuringExecutionPresence = PresenceState.VALUE
    }
    @Builder.Method void nullRequiredDuringSchedulingIgnoredDuringExecution() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelector: field is not nullable") }
    @Builder.Method void omitRequiredDuringSchedulingIgnoredDuringExecution() { requiredDuringSchedulingIgnoredDuringExecutionSlot = null; requiredDuringSchedulingIgnoredDuringExecutionPresence = PresenceState.ABSENT }

    /** The scheduler will prefer to schedule pods to nodes that satisfy the affinity expressions specified by this field, but it may choose a node that violates one or more of the expressions. The node that is most preferred is the one with the greatest sum of weights, i.e. for each node that meets all of the scheduling requirements (resource request, requiredDuringScheduling affinity expressions, etc.), compute a sum by iterating through the elements of this field and adding "weight" to the sum if the node matches the corresponding matchExpressions; the node(s) with the highest sum are the most preferred. */
    @TargetField(name="preferredDuringSchedulingIgnoredDuringExecution", operation="preferredDuringSchedulingIgnoredDuringExecution", presence="preferredDuringSchedulingIgnoredDuringExecutionPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeAffinity/properties/preferredDuringSchedulingIgnoredDuringExecution", shape=FieldShape.OBJECT_LIST, valueType=PreferredSchedulingTerm, nullable=false, required=false, itemOperation="preferredDuringSchedulingIgnoredDuringExecutionItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PreferredSchedulingTerms preferredDuringSchedulingIgnoredDuringExecutionSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState preferredDuringSchedulingIgnoredDuringExecutionPresence = PresenceState.ABSENT
    List<PreferredSchedulingTerm> getPreferredDuringSchedulingIgnoredDuringExecution() { preferredDuringSchedulingIgnoredDuringExecutionPresence == PresenceState.VALUE ? preferredDuringSchedulingIgnoredDuringExecutionSlot.elements : null }
    @Builder.Method void preferredDuringSchedulingIgnoredDuringExecution(@DelegatesToBuilder(PreferredSchedulingTerms) Closure<?> body) {
        if (body == null) { nullPreferredDuringSchedulingIgnoredDuringExecution(); return }
        preferredDuringSchedulingIgnoredDuringExecutionSlot(body)
        preferredDuringSchedulingIgnoredDuringExecutionPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyPreferredDuringSchedulingIgnoredDuringExecution() { preferredDuringSchedulingIgnoredDuringExecutionSlot = null; preferredDuringSchedulingIgnoredDuringExecutionSlot({}); preferredDuringSchedulingIgnoredDuringExecutionPresence = PresenceState.VALUE }
    @Builder.Method void nullPreferredDuringSchedulingIgnoredDuringExecution() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeAffinity/properties/preferredDuringSchedulingIgnoredDuringExecution: field is not nullable") }
    @Builder.Method void omitPreferredDuringSchedulingIgnoredDuringExecution() { preferredDuringSchedulingIgnoredDuringExecutionSlot = null; preferredDuringSchedulingIgnoredDuringExecutionPresence = PresenceState.ABSENT }

}
