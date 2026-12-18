// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserMetadata {
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/KafkaUser/metadata/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/name)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String nameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState namePresence = PresenceState.ABSENT
    String getName() { namePresence == PresenceState.VALUE ? nameSlot : null }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
        namePresence = PresenceState.VALUE
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/KafkaUser/metadata/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    @TargetField(name="namespace", operation="namespace", presence="namespacePresence", schemaPath="/KafkaUser/metadata/namespace (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/namespace)", shape=FieldShape.SCALAR, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore String namespaceSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState namespacePresence = PresenceState.ABSENT
    String getNamespace() { namespacePresence == PresenceState.VALUE ? namespaceSlot : null }
    @Builder.Method void namespace(String supplied) {
        if (supplied == null) { nullNamespace(); return }
        namespaceSlot = supplied
        namespacePresence = PresenceState.VALUE
    }
    @Builder.Method void nullNamespace() { throw new IllegalArgumentException("/KafkaUser/metadata/namespace (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/namespace): field is not nullable") }
    @Builder.Method void omitNamespace() { namespaceSlot = null; namespacePresence = PresenceState.ABSENT }

    @TargetField(name="labels", operation="labels", presence="labelsPresence", schemaPath="/KafkaUser/metadata/labels (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/labels)", shape=FieldShape.MAP, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore Map<String, String> labelsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState labelsPresence = PresenceState.ABSENT
    Map<String, String> getLabels() { labelsPresence == PresenceState.VALUE ? TargetValues.copyMap(labelsSlot) : null }
    @Builder.Method void labels(Map<String, String> supplied) {
        if (supplied == null) { nullLabels(); return }
        labelsSlot = TargetValues.storeMap(supplied)
        labelsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyLabels() { labelsSlot = [:]; labelsPresence = PresenceState.VALUE }
    @Builder.Method void nullLabels() { throw new IllegalArgumentException("/KafkaUser/metadata/labels (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/labels): field is not nullable") }
    @Builder.Method void omitLabels() { labelsSlot = null; labelsPresence = PresenceState.ABSENT }

    @TargetField(name="annotations", operation="annotations", presence="annotationsPresence", schemaPath="/KafkaUser/metadata/annotations (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/annotations)", shape=FieldShape.MAP, valueType=String, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore Map<String, String> annotationsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore PresenceState annotationsPresence = PresenceState.ABSENT
    Map<String, String> getAnnotations() { annotationsPresence == PresenceState.VALUE ? TargetValues.copyMap(annotationsSlot) : null }
    @Builder.Method void annotations(Map<String, String> supplied) {
        if (supplied == null) { nullAnnotations(); return }
        annotationsSlot = TargetValues.storeMap(supplied)
        annotationsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyAnnotations() { annotationsSlot = [:]; annotationsPresence = PresenceState.VALUE }
    @Builder.Method void nullAnnotations() { throw new IllegalArgumentException("/KafkaUser/metadata/annotations (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/annotations): field is not nullable") }
    @Builder.Method void omitAnnotations() { annotationsSlot = null; annotationsPresence = PresenceState.ABSENT }

    @Builder.Method void label(String key, String supplied) { labelsSlot = TargetValues.putStored(labelsPresence == PresenceState.VALUE ? labelsSlot : [:], key, supplied); labelsPresence = PresenceState.VALUE }
    @Builder.Method void annotation(String key, String supplied) { annotationsSlot = TargetValues.putStored(annotationsPresence == PresenceState.VALUE ? annotationsSlot : [:], key, supplied); annotationsPresence = PresenceState.VALUE }
}
