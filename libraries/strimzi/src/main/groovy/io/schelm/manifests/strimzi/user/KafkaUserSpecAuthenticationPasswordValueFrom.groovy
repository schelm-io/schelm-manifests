// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthenticationPasswordValueFrom {
    @TargetField(name="secretKeyRef", operation="secretKeyRef", presence="secretKeyRefPresence", schemaPath="/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef)", shape=FieldShape.OBJECT, valueType=KafkaUserSpecAuthenticationPasswordValueFromSecretKeyRef, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthenticationPasswordValueFromSecretKeyRef secretKeyRefSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState secretKeyRefPresence = PresenceState.ABSENT
    KafkaUserSpecAuthenticationPasswordValueFromSecretKeyRef getSecretKeyRef() { secretKeyRefPresence == PresenceState.VALUE ? secretKeyRefSlot : null }
    @Builder.Method void secretKeyRef(@DelegatesToBuilder(KafkaUserSpecAuthenticationPasswordValueFromSecretKeyRef) Closure<?> body) {
        if (body == null) { nullSecretKeyRef(); return }
        secretKeyRefSlot(body)
        secretKeyRefPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSecretKeyRef() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/password/valueFrom/secretKeyRef (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom/properties/secretKeyRef): field is not nullable") }
    @Builder.Method void omitSecretKeyRef() { secretKeyRefSlot = null; secretKeyRefPresence = PresenceState.ABSENT }

}
