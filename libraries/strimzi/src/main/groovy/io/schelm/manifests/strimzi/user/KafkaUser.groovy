// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import io.schelm.manifests.base.metadata.ObjectMeta
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(scope=TargetResource.Scope.NAMESPACED, apiVersion="kafka.strimzi.io/v1", kind="KafkaUser", schemaSha256="c7e91b9b027a516b43dc7d369e781ee23a6ea177ae15fe0c33af6f722e26e05f")
class KafkaUser {
    @TargetField(name="apiVersion", operation="apiVersion", presence="apiVersionPresence", schemaPath="/KafkaUser/apiVersion (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/apiVersion)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String apiVersionSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState apiVersionPresence = PresenceState.ABSENT
    String getApiVersion() { apiVersionPresence == PresenceState.VALUE ? apiVersionSlot : null }
    @Builder.Method void apiVersion(String supplied) {
        if (supplied == null) { nullApiVersion(); return }
        apiVersionSlot = supplied
        apiVersionPresence = PresenceState.VALUE
    }
    @Builder.Method void nullApiVersion() { throw new IllegalArgumentException("/KafkaUser/apiVersion (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/apiVersion): field is not nullable") }
    @Builder.Method void omitApiVersion() { apiVersionSlot = null; apiVersionPresence = PresenceState.ABSENT }

    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/KafkaUser/kind (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/kind)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String kindSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState kindPresence = PresenceState.ABSENT
    String getKind() { kindPresence == PresenceState.VALUE ? kindSlot : null }
    @Builder.Method void kind(String supplied) {
        if (supplied == null) { nullKind(); return }
        kindSlot = supplied
        kindPresence = PresenceState.VALUE
    }
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/KafkaUser/kind (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/KafkaUser/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore ObjectMeta metadataSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState metadataPresence = PresenceState.ABSENT
    ObjectMeta getMetadata() { metadataPresence == PresenceState.VALUE ? metadataSlot : null }
    @Builder.Method void metadata(@DelegatesToBuilder(ObjectMeta) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
        metadataPresence = PresenceState.VALUE
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/KafkaUser/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null; metadataPresence = PresenceState.ABSENT }

    @TargetField(name="spec", operation="spec", presence="specPresence", schemaPath="/KafkaUser/spec (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec)", shape=FieldShape.OBJECT, valueType=KafkaUserSpec, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpec specSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState specPresence = PresenceState.ABSENT
    KafkaUserSpec getSpec() { specPresence == PresenceState.VALUE ? specSlot : null }
    @Builder.Method void spec(@DelegatesToBuilder(KafkaUserSpec) Closure<?> body) {
        if (body == null) { nullSpec(); return }
        specSlot(body)
        specPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSpec() { throw new IllegalArgumentException("/KafkaUser/spec (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec): field is not nullable") }
    @Builder.Method void omitSpec() { specSlot = null; specPresence = PresenceState.ABSENT }

}
