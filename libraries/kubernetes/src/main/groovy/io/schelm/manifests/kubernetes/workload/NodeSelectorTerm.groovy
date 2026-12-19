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
    PresenceState getMatchExpressionsPresence() { matchExpressionsSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    List<NodeSelectorRequirement> getMatchExpressions() { matchExpressionsSlot?.elements }
    @Builder.Method void matchExpressions(@DelegatesToBuilder(NodeMatchExpressions) Closure<?> body) {
        if (body == null) { nullMatchExpressions(); return }
        matchExpressionsSlot(body)
    }
    @Builder.Method void emptyMatchExpressions() { matchExpressionsSlot = null; matchExpressionsSlot({}) }
    @Builder.Method void nullMatchExpressions() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm/properties/matchExpressions: field is not nullable") }
    @Builder.Method void omitMatchExpressions() { matchExpressionsSlot = null }

    /** A list of node selector requirements by node's fields. */
    @TargetField(name="matchFields", operation="matchFields", presence="matchFieldsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm/properties/matchFields", shape=FieldShape.OBJECT_LIST, valueType=NodeSelectorRequirement, nullable=false, required=false, itemOperation="matchFieldsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    NodeMatchFields matchFieldsSlot
    PresenceState getMatchFieldsPresence() { matchFieldsSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    List<NodeSelectorRequirement> getMatchFields() { matchFieldsSlot?.elements }
    @Builder.Method void matchFields(@DelegatesToBuilder(NodeMatchFields) Closure<?> body) {
        if (body == null) { nullMatchFields(); return }
        matchFieldsSlot(body)
    }
    @Builder.Method void emptyMatchFields() { matchFieldsSlot = null; matchFieldsSlot({}) }
    @Builder.Method void nullMatchFields() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelectorTerm/properties/matchFields: field is not nullable") }
    @Builder.Method void omitMatchFields() { matchFieldsSlot = null }

}
