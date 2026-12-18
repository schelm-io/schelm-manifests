// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.rbac
import io.schelm.manifests.base.metadata.ObjectMeta
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(apiVersion="rbac.authorization.k8s.io/v1", kind="RoleBinding", scope=TargetResource.Scope.NAMESPACED, schemaSha256="483500149ee52ce5753d75f5639101d985bb4f5e902cc05b1ba7627465d62446")
class RoleBinding {
    /** APIVersion defines the versioned schema of this representation of an object. Servers should convert recognized schemas to the latest internal value, and may reject unrecognized values. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#resources */
    @TargetField(name="apiVersion", operation="apiVersion", presence="apiVersionPresence", schemaPath="/RoleBinding/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/apiVersion)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="apiVersionItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String apiVersionSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState apiVersionPresence = PresenceState.ABSENT
    String getApiVersion() { apiVersionPresence == PresenceState.VALUE ? apiVersionSlot : null }
    @Builder.Method void apiVersion(String supplied) {
        if (supplied == null) { nullApiVersion(); return }
        apiVersionSlot = supplied
        apiVersionPresence = PresenceState.VALUE
    }
    @Builder.Method void nullApiVersion() { throw new IllegalArgumentException("/RoleBinding/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/apiVersion): field is not nullable") }
    @Builder.Method void omitApiVersion() { apiVersionSlot = null; apiVersionPresence = PresenceState.ABSENT }

    /** Kind is a string value representing the REST resource this object represents. Servers may infer this from the endpoint the client submits requests to. Cannot be updated. In CamelCase. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#types-kinds */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/RoleBinding/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="kindItem")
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
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/RoleBinding/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    /** Standard object's metadata. */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/RoleBinding/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="metadataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ObjectMeta metadataSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState metadataPresence = PresenceState.ABSENT
    ObjectMeta getMetadata() { metadataPresence == PresenceState.VALUE ? metadataSlot : null }
    @Builder.Method void metadata(@DelegatesToBuilder(ObjectMeta) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
        metadataPresence = PresenceState.VALUE
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/RoleBinding/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null; metadataPresence = PresenceState.ABSENT }

    /** RoleRef can reference a Role in the current namespace or a ClusterRole in the global namespace. If the RoleRef cannot be resolved, the Authorizer must return an error. This field is immutable. */
    @TargetField(name="roleRef", operation="roleRef", presence="roleRefPresence", schemaPath="/RoleBinding/roleRef (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef)", shape=FieldShape.OBJECT, valueType=RoleBindingRoleRef, nullable=false, required=true, itemOperation="roleRefItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    RoleBindingRoleRef roleRefSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState roleRefPresence = PresenceState.ABSENT
    RoleBindingRoleRef getRoleRef() { roleRefPresence == PresenceState.VALUE ? roleRefSlot : null }
    @Builder.Method void roleRef(@DelegatesToBuilder(RoleBindingRoleRef) Closure<?> body) {
        if (body == null) { nullRoleRef(); return }
        roleRefSlot(body)
        roleRefPresence = PresenceState.VALUE
    }
    @Builder.Method void nullRoleRef() { throw new IllegalArgumentException("/RoleBinding/roleRef (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef): field is not nullable") }
    @Builder.Method void omitRoleRef() { roleRefSlot = null; roleRefPresence = PresenceState.ABSENT }

    /** Subjects holds references to the objects the role applies to. */
    @TargetField(name="subjects", operation="subjects", presence="subjectsPresence", schemaPath="/RoleBinding/subjects (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/subjects)", shape=FieldShape.OBJECT_LIST, valueType=RoleBindingSubject, nullable=false, required=false, itemOperation="subject")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    RoleBindingSubjects subjectsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState subjectsPresence = PresenceState.ABSENT
    List<RoleBindingSubject> getSubjects() { subjectsPresence == PresenceState.VALUE ? subjectsSlot.elements : null }
    @Builder.Method void subjects(@DelegatesToBuilder(RoleBindingSubjects) Closure<?> body) {
        if (body == null) { nullSubjects(); return }
        subjectsSlot(body)
        subjectsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptySubjects() { subjectsSlot = null; subjectsSlot({}); subjectsPresence = PresenceState.VALUE }
    @Builder.Method void nullSubjects() { throw new IllegalArgumentException("/RoleBinding/subjects (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/subjects): field is not nullable") }
    @Builder.Method void omitSubjects() { subjectsSlot = null; subjectsPresence = PresenceState.ABSENT }

}
