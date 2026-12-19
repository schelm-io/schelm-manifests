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
    PresenceState getNamePresence() { nameSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getName() { nameSlot }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef/name (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null }

    @TargetField(name="key", operation="key", presence="keyPresence", schemaPath="/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef/key (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef/properties/key)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String keySlot
    PresenceState getKeyPresence() { keySlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getKey() { keySlot }
    @Builder.Method void key(String supplied) {
        if (supplied == null) { nullKey(); return }
        keySlot = supplied
    }
    @Builder.Method void nullKey() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef/key (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef/properties/key): field is not nullable") }
    @Builder.Method void omitKey() { keySlot = null }

}
