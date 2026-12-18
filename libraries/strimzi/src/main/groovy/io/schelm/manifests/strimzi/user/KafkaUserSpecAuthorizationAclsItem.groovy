// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthorizationAclsItem {
    @TargetField(name="resource", operation="resource", presence="resourcePresence", schemaPath="/KafkaUser/spec/authorization/acls/*/resource (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource)", shape=FieldShape.OBJECT, valueType=KafkaUserSpecAuthorizationAclsItemResource, required=true, itemOperation="operation")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthorizationAclsItemResource resourceSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState resourcePresence = PresenceState.ABSENT
    KafkaUserSpecAuthorizationAclsItemResource getResource() { resourcePresence == PresenceState.VALUE ? resourceSlot : null }
    @Builder.Method void resource(@DelegatesToBuilder(KafkaUserSpecAuthorizationAclsItemResource) Closure<?> body) {
        if (body == null) { nullResource(); return }
        resourceSlot(body)
        resourcePresence = PresenceState.VALUE
    }
    @Builder.Method void nullResource() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/resource (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/resource): field is not nullable") }
    @Builder.Method void omitResource() { resourceSlot = null; resourcePresence = PresenceState.ABSENT }

    @TargetField(name="operations", operation="operations", presence="operationsPresence", schemaPath="/KafkaUser/spec/authorization/acls/*/operations (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/operations)", shape=FieldShape.SCALAR_LIST, valueType=KafkaUserAclOperation, required=true, itemOperation="operation")
    @Field(FieldType.PROTECTED) @Struct.Ignore KafkaUserSpecAuthorizationAclsItemOperationsItems operationsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState operationsPresence = PresenceState.ABSENT
    List<KafkaUserAclOperation> getOperations() { operationsPresence == PresenceState.VALUE ? operationsSlot.elements : null }
    @Builder.Method void operations(@DelegatesToBuilder(KafkaUserSpecAuthorizationAclsItemOperationsItems) Closure<?> body) {
        if (body == null) { nullOperations(); return }
        operationsSlot(body)
        operationsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyOperations() { operationsSlot = null; operationsSlot({}); operationsPresence = PresenceState.VALUE }
    @Builder.Method void nullOperations() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/operations (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/operations): field is not nullable") }
    @Builder.Method void omitOperations() { operationsSlot = null; operationsPresence = PresenceState.ABSENT }

    @TargetField(name="host", operation="host", presence="hostPresence", schemaPath="/KafkaUser/spec/authorization/acls/*/host (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/host)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="operation")
    @Field(FieldType.PROTECTED) @Struct.Ignore String hostSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState hostPresence = PresenceState.ABSENT
    String getHost() { hostPresence == PresenceState.VALUE ? hostSlot : null }
    @Builder.Method void host(String supplied) {
        if (supplied == null) { nullHost(); return }
        hostSlot = supplied
        hostPresence = PresenceState.VALUE
    }
    @Builder.Method void nullHost() { throw new IllegalArgumentException("/KafkaUser/spec/authorization/acls/*/host (kafkauser-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/authorization/properties/acls/items/properties/host): field is not nullable") }
    @Builder.Method void omitHost() { hostSlot = null; hostPresence = PresenceState.ABSENT }

}
