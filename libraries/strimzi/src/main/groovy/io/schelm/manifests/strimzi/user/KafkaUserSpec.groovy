// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpec {
    @TargetField(name="authentication", operation="authentication", presence="authenticationPresence", schemaPath="/KafkaUser/spec/authentication (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication)", shape=FieldShape.OBJECT, valueType=KafkaUserSpecAuthentication, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthentication authenticationSlot
    PresenceState getAuthenticationPresence() { authenticationSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    KafkaUserSpecAuthentication getAuthentication() { authenticationSlot }
    @Builder.Method void authentication(@DelegatesToBuilder(KafkaUserSpecAuthentication) Closure<?> body) {
        if (body == null) { nullAuthentication(); return }
        authenticationSlot(body)
    }
    @Builder.Method void nullAuthentication() { throw new IllegalArgumentException("/KafkaUser/spec/authentication (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication): field is not nullable") }
    @Builder.Method void omitAuthentication() { authenticationSlot = null }

    @TargetField(name="authorization", operation="authorization", presence="authorizationPresence", schemaPath="/KafkaUser/spec/authorization (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization)", shape=FieldShape.OBJECT, valueType=KafkaUserSpecAuthorization, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthorization authorizationSlot
    PresenceState getAuthorizationPresence() { authorizationSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    KafkaUserSpecAuthorization getAuthorization() { authorizationSlot }
    @Builder.Method void authorization(@DelegatesToBuilder(KafkaUserSpecAuthorization) Closure<?> body) {
        if (body == null) { nullAuthorization(); return }
        authorizationSlot(body)
    }
    @Builder.Method void nullAuthorization() { throw new IllegalArgumentException("/KafkaUser/spec/authorization (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization): field is not nullable") }
    @Builder.Method void omitAuthorization() { authorizationSlot = null }

}
