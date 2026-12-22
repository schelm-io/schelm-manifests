// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.topic
import io.schelm.manifests.base.metadata.ObjectMeta
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; bootstrap lineage and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(scope=TargetResource.Scope.NAMESPACED, apiVersion="kafka.strimzi.io/v1", kind="KafkaTopic", schemaSha256="36390f0731c699448076d4ee739e8b7f331d083e91a7fb71500aaa830ab1127e")
class KafkaTopic {
    /** ObjectMeta is metadata that all persisted resources must have, which includes all objects users must create. */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/KafkaTopic/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ObjectMeta metadataSlot
    PresenceState getMetadataPresence() { metadataSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    ObjectMeta getMetadata() { metadataSlot }
    @Builder.Method void metadata(@DelegatesToBuilder(ObjectMeta) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/KafkaTopic/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null }

    /** The specification of the topic. */
    @TargetField(name="spec", operation="spec", presence="specPresence", schemaPath="/KafkaTopic/spec (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec)", shape=FieldShape.OBJECT, valueType=KafkaTopicSpec, nullable=false, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    KafkaTopicSpec specSlot
    PresenceState getSpecPresence() { specSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    KafkaTopicSpec getSpec() { specSlot }
    @Builder.Method void spec(@DelegatesToBuilder(KafkaTopicSpec) Closure<?> body) {
        if (body == null) { nullSpec(); return }
        specSlot(body)
    }
    @Builder.Method void nullSpec() { throw new IllegalArgumentException("/KafkaTopic/spec (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec): field is not nullable") }
    @Builder.Method void omitSpec() { specSlot = null }

}
