// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthentication {
    @TargetField(name="type", operation="type", presence="typePresence", schemaPath="/KafkaUser/spec/authentication/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/type)", shape=FieldShape.SCALAR, valueType=String, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String typeSlot
    PresenceState getTypePresence() { typeSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getType() { typeSlot }
    @Builder.Method void type(String supplied) {
        if (supplied == null) { nullType(); return }
        if (!["tls", "tls-external", "scram-sha-512"].contains(supplied)) throw new IllegalArgumentException("/KafkaUser/spec/authentication/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/type): unsupported value " + supplied)
        typeSlot = supplied
    }
    @Builder.Method void nullType() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/type (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/type): field is not nullable") }
    @Builder.Method void omitType() { typeSlot = null }

    @TargetField(name="password", operation="password", presence="passwordPresence", schemaPath="/KafkaUser/spec/authentication/password (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password)", shape=FieldShape.OBJECT, valueType=KafkaUserSpecAuthenticationPassword, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthenticationPassword passwordSlot
    PresenceState getPasswordPresence() { passwordSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    KafkaUserSpecAuthenticationPassword getPassword() { passwordSlot }
    @Builder.Method void password(@DelegatesToBuilder(KafkaUserSpecAuthenticationPassword) Closure<?> body) {
        if (body == null) { nullPassword(); return }
        passwordSlot(body)
    }
    @Builder.Method void nullPassword() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/password (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password): field is not nullable") }
    @Builder.Method void omitPassword() { passwordSlot = null }

}
