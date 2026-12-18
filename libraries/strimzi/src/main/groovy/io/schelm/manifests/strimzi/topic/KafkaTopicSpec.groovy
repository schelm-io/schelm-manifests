// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.topic
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; bootstrap lineage and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaTopicSpec {
    /** The name of the topic. When absent this will default to the metadata.name of the topic. It is recommended to not set this unless the topic name is not a valid Kubernetes resource name. */
    @TargetField(name="topicName", operation="topicName", presence="topicNamePresence", schemaPath="/KafkaTopic/spec/topicName (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/topicName)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String topicNameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState topicNamePresence = PresenceState.ABSENT
    String getTopicName() { topicNamePresence == PresenceState.VALUE ? topicNameSlot : null }
    @Builder.Method void topicName(String supplied) {
        if (supplied == null) { nullTopicName(); return }
        topicNameSlot = supplied
        topicNamePresence = PresenceState.VALUE
    }
    @Builder.Method void nullTopicName() { throw new IllegalArgumentException("/KafkaTopic/spec/topicName (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/topicName): field is not nullable") }
    @Builder.Method void omitTopicName() { topicNameSlot = null; topicNamePresence = PresenceState.ABSENT }

    /** The number of partitions the topic should have. This cannot be decreased after topic creation. It can be increased after topic creation, but it is important to understand the consequences that has, especially for topics with semantic partitioning. When absent this will default to the broker configuration for `num.partitions`. */
    @TargetField(name="partitions", operation="partitions", presence="partitionsPresence", schemaPath="/KafkaTopic/spec/partitions (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/partitions)", shape=FieldShape.SCALAR, valueType=BigInteger, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    BigInteger partitionsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState partitionsPresence = PresenceState.ABSENT
    BigInteger getPartitions() { partitionsPresence == PresenceState.VALUE ? partitionsSlot : null }
    @Builder.Method void partitions(BigInteger supplied) {
        if (supplied == null) { nullPartitions(); return }
        partitionsSlot = TargetValues.integer(supplied, "/KafkaTopic/spec/partitions (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/partitions)")
        partitionsPresence = PresenceState.VALUE
    }
    @Builder.Method void partitions(Number supplied) { if (supplied == null) { nullPartitions(); return }; partitions(TargetValues.integer(supplied, "/KafkaTopic/spec/partitions (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/partitions)")) }
    @Builder.Method void nullPartitions() { throw new IllegalArgumentException("/KafkaTopic/spec/partitions (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/partitions): field is not nullable") }
    @Builder.Method void omitPartitions() { partitionsSlot = null; partitionsPresence = PresenceState.ABSENT }

    /** The number of replicas the topic should have. When absent this will default to the broker configuration for `default.replication.factor`. */
    @TargetField(name="replicas", operation="replicas", presence="replicasPresence", schemaPath="/KafkaTopic/spec/replicas (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/replicas)", shape=FieldShape.SCALAR, valueType=BigInteger, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    BigInteger replicasSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState replicasPresence = PresenceState.ABSENT
    BigInteger getReplicas() { replicasPresence == PresenceState.VALUE ? replicasSlot : null }
    @Builder.Method void replicas(BigInteger supplied) {
        if (supplied == null) { nullReplicas(); return }
        replicasSlot = TargetValues.integer(supplied, "/KafkaTopic/spec/replicas (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/replicas)")
        replicasPresence = PresenceState.VALUE
    }
    @Builder.Method void replicas(Number supplied) { if (supplied == null) { nullReplicas(); return }; replicas(TargetValues.integer(supplied, "/KafkaTopic/spec/replicas (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/replicas)")) }
    @Builder.Method void nullReplicas() { throw new IllegalArgumentException("/KafkaTopic/spec/replicas (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/replicas): field is not nullable") }
    @Builder.Method void omitReplicas() { replicasSlot = null; replicasPresence = PresenceState.ABSENT }

    /** The topic configuration. */
    @TargetField(name="config", operation="config", presence="configPresence", schemaPath="/KafkaTopic/spec/config (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/config)", shape=FieldShape.MAP, valueType=Object, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, Object> configSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState configPresence = PresenceState.ABSENT
    Map<String, Object> getConfig() { configPresence == PresenceState.VALUE ? TargetValues.copyMap(configSlot) : null }
    @Builder.Method void config(Map<String, Object> supplied) {
        if (supplied == null) { nullConfig(); return }
        configSlot = TargetValues.storeMap(supplied)
        configPresence = PresenceState.VALUE
    }
    @Builder.Method void config(String key, Object supplied) { configSlot = TargetValues.putStored(configPresence == PresenceState.VALUE ? configSlot : [:], key, supplied); configPresence = PresenceState.VALUE }
    @Builder.Method void emptyConfig() { configSlot = [:]; configPresence = PresenceState.VALUE }
    @Builder.Method void nullConfig() { throw new IllegalArgumentException("/KafkaTopic/spec/config (kafkatopic-strimzi-1.3.0.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/config): field is not nullable") }
    @Builder.Method void omitConfig() { configSlot = [:]; configPresence = PresenceState.ABSENT }

}
