// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class LabelSelectorRequirement {
    /** key is the label key that the selector applies to. */
    @TargetField(name="key", operation="key", presence="keyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelectorRequirement/properties/key", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="keyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String keySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState keyPresence = PresenceState.ABSENT
    String getKey() { keyPresence == PresenceState.VALUE ? keySlot : null }
    @Builder.Method void key(String supplied) {
        if (supplied == null) { nullKey(); return }
        keySlot = supplied
        keyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullKey() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelectorRequirement/properties/key: field is not nullable") }
    @Builder.Method void omitKey() { keySlot = null; keyPresence = PresenceState.ABSENT }

    /** operator represents a key's relationship to a set of values. Valid operators are In, NotIn, Exists and DoesNotExist. */
    @TargetField(name="operator", operation="operator", presence="operatorPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelectorRequirement/properties/operator", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="operatorItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String operatorSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState operatorPresence = PresenceState.ABSENT
    String getOperator() { operatorPresence == PresenceState.VALUE ? operatorSlot : null }
    @Builder.Method void operator(String supplied) {
        if (supplied == null) { nullOperator(); return }
        operatorSlot = supplied
        operatorPresence = PresenceState.VALUE
    }
    @Builder.Method void nullOperator() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelectorRequirement/properties/operator: field is not nullable") }
    @Builder.Method void omitOperator() { operatorSlot = null; operatorPresence = PresenceState.ABSENT }

    /** values is an array of string values. If the operator is In or NotIn, the values array must be non-empty. If the operator is Exists or DoesNotExist, the values array must be empty. This array is replaced during a strategic merge patch. */
    @TargetField(name="values", operation="values", presence="valuesPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelectorRequirement/properties/values", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="valuesItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    LabelSelectorRequirementValuesItems valuesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState valuesPresence = PresenceState.ABSENT
    List<String> getValues() { valuesPresence == PresenceState.VALUE ? valuesSlot.elements : null }
    @Builder.Method void values(@DelegatesToBuilder(LabelSelectorRequirementValuesItems) Closure<?> body) {
        if (body == null) { nullValues(); return }
        valuesSlot(body)
        valuesPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyValues() { valuesSlot = null; valuesSlot({}); valuesPresence = PresenceState.VALUE }
    @Builder.Method void nullValues() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelectorRequirement/properties/values: field is not nullable") }
    @Builder.Method void omitValues() { valuesSlot = null; valuesPresence = PresenceState.ABSENT }

}
