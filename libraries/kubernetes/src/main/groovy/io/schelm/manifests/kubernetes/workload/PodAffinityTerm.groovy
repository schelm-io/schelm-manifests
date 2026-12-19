// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class PodAffinityTerm {
    /** A label query over a set of resources, in this case pods. If it's null, this PodAffinityTerm matches with no Pods. */
    @TargetField(name="labelSelector", operation="labelSelector", presence="labelSelectorPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector", shape=FieldShape.OBJECT, valueType=LabelSelector, nullable=false, required=false, itemOperation="labelSelectorItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    LabelSelector labelSelectorSlot
    PresenceState getLabelSelectorPresence() { labelSelectorSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    LabelSelector getLabelSelector() { labelSelectorSlot }
    @Builder.Method void labelSelector(@DelegatesToBuilder(LabelSelector) Closure<?> body) {
        if (body == null) { nullLabelSelector(); return }
        labelSelectorSlot(body)
    }
    @Builder.Method void nullLabelSelector() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector: field is not nullable") }
    @Builder.Method void omitLabelSelector() { labelSelectorSlot = null }

    /** namespaces specifies a static list of namespace names that the term applies to. The term is applied to the union of the namespaces listed in this field and the ones selected by namespaceSelector. null or empty namespaces list and null namespaceSelector means "this pod's namespace". */
    @TargetField(name="namespaces", operation="namespaces", presence="namespacesPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/namespaces", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="namespacesItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodAffinityTermNamespacesItems namespacesSlot
    PresenceState getNamespacesPresence() { namespacesSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    List<String> getNamespaces() { namespacesSlot?.elements }
    @Builder.Method void namespaces(@DelegatesToBuilder(PodAffinityTermNamespacesItems) Closure<?> body) {
        if (body == null) { nullNamespaces(); return }
        namespacesSlot(body)
    }
    @Builder.Method void emptyNamespaces() { namespacesSlot = null; namespacesSlot({}) }
    @Builder.Method void nullNamespaces() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/namespaces: field is not nullable") }
    @Builder.Method void omitNamespaces() { namespacesSlot = null }

    /** This pod should be co-located (affinity) or not co-located (anti-affinity) with the pods matching the labelSelector in the specified namespaces, where co-located is defined as running on a node whose value of the label with key topologyKey matches that of any node on which any of the selected pods is running. Empty topologyKey is not allowed. */
    @TargetField(name="topologyKey", operation="topologyKey", presence="topologyKeyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/topologyKey", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="topologyKeyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String topologyKeySlot
    PresenceState getTopologyKeyPresence() { topologyKeySlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getTopologyKey() { topologyKeySlot }
    @Builder.Method void topologyKey(String supplied) {
        if (supplied == null) { nullTopologyKey(); return }
        topologyKeySlot = supplied
    }
    @Builder.Method void nullTopologyKey() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/topologyKey: field is not nullable") }
    @Builder.Method void omitTopologyKey() { topologyKeySlot = null }

}
