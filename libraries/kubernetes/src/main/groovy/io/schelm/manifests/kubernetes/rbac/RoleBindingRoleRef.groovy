// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.rbac
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class RoleBindingRoleRef {
    /** APIGroup is the group for the resource being referenced */
    @TargetField(name="apiGroup", operation="apiGroup", presence="apiGroupPresence", schemaPath="/RoleBinding/roleRef/apiGroup (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef/properties/apiGroup)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="apiGroupItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String apiGroupSlot
    PresenceState getApiGroupPresence() { apiGroupSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getApiGroup() { apiGroupSlot }
    @Builder.Method void apiGroup(String supplied) {
        if (supplied == null) { nullApiGroup(); return }
        apiGroupSlot = supplied
    }
    @Builder.Method void nullApiGroup() { throw new IllegalArgumentException("/RoleBinding/roleRef/apiGroup (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef/properties/apiGroup): field is not nullable") }
    @Builder.Method void omitApiGroup() { apiGroupSlot = null }

    /** Kind is the type of resource being referenced */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/RoleBinding/roleRef/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="kindItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String kindSlot
    PresenceState getKindPresence() { kindSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getKind() { kindSlot }
    @Builder.Method void kind(String supplied) {
        if (supplied == null) { nullKind(); return }
        kindSlot = supplied
    }
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/RoleBinding/roleRef/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null }

    /** Name is the name of resource being referenced */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/RoleBinding/roleRef/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef/properties/name)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nameSlot
    PresenceState getNamePresence() { nameSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getName() { nameSlot }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/RoleBinding/roleRef/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null }

}
