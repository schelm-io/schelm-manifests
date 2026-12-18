// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.rbac
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class PolicyRule {
    /** APIGroups is the name of the APIGroup that contains the resources.  If multiple API groups are specified, any action requested against one of the enumerated resources in any API group will be allowed. "" represents the core API group and "*" represents all API groups. */
    @TargetField(name="apiGroups", operation="apiGroups", presence="apiGroupsPresence", schemaPath="/Role/rules/*/apiGroups (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/apiGroups)", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="apiGroup")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PolicyRuleApiGroupsItems apiGroupsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState apiGroupsPresence = PresenceState.ABSENT
    List<String> getApiGroups() { apiGroupsPresence == PresenceState.VALUE ? apiGroupsSlot.elements : null }
    @Builder.Method void apiGroups(@DelegatesToBuilder(PolicyRuleApiGroupsItems) Closure<?> body) {
        if (body == null) { nullApiGroups(); return }
        apiGroupsSlot(body)
        apiGroupsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyApiGroups() { apiGroupsSlot = null; apiGroupsSlot({}); apiGroupsPresence = PresenceState.VALUE }
    @Builder.Method void nullApiGroups() { throw new IllegalArgumentException("/Role/rules/*/apiGroups (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/apiGroups): field is not nullable") }
    @Builder.Method void omitApiGroups() { apiGroupsSlot = null; apiGroupsPresence = PresenceState.ABSENT }

    /** Resources is a list of resources this rule applies to. '*' represents all resources. */
    @TargetField(name="resources", operation="resources", presence="resourcesPresence", schemaPath="/Role/rules/*/resources (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/resources)", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="resource")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PolicyRuleResourcesItems resourcesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState resourcesPresence = PresenceState.ABSENT
    List<String> getResources() { resourcesPresence == PresenceState.VALUE ? resourcesSlot.elements : null }
    @Builder.Method void resources(@DelegatesToBuilder(PolicyRuleResourcesItems) Closure<?> body) {
        if (body == null) { nullResources(); return }
        resourcesSlot(body)
        resourcesPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyResources() { resourcesSlot = null; resourcesSlot({}); resourcesPresence = PresenceState.VALUE }
    @Builder.Method void nullResources() { throw new IllegalArgumentException("/Role/rules/*/resources (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/resources): field is not nullable") }
    @Builder.Method void omitResources() { resourcesSlot = null; resourcesPresence = PresenceState.ABSENT }

    /** Verbs is a list of Verbs that apply to ALL the ResourceKinds contained in this rule. '*' represents all verbs. */
    @TargetField(name="verbs", operation="verbs", presence="verbsPresence", schemaPath="/Role/rules/*/verbs (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/verbs)", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=true, itemOperation="verb")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PolicyRuleVerbsItems verbsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState verbsPresence = PresenceState.ABSENT
    List<String> getVerbs() { verbsPresence == PresenceState.VALUE ? verbsSlot.elements : null }
    @Builder.Method void verbs(@DelegatesToBuilder(PolicyRuleVerbsItems) Closure<?> body) {
        if (body == null) { nullVerbs(); return }
        verbsSlot(body)
        verbsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyVerbs() { verbsSlot = null; verbsSlot({}); verbsPresence = PresenceState.VALUE }
    @Builder.Method void nullVerbs() { throw new IllegalArgumentException("/Role/rules/*/verbs (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/verbs): field is not nullable") }
    @Builder.Method void omitVerbs() { verbsSlot = null; verbsPresence = PresenceState.ABSENT }

    /** ResourceNames is an optional white list of names that the rule applies to.  An empty set means that everything is allowed. */
    @TargetField(name="resourceNames", operation="resourceNames", presence="resourceNamesPresence", schemaPath="/Role/rules/*/resourceNames (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/resourceNames)", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="resourceName")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PolicyRuleResourceNamesItems resourceNamesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState resourceNamesPresence = PresenceState.ABSENT
    List<String> getResourceNames() { resourceNamesPresence == PresenceState.VALUE ? resourceNamesSlot.elements : null }
    @Builder.Method void resourceNames(@DelegatesToBuilder(PolicyRuleResourceNamesItems) Closure<?> body) {
        if (body == null) { nullResourceNames(); return }
        resourceNamesSlot(body)
        resourceNamesPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyResourceNames() { resourceNamesSlot = null; resourceNamesSlot({}); resourceNamesPresence = PresenceState.VALUE }
    @Builder.Method void nullResourceNames() { throw new IllegalArgumentException("/Role/rules/*/resourceNames (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.PolicyRule/properties/resourceNames): field is not nullable") }
    @Builder.Method void omitResourceNames() { resourceNamesSlot = null; resourceNamesPresence = PresenceState.ABSENT }

}
