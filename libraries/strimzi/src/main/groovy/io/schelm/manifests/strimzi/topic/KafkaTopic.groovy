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
    /** APIVersion defines the versioned schema of this representation of an object. Servers should convert recognized schemas to the latest internal value, and may reject unrecognized values. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#resources */
    @TargetField(name="apiVersion", operation="apiVersion", presence="apiVersionPresence", schemaPath="/KafkaTopic/apiVersion (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/apiVersion)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="item")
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
    @Builder.Method void nullApiVersion() { throw new IllegalArgumentException("/KafkaTopic/apiVersion (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/apiVersion): field is not nullable") }
    @Builder.Method void omitApiVersion() { apiVersionSlot = null; apiVersionPresence = PresenceState.ABSENT }

    /** Kind is a string value representing the REST resource this object represents. Servers may infer this from the endpoint the client submits requests to. Cannot be updated. In CamelCase. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#types-kinds */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/KafkaTopic/kind (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="item")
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
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/KafkaTopic/kind (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    /** ObjectMeta is metadata that all persisted resources must have, which includes all objects users must create. */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/KafkaTopic/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="item")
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
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/KafkaTopic/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null; metadataPresence = PresenceState.ABSENT }

    /** The specification of the topic. */
    @TargetField(name="spec", operation="spec", presence="specPresence", schemaPath="/KafkaTopic/spec (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec)", shape=FieldShape.OBJECT, valueType=KafkaTopicSpec, nullable=false, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    KafkaTopicSpec specSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState specPresence = PresenceState.ABSENT
    KafkaTopicSpec getSpec() { specPresence == PresenceState.VALUE ? specSlot : null }
    @Builder.Method void spec(@DelegatesToBuilder(KafkaTopicSpec) Closure<?> body) {
        if (body == null) { nullSpec(); return }
        specSlot(body)
        specPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSpec() { throw new IllegalArgumentException("/KafkaTopic/spec (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec): field is not nullable") }
    @Builder.Method void omitSpec() { specSlot = null; specPresence = PresenceState.ABSENT }

}
