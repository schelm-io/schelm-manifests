// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.rbac
import io.schelm.manifests.base.metadata.ObjectMeta
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(apiVersion="v1", kind="ServiceAccount", scope=TargetResource.Scope.NAMESPACED, schemaSha256="483500149ee52ce5753d75f5639101d985bb4f5e902cc05b1ba7627465d62446")
class ServiceAccount {
    /** APIVersion defines the versioned schema of this representation of an object. Servers should convert recognized schemas to the latest internal value, and may reject unrecognized values. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#resources */
    @TargetField(name="apiVersion", operation="apiVersion", presence="apiVersionPresence", schemaPath="/ServiceAccount/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/apiVersion)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="apiVersionItem")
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
    @Builder.Method void nullApiVersion() { throw new IllegalArgumentException("/ServiceAccount/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/apiVersion): field is not nullable") }
    @Builder.Method void omitApiVersion() { apiVersionSlot = null; apiVersionPresence = PresenceState.ABSENT }

    /** Kind is a string value representing the REST resource this object represents. Servers may infer this from the endpoint the client submits requests to. Cannot be updated. In CamelCase. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#types-kinds */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/ServiceAccount/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="kindItem")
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
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/ServiceAccount/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    /** Standard object's metadata. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#metadata */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/ServiceAccount/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="metadataItem")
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
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/ServiceAccount/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null; metadataPresence = PresenceState.ABSENT }

    /** AutomountServiceAccountToken indicates whether pods running as this service account should have an API token automatically mounted. Can be overridden at the pod level. */
    @TargetField(name="automountServiceAccountToken", operation="automountServiceAccountToken", presence="automountServiceAccountTokenPresence", schemaPath="/ServiceAccount/automountServiceAccountToken (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/automountServiceAccountToken)", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="automountServiceAccountTokenItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean automountServiceAccountTokenSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState automountServiceAccountTokenPresence = PresenceState.ABSENT
    Boolean getAutomountServiceAccountToken() { automountServiceAccountTokenPresence == PresenceState.VALUE ? automountServiceAccountTokenSlot : null }
    @Builder.Method void automountServiceAccountToken(Boolean supplied) {
        if (supplied == null) { nullAutomountServiceAccountToken(); return }
        automountServiceAccountTokenSlot = supplied
        automountServiceAccountTokenPresence = PresenceState.VALUE
    }
    @Builder.Method void nullAutomountServiceAccountToken() { throw new IllegalArgumentException("/ServiceAccount/automountServiceAccountToken (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/automountServiceAccountToken): field is not nullable") }
    @Builder.Method void omitAutomountServiceAccountToken() { automountServiceAccountTokenSlot = null; automountServiceAccountTokenPresence = PresenceState.ABSENT }

    /** ImagePullSecrets is a list of references to secrets in the same namespace to use for pulling any images in pods that reference this ServiceAccount. ImagePullSecrets are distinct from Secrets because Secrets can be mounted in the pod, but ImagePullSecrets are only accessed by the kubelet. More info: https://kubernetes.io/docs/concepts/containers/images/#specifying-imagepullsecrets-on-a-pod */
    @TargetField(name="imagePullSecrets", operation="imagePullSecrets", presence="imagePullSecretsPresence", schemaPath="/ServiceAccount/imagePullSecrets (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/imagePullSecrets)", shape=FieldShape.OBJECT_LIST, valueType=ImagePullSecret, nullable=false, required=false, itemOperation="secret")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ImagePullSecrets imagePullSecretsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState imagePullSecretsPresence = PresenceState.ABSENT
    List<ImagePullSecret> getImagePullSecrets() { imagePullSecretsPresence == PresenceState.VALUE ? imagePullSecretsSlot.elements : null }
    @Builder.Method void imagePullSecrets(@DelegatesToBuilder(ImagePullSecrets) Closure<?> body) {
        if (body == null) { nullImagePullSecrets(); return }
        imagePullSecretsSlot(body)
        imagePullSecretsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyImagePullSecrets() { imagePullSecretsSlot = null; imagePullSecretsSlot({}); imagePullSecretsPresence = PresenceState.VALUE }
    @Builder.Method void nullImagePullSecrets() { throw new IllegalArgumentException("/ServiceAccount/imagePullSecrets (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceAccount/properties/imagePullSecrets): field is not nullable") }
    @Builder.Method void omitImagePullSecrets() { imagePullSecretsSlot = null; imagePullSecretsPresence = PresenceState.ABSENT }

}
