// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ServiceAccountMetadata {
    /** Name must be unique within a namespace. Is required when creating resources, although some resources may allow a client to request the generation of an appropriate name automatically. Name is primarily intended for creation idempotence and configuration definition. Cannot be updated. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/names#names */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/ServiceAccount/metadata/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/name)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="nameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState namePresence = PresenceState.ABSENT
    String getName() { namePresence == PresenceState.VALUE ? nameSlot : null }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
        namePresence = PresenceState.VALUE
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/ServiceAccount/metadata/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** Namespace defines the space within which each name must be unique. An empty namespace is equivalent to the "default" namespace, but "default" is the canonical representation. Not all objects are required to be scoped to a namespace - the value of this field for those objects will be empty.  Must be a DNS_LABEL. Cannot be updated. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/namespaces */
    @TargetField(name="namespace", operation="namespace", presence="namespacePresence", schemaPath="/ServiceAccount/metadata/namespace (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/namespace)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="namespaceItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String namespaceSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState namespacePresence = PresenceState.ABSENT
    String getNamespace() { namespacePresence == PresenceState.VALUE ? namespaceSlot : null }
    @Builder.Method void namespace(String supplied) {
        if (supplied == null) { nullNamespace(); return }
        namespaceSlot = supplied
        namespacePresence = PresenceState.VALUE
    }
    @Builder.Method void nullNamespace() { throw new IllegalArgumentException("/ServiceAccount/metadata/namespace (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/namespace): field is not nullable") }
    @Builder.Method void omitNamespace() { namespaceSlot = null; namespacePresence = PresenceState.ABSENT }

    /** Map of string keys and values that can be used to organize and categorize (scope and select) objects. May match selectors of replication controllers and services. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/labels */
    @TargetField(name="labels", operation="labels", presence="labelsPresence", schemaPath="/ServiceAccount/metadata/labels (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/labels)", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="labelsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> labelsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState labelsPresence = PresenceState.ABSENT
    Map<String, String> getLabels() { labelsPresence == PresenceState.VALUE ? TargetValues.copyMap(labelsSlot) : null }
    @Builder.Method void labels(Map<String, String> supplied) {
        if (supplied == null) { nullLabels(); return }
        labelsSlot = TargetValues.storeMap(supplied)
        labelsPresence = PresenceState.VALUE
    }
    @Builder.Method void label(String key, String supplied) { labelsSlot = TargetValues.putStored(labelsPresence == PresenceState.VALUE ? labelsSlot : [:], key, supplied); labelsPresence = PresenceState.VALUE }
    @Builder.Method void emptyLabels() { labelsSlot = [:]; labelsPresence = PresenceState.VALUE }
    @Builder.Method void nullLabels() { throw new IllegalArgumentException("/ServiceAccount/metadata/labels (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/labels): field is not nullable") }
    @Builder.Method void omitLabels() { labelsSlot = [:]; labelsPresence = PresenceState.ABSENT }

    /** Annotations is an unstructured key value map stored with a resource that may be set by external tools to store and retrieve arbitrary metadata. They are not queryable and should be preserved when modifying objects. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/annotations */
    @TargetField(name="annotations", operation="annotations", presence="annotationsPresence", schemaPath="/ServiceAccount/metadata/annotations (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/annotations)", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="annotationsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> annotationsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState annotationsPresence = PresenceState.ABSENT
    Map<String, String> getAnnotations() { annotationsPresence == PresenceState.VALUE ? TargetValues.copyMap(annotationsSlot) : null }
    @Builder.Method void annotations(Map<String, String> supplied) {
        if (supplied == null) { nullAnnotations(); return }
        annotationsSlot = TargetValues.storeMap(supplied)
        annotationsPresence = PresenceState.VALUE
    }
    @Builder.Method void annotation(String key, String supplied) { annotationsSlot = TargetValues.putStored(annotationsPresence == PresenceState.VALUE ? annotationsSlot : [:], key, supplied); annotationsPresence = PresenceState.VALUE }
    @Builder.Method void emptyAnnotations() { annotationsSlot = [:]; annotationsPresence = PresenceState.VALUE }
    @Builder.Method void nullAnnotations() { throw new IllegalArgumentException("/ServiceAccount/metadata/annotations (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/annotations): field is not nullable") }
    @Builder.Method void omitAnnotations() { annotationsSlot = [:]; annotationsPresence = PresenceState.ABSENT }

}
