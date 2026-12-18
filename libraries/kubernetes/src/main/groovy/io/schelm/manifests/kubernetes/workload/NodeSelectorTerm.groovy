// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class NodeSelectorTerm {
    /** A list of node selector requirements by node's labels. */
    @TargetField(name="matchExpressions", operation="matchExpressions", presence="matchExpressionsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm/properties/matchExpressions", shape=FieldShape.OBJECT_LIST, valueType=NodeSelectorRequirement, nullable=false, required=false, itemOperation="matchExpressionsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    NodeMatchExpressions matchExpressionsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState matchExpressionsPresence = PresenceState.ABSENT
    List<NodeSelectorRequirement> getMatchExpressions() { matchExpressionsPresence == PresenceState.VALUE ? matchExpressionsSlot.elements : null }
    @Builder.Method void matchExpressions(@DelegatesToBuilder(NodeMatchExpressions) Closure<?> body) {
        if (body == null) { nullMatchExpressions(); return }
        matchExpressionsSlot(body)
        matchExpressionsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyMatchExpressions() { matchExpressionsSlot = null; matchExpressionsSlot({}); matchExpressionsPresence = PresenceState.VALUE }
    @Builder.Method void nullMatchExpressions() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm/properties/matchExpressions: field is not nullable") }
    @Builder.Method void omitMatchExpressions() { matchExpressionsSlot = null; matchExpressionsPresence = PresenceState.ABSENT }

    /** A list of node selector requirements by node's fields. */
    @TargetField(name="matchFields", operation="matchFields", presence="matchFieldsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm/properties/matchFields", shape=FieldShape.OBJECT_LIST, valueType=NodeSelectorRequirement, nullable=false, required=false, itemOperation="matchFieldsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    NodeMatchFields matchFieldsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState matchFieldsPresence = PresenceState.ABSENT
    List<NodeSelectorRequirement> getMatchFields() { matchFieldsPresence == PresenceState.VALUE ? matchFieldsSlot.elements : null }
    @Builder.Method void matchFields(@DelegatesToBuilder(NodeMatchFields) Closure<?> body) {
        if (body == null) { nullMatchFields(); return }
        matchFieldsSlot(body)
        matchFieldsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyMatchFields() { matchFieldsSlot = null; matchFieldsSlot({}); matchFieldsPresence = PresenceState.VALUE }
    @Builder.Method void nullMatchFields() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm/properties/matchFields: field is not nullable") }
    @Builder.Method void omitMatchFields() { matchFieldsSlot = null; matchFieldsPresence = PresenceState.ABSENT }

}
