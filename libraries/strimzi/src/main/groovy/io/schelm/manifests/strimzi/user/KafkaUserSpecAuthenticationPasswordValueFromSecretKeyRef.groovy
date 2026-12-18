// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthenticationPasswordValueFromSecretKeyRef {
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef/name (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef/properties/name)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String nameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState namePresence = PresenceState.ABSENT
    String getName() { namePresence == PresenceState.VALUE ? nameSlot : null }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
        namePresence = PresenceState.VALUE
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef/name (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    @TargetField(name="key", operation="key", presence="keyPresence", schemaPath="/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef/key (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef/properties/key)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String keySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState keyPresence = PresenceState.ABSENT
    String getKey() { keyPresence == PresenceState.VALUE ? keySlot : null }
    @Builder.Method void key(String supplied) {
        if (supplied == null) { nullKey(); return }
        keySlot = supplied
        keyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullKey() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef/key (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef/properties/key): field is not nullable") }
    @Builder.Method void omitKey() { keySlot = null; keyPresence = PresenceState.ABSENT }

}
