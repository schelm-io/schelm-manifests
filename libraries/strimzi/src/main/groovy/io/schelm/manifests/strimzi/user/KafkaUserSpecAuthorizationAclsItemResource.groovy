// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthorizationAclsItemResource {
    @TargetField(name="type", operation="type", presence="typePresence", schemaPath="/KafkaUser/spec/authorization/acls/*/resource/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/type)", shape=FieldShape.SCALAR, valueType=String, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String typeSlot
    PresenceState getTypePresence() { typeSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getType() { typeSlot }
    @Builder.Method void type(String supplied) {
        if (supplied == null) { nullType(); return }
        if (!["topic", "group", "cluster", "transactionalId"].contains(supplied)) throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/type): unsupported value " + supplied)
        typeSlot = supplied
    }
    @Builder.Method void nullType() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/type): field is not nullable") }
    @Builder.Method void omitType() { typeSlot = null }

    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/KafkaUser/spec/authorization/acls/*/resource/name (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/name)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String nameSlot
    PresenceState getNamePresence() { nameSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getName() { nameSlot }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/name (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null }

    @TargetField(name="patternType", operation="patternType", presence="patternTypePresence", schemaPath="/KafkaUser/spec/authorization/acls/*/resource/patternType (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/patternType)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String patternTypeSlot
    PresenceState getPatternTypePresence() { patternTypeSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getPatternType() { patternTypeSlot }
    @Builder.Method void patternType(String supplied) {
        if (supplied == null) { nullPatternType(); return }
        if (!["literal", "prefix"].contains(supplied)) throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/patternType (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/patternType): unsupported value " + supplied)
        patternTypeSlot = supplied
    }
    @Builder.Method void nullPatternType() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/patternType (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/patternType): field is not nullable") }
    @Builder.Method void omitPatternType() { patternTypeSlot = null }

}
