// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.configuration
import io.schelm.manifests.base.metadata.ObjectMeta
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(scope=TargetResource.Scope.NAMESPACED, apiVersion="v1", kind="ConfigMap", schemaSha256="483500149ee52ce5753d75f5639101d985bb4f5e902cc05b1ba7627465d62446")
class ConfigMap {
    /** APIVersion defines the versioned schema of this representation of an object. Servers should convert recognized schemas to the latest internal value, and may reject unrecognized values. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#resources */
    @TargetField(name="apiVersion", operation="apiVersion", presence="apiVersionPresence", schemaPath="/ConfigMap/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/apiVersion)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="apiVersionItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String apiVersionSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState apiVersionPresence = PresenceState.ABSENT
    String getApiVersion() { apiVersionPresence == PresenceState.VALUE ? apiVersionSlot : null }
    @Builder.Method void apiVersion(String supplied) {
        if (supplied == null) { nullApiVersion(); return }
        apiVersionSlot = supplied
        apiVersionPresence = PresenceState.VALUE
    }
    @Builder.Method void nullApiVersion() { throw new IllegalArgumentException("/ConfigMap/apiVersion (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/apiVersion): field is not nullable") }
    @Builder.Method void omitApiVersion() { apiVersionSlot = null; apiVersionPresence = PresenceState.ABSENT }

    /** Kind is a string value representing the REST resource this object represents. Servers may infer this from the endpoint the client submits requests to. Cannot be updated. In CamelCase. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#types-kinds */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/ConfigMap/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="kindItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String kindSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState kindPresence = PresenceState.ABSENT
    String getKind() { kindPresence == PresenceState.VALUE ? kindSlot : null }
    @Builder.Method void kind(String supplied) {
        if (supplied == null) { nullKind(); return }
        kindSlot = supplied
        kindPresence = PresenceState.VALUE
    }
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/ConfigMap/kind (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    /** Standard object's metadata. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#metadata */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="/ConfigMap/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta)", shape=FieldShape.OBJECT, valueType=ObjectMeta, nullable=false, required=false, itemOperation="metadataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ObjectMeta metadataSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState metadataPresence = PresenceState.ABSENT
    ObjectMeta getMetadata() { metadataPresence == PresenceState.VALUE ? metadataSlot : null }
    @Builder.Method void metadata(@DelegatesToBuilder(ObjectMeta) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
        metadataPresence = PresenceState.VALUE
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("/ConfigMap/metadata (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta): field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null; metadataPresence = PresenceState.ABSENT }

    /** Data contains the configuration data. Each key must consist of alphanumeric characters, '-', '_' or '.'. Values with non-UTF-8 byte sequences must use the BinaryData field. The keys stored in Data must not overlap with the keys in the BinaryData field, this is enforced during validation process. */
    @TargetField(name="data", operation="data", presence="dataPresence", schemaPath="/ConfigMap/data (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/data)", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="dataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> dataSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState dataPresence = PresenceState.ABSENT
    Map<String, String> getData() { dataPresence == PresenceState.VALUE ? TargetValues.copyMap(dataSlot) : null }
    @Builder.Method void data(Map<String, String> supplied) {
        if (supplied == null) { nullData(); return }
        dataSlot = TargetValues.storeMap(supplied)
        dataPresence = PresenceState.VALUE
    }
    @Builder.Method void dataEntry(String key, String supplied) { dataSlot = TargetValues.putStored(dataPresence == PresenceState.VALUE ? dataSlot : [:], key, supplied); dataPresence = PresenceState.VALUE }
    @Builder.Method void emptyData() { dataSlot = [:]; dataPresence = PresenceState.VALUE }
    @Builder.Method void nullData() { throw new IllegalArgumentException("/ConfigMap/data (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/data): field is not nullable") }
    @Builder.Method void omitData() { dataSlot = [:]; dataPresence = PresenceState.ABSENT }

    /** Immutable, if set to true, ensures that data stored in the ConfigMap cannot be updated (only object metadata can be modified). If not set to true, the field can be modified at any time. Defaulted to nil. */
    @TargetField(name="immutable", operation="immutable", presence="immutablePresence", schemaPath="/ConfigMap/immutable (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/immutable)", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="immutableItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean immutableSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState immutablePresence = PresenceState.ABSENT
    Boolean getImmutable() { immutablePresence == PresenceState.VALUE ? immutableSlot : null }
    @Builder.Method void immutable(Boolean supplied) {
        if (supplied == null) { nullImmutable(); return }
        immutableSlot = supplied
        immutablePresence = PresenceState.VALUE
    }
    @Builder.Method void nullImmutable() { throw new IllegalArgumentException("/ConfigMap/immutable (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/immutable): field is not nullable") }
    @Builder.Method void omitImmutable() { immutableSlot = null; immutablePresence = PresenceState.ABSENT }

    /** BinaryData contains the binary data. Each key must consist of alphanumeric characters, '-', '_' or '.'. BinaryData can contain byte sequences that are not in the UTF-8 range. The keys stored in BinaryData must not overlap with the ones in the Data field, this is enforced during validation process. Using this field will require 1.10+ apiserver and kubelet. */
    @TargetField(name="binaryData", operation="binaryData", presence="binaryDataPresence", schemaPath="/ConfigMap/binaryData (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/binaryData)", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="binaryDataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> binaryDataSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState binaryDataPresence = PresenceState.ABSENT
    Map<String, String> getBinaryData() { binaryDataPresence == PresenceState.VALUE ? TargetValues.copyMap(binaryDataSlot) : null }
    @Builder.Method void binaryData(Map<String, String> supplied) {
        if (supplied == null) { nullBinaryData(); return }
        binaryDataSlot = TargetValues.storeMap(supplied)
        binaryDataPresence = PresenceState.VALUE
    }
    @Builder.Method void binaryDataEntry(String key, String supplied) { binaryDataSlot = TargetValues.putStored(binaryDataPresence == PresenceState.VALUE ? binaryDataSlot : [:], key, supplied); binaryDataPresence = PresenceState.VALUE }
    @Builder.Method void emptyBinaryData() { binaryDataSlot = [:]; binaryDataPresence = PresenceState.VALUE }
    @Builder.Method void nullBinaryData() { throw new IllegalArgumentException("/ConfigMap/binaryData (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMap/properties/binaryData): field is not nullable") }
    @Builder.Method void omitBinaryData() { binaryDataSlot = [:]; binaryDataPresence = PresenceState.ABSENT }

}
