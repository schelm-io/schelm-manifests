// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthorization {
    @TargetField(name="type", operation="type", presence="typePresence", schemaPath="/KafkaUser/spec/authorization/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/type)", shape=FieldShape.SCALAR, valueType=String, required=true, itemOperation="acl")
    @Field(FieldType.PROTECTED) @Struct.Ignore String typeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState typePresence = PresenceState.ABSENT
    String getType() { typePresence == PresenceState.VALUE ? typeSlot : null }
    @Builder.Method void type(String supplied) {
        if (supplied == null) { nullType(); return }
        if (!["simple"].contains(supplied)) throw new IllegalArgumentException("/KafkaUser/spec/authorization/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/type): unsupported value " + supplied)
        typeSlot = supplied
        typePresence = PresenceState.VALUE
    }
    @Builder.Method void nullType() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/type): field is not nullable") }
    @Builder.Method void omitType() { typeSlot = null; typePresence = PresenceState.ABSENT }

    @TargetField(name="acls", operation="acls", presence="aclsPresence", schemaPath="/KafkaUser/spec/authorization/acls (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls)", shape=FieldShape.OBJECT_LIST, valueType=KafkaUserSpecAuthorizationAclsItem, required=true, itemOperation="acl")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthorizationAclsItems aclsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState aclsPresence = PresenceState.ABSENT
    List<KafkaUserSpecAuthorizationAclsItem> getAcls() { aclsPresence == PresenceState.VALUE ? aclsSlot.elements : null }
    @Builder.Method void acls(@DelegatesToBuilder(KafkaUserSpecAuthorizationAclsItems) Closure<?> body) {
        if (body == null) { nullAcls(); return }
        aclsSlot(body)
        aclsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyAcls() { aclsSlot = null; aclsSlot({}); aclsPresence = PresenceState.VALUE }
    @Builder.Method void nullAcls() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls): field is not nullable") }
    @Builder.Method void omitAcls() { aclsSlot = null; aclsPresence = PresenceState.ABSENT }

}
