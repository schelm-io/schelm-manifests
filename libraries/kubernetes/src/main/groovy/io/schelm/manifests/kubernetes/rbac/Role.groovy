// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.rbac
import io.schelm.manifests.base.metadata.ObjectMeta
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(apiVersion="rbac.authorization.k8s.io/v1", kind="Role", scope=TargetResource.Scope.NAMESPACED, schemaSha256="483500149ee52ce5753d75f5639101d985bb4f5e902cc05b1ba7627465d62446")
class Role {
    /** Standard object's metadata. */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/Role/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="metadataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ObjectMeta metadataSlot
    PresenceState getMetadataPresence() { metadataSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    ObjectMeta getMetadata() { metadataSlot }
    @Builder.Method void metadata(@DelegatesToBuilder(ObjectMeta) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/Role/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null }

    /** Rules holds all the PolicyRules for this Role */
    @TargetField(name="rules", operation="rules", presence="rulesPresence", schemaPath="/Role/rules (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Role/properties/rules)", shape=FieldShape.OBJECT_LIST, valueType=PolicyRule, nullable=false, required=false, itemOperation="rule")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    RoleRules rulesSlot
    PresenceState getRulesPresence() { rulesSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    List<PolicyRule> getRules() { rulesSlot?.elements }
    @Builder.Method void rules(@DelegatesToBuilder(RoleRules) Closure<?> body) {
        if (body == null) { nullRules(); return }
        rulesSlot(body)
    }
    @Builder.Method void emptyRules() { rulesSlot = null; rulesSlot({}) }
    @Builder.Method void nullRules() { throw new IllegalArgumentException("/Role/rules (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Role/properties/rules): field is not nullable") }
    @Builder.Method void omitRules() { rulesSlot = null }

}
