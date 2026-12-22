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
    /** Standard object's metadata. */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/RoleBinding/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="metadataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ObjectMeta metadataSlot
    PresenceState getMetadataPresence() { metadataSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    ObjectMeta getMetadata() { metadataSlot }
    @Builder.Method void metadata(@DelegatesToBuilder(ObjectMeta) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/RoleBinding/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null }

    /** RoleRef can reference a Role in the current namespace or a ClusterRole in the global namespace. If the RoleRef cannot be resolved, the Authorizer must return an error. This field is immutable. */
    @TargetField(name="roleRef", operation="roleRef", presence="roleRefPresence", schemaPath="/RoleBinding/roleRef (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef)", shape=FieldShape.OBJECT, valueType=RoleBindingRoleRef, nullable=false, required=true, itemOperation="roleRefItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    RoleBindingRoleRef roleRefSlot
    PresenceState getRoleRefPresence() { roleRefSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    RoleBindingRoleRef getRoleRef() { roleRefSlot }
    @Builder.Method void roleRef(@DelegatesToBuilder(RoleBindingRoleRef) Closure<?> body) {
        if (body == null) { nullRoleRef(); return }
        roleRefSlot(body)
    }
    @Builder.Method void nullRoleRef() { throw new IllegalArgumentException("/RoleBinding/roleRef (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleRef): field is not nullable") }
    @Builder.Method void omitRoleRef() { roleRefSlot = null }

    /** Subjects holds references to the objects the role applies to. */
    @TargetField(name="subjects", operation="subjects", presence="subjectsPresence", schemaPath="/RoleBinding/subjects (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/subjects)", shape=FieldShape.OBJECT_LIST, valueType=RoleBindingSubject, nullable=false, required=false, itemOperation="subject")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    RoleBindingSubjects subjectsSlot
    PresenceState getSubjectsPresence() { subjectsSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    List<RoleBindingSubject> getSubjects() { subjectsSlot?.elements }
    @Builder.Method void subjects(@DelegatesToBuilder(RoleBindingSubjects) Closure<?> body) {
        if (body == null) { nullSubjects(); return }
        subjectsSlot(body)
    }
    @Builder.Method void emptySubjects() { subjectsSlot = null; subjectsSlot({}) }
    @Builder.Method void nullSubjects() { throw new IllegalArgumentException("/RoleBinding/subjects (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.rbac.v1.RoleBinding/properties/subjects): field is not nullable") }
    @Builder.Method void omitSubjects() { subjectsSlot = null }

}
