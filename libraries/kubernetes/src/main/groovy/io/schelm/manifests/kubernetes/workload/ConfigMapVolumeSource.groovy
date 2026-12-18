// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import io.schelm.manifests.kubernetes.configuration.ConfigMap
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ConfigMapVolumeSource {
    /** Name of the referent. This field is effectively required, but due to backwards compatibility is allowed to be empty. Instances of this type with an empty value here are almost certainly wrong. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/names/#names */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** optional specify whether the ConfigMap or its keys must be defined */
    @TargetField(name="optional", operation="optional", presence="optionalPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/optional", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="optionalItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean optionalSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState optionalPresence = PresenceState.ABSENT
    Boolean getOptional() { optionalPresence == PresenceState.VALUE ? optionalSlot : null }
    @Builder.Method void optional(Boolean supplied) {
        if (supplied == null) { nullOptional(); return }
        optionalSlot = supplied
        optionalPresence = PresenceState.VALUE
    }
    @Builder.Method void nullOptional() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/optional: field is not nullable") }
    @Builder.Method void omitOptional() { optionalSlot = null; optionalPresence = PresenceState.ABSENT }

    /** defaultMode is optional: mode bits used to set permissions on created files by default. Must be an octal value between 0000 and 0777 or a decimal value between 0 and 511. YAML accepts both octal and decimal values, JSON requires decimal values for mode bits. Defaults to 0644. Directories within the path are not affected by this setting. This might be in conflict with other options that affect the file mode, like fsGroup, and the result can be other mode bits set. */
    @TargetField(name="defaultMode", operation="defaultMode", presence="defaultModePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/defaultMode", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="defaultModeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer defaultModeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState defaultModePresence = PresenceState.ABSENT
    Integer getDefaultMode() { defaultModePresence == PresenceState.VALUE ? defaultModeSlot : null }
    @Builder.Method void defaultMode(Integer supplied) {
        if (supplied == null) { nullDefaultMode(); return }
        defaultModeSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/defaultMode")
        defaultModePresence = PresenceState.VALUE
    }
    @Builder.Method void defaultMode(Number supplied) { if (supplied == null) { nullDefaultMode(); return }; defaultMode(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/defaultMode")) }
    @Builder.Method void nullDefaultMode() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/defaultMode: field is not nullable") }
    @Builder.Method void omitDefaultMode() { defaultModeSlot = null; defaultModePresence = PresenceState.ABSENT }

    /** items if unspecified, each key-value pair in the Data field of the referenced ConfigMap will be projected into the volume as a file whose name is the key and content is the value. If specified, the listed keys will be projected into the specified paths, and unlisted keys will not be present. If a key is specified which is not present in the ConfigMap, the volume setup will error unless it is marked optional. Paths must be relative and may not contain the '..' path or start with '..'. */
    @TargetField(name="items", operation="items", presence="itemsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/items", shape=FieldShape.OBJECT_LIST, valueType=KeyToPath, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ConfigMapVolumeSourceItemsItems itemsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState itemsPresence = PresenceState.ABSENT
    List<KeyToPath> getItems() { itemsPresence == PresenceState.VALUE ? itemsSlot.elements : null }
    @Builder.Method void items(@DelegatesToBuilder(ConfigMapVolumeSourceItemsItems) Closure<?> body) {
        if (body == null) { nullItems(); return }
        itemsSlot(body)
        itemsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyItems() { itemsSlot = null; itemsSlot({}); itemsPresence = PresenceState.VALUE }
    @Builder.Method void nullItems() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource/properties/items: field is not nullable") }
    @Builder.Method void omitItems() { itemsSlot = null; itemsPresence = PresenceState.ABSENT }

}
