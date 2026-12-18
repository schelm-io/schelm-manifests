// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.rbac
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class RoleBindingSubject {
    /** APIGroup holds the API group of the referenced subject. Defaults to "" for ServiceAccount subjects. Defaults to "rbac.authorization.k8s.io" for User and Group subjects. */
    @TargetField(name="apiGroup", operation="apiGroup", presence="apiGroupPresence", schemaPath="/RoleBinding/subjects/*/apiGroup (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/apiGroup)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="apiGroupItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String apiGroupSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState apiGroupPresence = PresenceState.ABSENT
    String getApiGroup() { apiGroupPresence == PresenceState.VALUE ? apiGroupSlot : null }
    @Builder.Method void apiGroup(String supplied) {
        if (supplied == null) { nullApiGroup(); return }
        apiGroupSlot = supplied
        apiGroupPresence = PresenceState.VALUE
    }
    @Builder.Method void nullApiGroup() { throw new IllegalArgumentException("/RoleBinding/subjects/*/apiGroup (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/apiGroup): field is not nullable") }
    @Builder.Method void omitApiGroup() { apiGroupSlot = null; apiGroupPresence = PresenceState.ABSENT }

    /** Kind of object being referenced. Values defined by this API group are "User", "Group", and "ServiceAccount". If the Authorizer does not recognized the kind value, the Authorizer should report an error. */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/RoleBinding/subjects/*/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="kindItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String kindSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState kindPresence = PresenceState.ABSENT
    String getKind() { kindPresence == PresenceState.VALUE ? kindSlot : null }
    @Builder.Method void kind(String supplied) {
        if (supplied == null) { nullKind(); return }
        kindSlot = supplied
        kindPresence = PresenceState.VALUE
    }
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/RoleBinding/subjects/*/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    /** Name of the object being referenced. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/RoleBinding/subjects/*/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/name)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState namePresence = PresenceState.ABSENT
    String getName() { namePresence == PresenceState.VALUE ? nameSlot : null }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
        namePresence = PresenceState.VALUE
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/RoleBinding/subjects/*/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** Namespace of the referenced object.  If the object kind is non-namespace, such as "User" or "Group", and this value is not empty the Authorizer should report an error. */
    @TargetField(name="namespace", operation="namespace", presence="namespacePresence", schemaPath="/RoleBinding/subjects/*/namespace (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/namespace)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="namespaceItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String namespaceSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState namespacePresence = PresenceState.ABSENT
    String getNamespace() { namespacePresence == PresenceState.VALUE ? namespaceSlot : null }
    @Builder.Method void namespace(String supplied) {
        if (supplied == null) { nullNamespace(); return }
        namespaceSlot = supplied
        namespacePresence = PresenceState.VALUE
    }
    @Builder.Method void nullNamespace() { throw new IllegalArgumentException("/RoleBinding/subjects/*/namespace (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.Subject/properties/namespace): field is not nullable") }
    @Builder.Method void omitNamespace() { namespaceSlot = null; namespacePresence = PresenceState.ABSENT }

}
