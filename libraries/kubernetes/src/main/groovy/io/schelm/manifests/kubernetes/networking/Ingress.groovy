// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import io.schelm.manifests.base.metadata.ObjectMeta
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(apiVersion="networking.k8s.io/v1", kind="Ingress", scope=TargetResource.Scope.NAMESPACED, schemaSha256="483500149ee52ce5753d75f5639101d985bb4f5e902cc05b1ba7627465d62446")
class Ingress {
    /** APIVersion defines the versioned schema of this representation of an object. Servers should convert recognized schemas to the latest internal value, and may reject unrecognized values. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#resources */
    @TargetField(name="apiVersion", operation="apiVersion", presence="apiVersionPresence", schemaPath="/Ingress/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.Ingress/properties/apiVersion)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="apiVersionItem")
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
    @Builder.Method void nullApiVersion() { throw new IllegalArgumentException("/Ingress/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.Ingress/properties/apiVersion): field is not nullable") }
    @Builder.Method void omitApiVersion() { apiVersionSlot = null; apiVersionPresence = PresenceState.ABSENT }

    /** Kind is a string value representing the REST resource this object represents. Servers may infer this from the endpoint the client submits requests to. Cannot be updated. In CamelCase. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#types-kinds */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/Ingress/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.Ingress/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="kindItem")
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
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/Ingress/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.Ingress/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    /** Standard object's metadata. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#metadata */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/Ingress/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="metadataItem")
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
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/Ingress/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null; metadataPresence = PresenceState.ABSENT }

    /** spec is the desired state of the Ingress. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#spec-and-status */
    @TargetField(name="spec", operation="spec", presence="specPresence", schemaPath="/Ingress/spec (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec)", shape=FieldShape.OBJECT, valueType=IngressSpec, nullable=false, required=false, itemOperation="specItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressSpec specSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState specPresence = PresenceState.ABSENT
    IngressSpec getSpec() { specPresence == PresenceState.VALUE ? specSlot : null }
    @Builder.Method void spec(@DelegatesToBuilder(IngressSpec) Closure<?> body) {
        if (body == null) { nullSpec(); return }
        specSlot(body)
        specPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSpec() { throw new IllegalArgumentException("/Ingress/spec (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec): field is not nullable") }
    @Builder.Method void omitSpec() { specSlot = null; specPresence = PresenceState.ABSENT }

}
