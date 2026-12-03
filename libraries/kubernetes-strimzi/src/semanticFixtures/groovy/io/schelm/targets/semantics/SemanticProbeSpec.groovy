// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.semantics
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained semantic test fixture; its schema is in libraries/kubernetes-strimzi/src/testDefinitions/.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class SemanticProbeSpec {
    /** External spelling differs from JVM identifier. */
    @TargetField(name="external-name", operation="externalName", presence="externalNamePresence", schemaPath="/SemanticProbe/spec/external-name (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/external-name)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String externalNameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState externalNamePresence = PresenceState.ABSENT
    String getExternalName() { externalNamePresence == PresenceState.VALUE ? externalNameSlot : null }
    @Builder.Method void externalName(String supplied) {
        if (supplied == null) { nullExternalName(); return }
        externalNameSlot = supplied
        externalNamePresence = PresenceState.VALUE
    }
    @Builder.Method void nullExternalName() { throw new IllegalArgumentException("/SemanticProbe/spec/external-name (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/external-name): field is not nullable") }
    @Builder.Method void omitExternalName() { externalNameSlot = null; externalNamePresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="enabled", operation="enabled", presence="enabledPresence", schemaPath="/SemanticProbe/spec/enabled (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/enabled)", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean enabledSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState enabledPresence = PresenceState.ABSENT
    Boolean getEnabled() { enabledPresence == PresenceState.VALUE ? enabledSlot : null }
    @Builder.Method void enabled(Boolean supplied) {
        if (supplied == null) { nullEnabled(); return }
        enabledSlot = supplied
        enabledPresence = PresenceState.VALUE
    }
    @Builder.Method void nullEnabled() { throw new IllegalArgumentException("/SemanticProbe/spec/enabled (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/enabled): field is not nullable") }
    @Builder.Method void omitEnabled() { enabledSlot = null; enabledPresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="count", operation="count", presence="countPresence", schemaPath="/SemanticProbe/spec/count (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/count)", shape=FieldShape.SCALAR, valueType=BigInteger, nullable=false, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    BigInteger countSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState countPresence = PresenceState.ABSENT
    BigInteger getCount() { countPresence == PresenceState.VALUE ? countSlot : null }
    @Builder.Method void count(BigInteger supplied) {
        if (supplied == null) { nullCount(); return }
        countSlot = TargetValues.integer(supplied, "/SemanticProbe/spec/count (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/count)")
        countPresence = PresenceState.VALUE
    }
    @Builder.Method void count(Number supplied) { if (supplied == null) { nullCount(); return }; count(TargetValues.integer(supplied, "/SemanticProbe/spec/count (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/count)")) }
    @Builder.Method void nullCount() { throw new IllegalArgumentException("/SemanticProbe/spec/count (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/count): field is not nullable") }
    @Builder.Method void omitCount() { countSlot = null; countPresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="mode", operation="mode", presence="modePresence", schemaPath="/SemanticProbe/spec/mode (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/mode)", shape=FieldShape.SCALAR, valueType=SemanticProbeSpecMode, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    SemanticProbeSpecMode modeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState modePresence = PresenceState.ABSENT
    SemanticProbeSpecMode getMode() { modePresence == PresenceState.VALUE ? modeSlot : null }
    @Builder.Method void mode(SemanticProbeSpecMode supplied) {
        if (supplied == null) { nullMode(); return }
        modeSlot = supplied
        modePresence = PresenceState.VALUE
    }
    @Builder.Method void nullMode() { throw new IllegalArgumentException("/SemanticProbe/spec/mode (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/mode): field is not nullable") }
    @Builder.Method void omitMode() { modeSlot = null; modePresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="nullable", operation="nullable", presence="nullablePresence", schemaPath="/SemanticProbe/spec/nullable (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/nullable)", shape=FieldShape.SCALAR, valueType=String, nullable=true, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nullableSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState nullablePresence = PresenceState.ABSENT
    String getNullable() { nullablePresence == PresenceState.VALUE ? nullableSlot : null }
    @Builder.Method void nullable(String supplied) {
        if (supplied == null) { nullNullable(); return }
        nullableSlot = supplied
        nullablePresence = PresenceState.VALUE
    }
    @Builder.Method void nullNullable() { nullableSlot = null; nullablePresence = PresenceState.NULL }
    @Builder.Method void omitNullable() { nullableSlot = null; nullablePresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="labels", operation="labels", presence="labelsPresence", schemaPath="/SemanticProbe/spec/labels (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/labels)", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="item")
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
    @Builder.Method void nullLabels() { throw new IllegalArgumentException("/SemanticProbe/spec/labels (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/labels): field is not nullable") }
    @Builder.Method void omitLabels() { labelsSlot = [:]; labelsPresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="items", operation="items", presence="itemsPresence", schemaPath="/SemanticProbe/spec/items (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/items)", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    SemanticProbeSpecItemsItems itemsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState itemsPresence = PresenceState.ABSENT
    List<String> getItems() { itemsPresence == PresenceState.VALUE ? itemsSlot.elements : null }
    @Builder.Method void items(@DelegatesToBuilder(SemanticProbeSpecItemsItems) Closure<?> body) {
        if (body == null) { nullItems(); return }
        itemsSlot(body)
        itemsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyItems() { itemsSlot = null; itemsSlot({}); itemsPresence = PresenceState.VALUE }
    @Builder.Method void nullItems() { throw new IllegalArgumentException("/SemanticProbe/spec/items (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/items): field is not nullable") }
    @Builder.Method void omitItems() { itemsSlot = null; itemsPresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="opaque", operation="opaque", presence="opaquePresence", schemaPath="/SemanticProbe/spec/opaque (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/opaque)", shape=FieldShape.MAP, valueType=Object, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, Object> opaqueSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState opaquePresence = PresenceState.ABSENT
    Map<String, Object> getOpaque() { opaquePresence == PresenceState.VALUE ? TargetValues.copyMap(opaqueSlot) : null }
    @Builder.Method void opaque(Map<String, Object> supplied) {
        if (supplied == null) { nullOpaque(); return }
        opaqueSlot = TargetValues.storeMap(supplied)
        opaquePresence = PresenceState.VALUE
    }
    @Builder.Method void opaque(String key, Object supplied) { opaqueSlot = TargetValues.putStored(opaquePresence == PresenceState.VALUE ? opaqueSlot : [:], key, supplied); opaquePresence = PresenceState.VALUE }
    @Builder.Method void emptyOpaque() { opaqueSlot = [:]; opaquePresence = PresenceState.VALUE }
    @Builder.Method void nullOpaque() { throw new IllegalArgumentException("/SemanticProbe/spec/opaque (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/opaque): field is not nullable") }
    @Builder.Method void omitOpaque() { opaqueSlot = [:]; opaquePresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="emptyCount", operation="emptyCount", presence="emptyCountPresence", schemaPath="/SemanticProbe/spec/emptyCount (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/emptyCount)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String emptyCountSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState emptyCountPresence = PresenceState.ABSENT
    String getEmptyCount() { emptyCountPresence == PresenceState.VALUE ? emptyCountSlot : null }
    @Builder.Method void emptyCount(String supplied) {
        if (supplied == null) { nullEmptyCount(); return }
        emptyCountSlot = supplied
        emptyCountPresence = PresenceState.VALUE
    }
    @Builder.Method void nullEmptyCount() { throw new IllegalArgumentException("/SemanticProbe/spec/emptyCount (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec/properties/emptyCount): field is not nullable") }
    @Builder.Method void omitEmptyCount() { emptyCountSlot = null; emptyCountPresence = PresenceState.ABSENT }

}
