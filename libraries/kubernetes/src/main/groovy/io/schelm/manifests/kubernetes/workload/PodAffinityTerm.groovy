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
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState labelSelectorPresence = PresenceState.ABSENT
    LabelSelector getLabelSelector() { labelSelectorPresence == PresenceState.VALUE ? labelSelectorSlot : null }
    @Builder.Method void labelSelector(@DelegatesToBuilder(LabelSelector) Closure<?> body) {
        if (body == null) { nullLabelSelector(); return }
        labelSelectorSlot(body)
        labelSelectorPresence = PresenceState.VALUE
    }
    @Builder.Method void nullLabelSelector() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector: field is not nullable") }
    @Builder.Method void omitLabelSelector() { labelSelectorSlot = null; labelSelectorPresence = PresenceState.ABSENT }

    /** namespaces specifies a static list of namespace names that the term applies to. The term is applied to the union of the namespaces listed in this field and the ones selected by namespaceSelector. null or empty namespaces list and null namespaceSelector means "this pod's namespace". */
    @TargetField(name="namespaces", operation="namespaces", presence="namespacesPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/namespaces", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="namespacesItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodAffinityTermNamespacesItems namespacesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState namespacesPresence = PresenceState.ABSENT
    List<String> getNamespaces() { namespacesPresence == PresenceState.VALUE ? namespacesSlot.elements : null }
    @Builder.Method void namespaces(@DelegatesToBuilder(PodAffinityTermNamespacesItems) Closure<?> body) {
        if (body == null) { nullNamespaces(); return }
        namespacesSlot(body)
        namespacesPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyNamespaces() { namespacesSlot = null; namespacesSlot({}); namespacesPresence = PresenceState.VALUE }
    @Builder.Method void nullNamespaces() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/namespaces: field is not nullable") }
    @Builder.Method void omitNamespaces() { namespacesSlot = null; namespacesPresence = PresenceState.ABSENT }

    /** This pod should be co-located (affinity) or not co-located (anti-affinity) with the pods matching the labelSelector in the specified namespaces, where co-located is defined as running on a node whose value of the label with key topologyKey matches that of any node on which any of the selected pods is running. Empty topologyKey is not allowed. */
    @TargetField(name="topologyKey", operation="topologyKey", presence="topologyKeyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/topologyKey", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="topologyKeyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String topologyKeySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState topologyKeyPresence = PresenceState.ABSENT
    String getTopologyKey() { topologyKeyPresence == PresenceState.VALUE ? topologyKeySlot : null }
    @Builder.Method void topologyKey(String supplied) {
        if (supplied == null) { nullTopologyKey(); return }
        topologyKeySlot = supplied
        topologyKeyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullTopologyKey() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinityTerm/properties/topologyKey: field is not nullable") }
    @Builder.Method void omitTopologyKey() { topologyKeySlot = null; topologyKeyPresence = PresenceState.ABSENT }

}
