// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthenticationPassword {
    @TargetField(name="valueFrom", operation="valueFrom", presence="valueFromPresence", schemaPath="/KafkaUser/spec/authentication/password/valueFrom (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom)", shape=FieldShape.OBJECT, valueType=KafkaUserSpecAuthenticationPasswordValueFrom, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthenticationPasswordValueFrom valueFromSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState valueFromPresence = PresenceState.ABSENT
    KafkaUserSpecAuthenticationPasswordValueFrom getValueFrom() { valueFromPresence == PresenceState.VALUE ? valueFromSlot : null }
    @Builder.Method void valueFrom(@DelegatesToBuilder(KafkaUserSpecAuthenticationPasswordValueFrom) Closure<?> body) {
        if (body == null) { nullValueFrom(); return }
        valueFromSlot(body)
        valueFromPresence = PresenceState.VALUE
    }
    @Builder.Method void nullValueFrom() { throw new IllegalArgumentException("/KafkaUser/spec/authentication/password/valueFrom (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authentication/properties/password/properties/valueFrom): field is not nullable") }
    @Builder.Method void omitValueFrom() { valueFromSlot = null; valueFromPresence = PresenceState.ABSENT }

}
