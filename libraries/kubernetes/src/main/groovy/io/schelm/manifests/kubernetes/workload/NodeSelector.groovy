// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class NodeSelector {
    /** Required. A list of node selector terms. The terms are ORed. */
    @TargetField(name="nodeSelectorTerms", operation="nodeSelectorTerms", presence="nodeSelectorTermsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelector/properties/nodeSelectorTerms", shape=FieldShape.OBJECT_LIST, valueType=NodeSelectorTerm, nullable=false, required=true, itemOperation="nodeSelectorTermsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    NodeSelectorTerms nodeSelectorTermsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState nodeSelectorTermsPresence = PresenceState.ABSENT
    List<NodeSelectorTerm> getNodeSelectorTerms() { nodeSelectorTermsPresence == PresenceState.VALUE ? nodeSelectorTermsSlot.elements : null }
    @Builder.Method void nodeSelectorTerms(@DelegatesToBuilder(NodeSelectorTerms) Closure<?> body) {
        if (body == null) { nullNodeSelectorTerms(); return }
        nodeSelectorTermsSlot(body)
        nodeSelectorTermsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyNodeSelectorTerms() { nodeSelectorTermsSlot = null; nodeSelectorTermsSlot({}); nodeSelectorTermsPresence = PresenceState.VALUE }
    @Builder.Method void nullNodeSelectorTerms() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeSelector/properties/nodeSelectorTerms: field is not nullable") }
    @Builder.Method void omitNodeSelectorTerms() { nodeSelectorTermsSlot = null; nodeSelectorTermsPresence = PresenceState.ABSENT }

}
