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
    /** Standard object's metadata. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#metadata */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/Ingress/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="metadataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ObjectMeta metadataSlot
    PresenceState getMetadataPresence() { metadataSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    ObjectMeta getMetadata() { metadataSlot }
    @Builder.Method void metadata(@DelegatesToBuilder(ObjectMeta) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/Ingress/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null }

    /** spec is the desired state of the Ingress. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#spec-and-status */
    @TargetField(name="spec", operation="spec", presence="specPresence", schemaPath="/Ingress/spec (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec)", shape=FieldShape.OBJECT, valueType=IngressSpec, nullable=false, required=false, itemOperation="specItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressSpec specSlot
    PresenceState getSpecPresence() { specSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    IngressSpec getSpec() { specSlot }
    @Builder.Method void spec(@DelegatesToBuilder(IngressSpec) Closure<?> body) {
        if (body == null) { nullSpec(); return }
        specSlot(body)
    }
    @Builder.Method void nullSpec() { throw new IllegalArgumentException("/Ingress/spec (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec): field is not nullable") }
    @Builder.Method void omitSpec() { specSlot = null }

}
