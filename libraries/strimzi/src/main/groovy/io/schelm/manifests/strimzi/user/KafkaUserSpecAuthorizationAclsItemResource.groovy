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
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState typePresence = PresenceState.ABSENT
    String getType() { typePresence == PresenceState.VALUE ? typeSlot : null }
    @Builder.Method void type(String supplied) {
        if (supplied == null) { nullType(); return }
        if (!["topic", "group", "cluster", "transactionalId"].contains(supplied)) throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/type): unsupported value " + supplied)
        typeSlot = supplied
        typePresence = PresenceState.VALUE
    }
    @Builder.Method void nullType() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/type): field is not nullable") }
    @Builder.Method void omitType() { typeSlot = null; typePresence = PresenceState.ABSENT }

    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/KafkaUser/spec/authorization/acls/*/resource/name (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/name)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String nameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState namePresence = PresenceState.ABSENT
    String getName() { namePresence == PresenceState.VALUE ? nameSlot : null }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
        namePresence = PresenceState.VALUE
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/name (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    @TargetField(name="patternType", operation="patternType", presence="patternTypePresence", schemaPath="/KafkaUser/spec/authorization/acls/*/resource/patternType (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/patternType)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String patternTypeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState patternTypePresence = PresenceState.ABSENT
    String getPatternType() { patternTypePresence == PresenceState.VALUE ? patternTypeSlot : null }
    @Builder.Method void patternType(String supplied) {
        if (supplied == null) { nullPatternType(); return }
        if (!["literal", "prefix"].contains(supplied)) throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/patternType (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/patternType): unsupported value " + supplied)
        patternTypeSlot = supplied
        patternTypePresence = PresenceState.VALUE
    }
    @Builder.Method void nullPatternType() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource/patternType (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource/properties/patternType): field is not nullable") }
    @Builder.Method void omitPatternType() { patternTypeSlot = null; patternTypePresence = PresenceState.ABSENT }

}
