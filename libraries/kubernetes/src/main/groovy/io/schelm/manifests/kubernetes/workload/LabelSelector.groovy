// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class LabelSelector {
    /** matchLabels is a map of {key,value} pairs. A single {key,value} in the matchLabels map is equivalent to an element of matchExpressions, whose key field is "key", the operator is "In", and the values array contains only "value". The requirements are ANDed. */
    @TargetField(name="matchLabels", operation="matchLabels", presence="matchLabelsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector/properties/matchLabels", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="matchLabelsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> matchLabelsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState matchLabelsPresence = PresenceState.ABSENT
    /** Returns a read-only copy of the equality labels, or null when absent. */
    @Builder.Query
    Map<String, String> getMatchLabels() { matchLabelsPresence == PresenceState.VALUE ? TargetValues.copyMap(matchLabelsSlot) : null }
    @Builder.Method void matchLabels(Map<String, String> supplied) {
        if (supplied == null) { nullMatchLabels(); return }
        matchLabelsSlot = TargetValues.storeMap(supplied)
        matchLabelsPresence = PresenceState.VALUE
    }
    @Builder.Method void matchLabel(String key, String supplied) { matchLabelsSlot = TargetValues.putStored(matchLabelsPresence == PresenceState.VALUE ? matchLabelsSlot : [:], key, supplied); matchLabelsPresence = PresenceState.VALUE }
    @Builder.Method void emptyMatchLabels() { matchLabelsSlot = [:]; matchLabelsPresence = PresenceState.VALUE }
    @Builder.Method void nullMatchLabels() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector/properties/matchLabels: field is not nullable") }
    @Builder.Method void omitMatchLabels() { matchLabelsSlot = [:]; matchLabelsPresence = PresenceState.ABSENT }

    /** matchExpressions is a list of label selector requirements. The requirements are ANDed. */
    @TargetField(name="matchExpressions", operation="matchExpressions", presence="matchExpressionsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector/properties/matchExpressions", shape=FieldShape.OBJECT_LIST, valueType=LabelSelectorRequirement, nullable=false, required=false, itemOperation="matchExpressionsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    LabelMatchExpressions matchExpressionsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState matchExpressionsPresence = PresenceState.ABSENT
    /** Returns whether the expression list contains any requirements. */
    @Builder.Query
    boolean hasMatchExpressions() {
        matchExpressionsPresence == PresenceState.VALUE && (matchExpressionsSlot.getElements() as boolean)
    }

    List<LabelSelectorRequirement> getMatchExpressions() { matchExpressionsPresence == PresenceState.VALUE ? matchExpressionsSlot.elements : null }
    @Builder.Method void matchExpressions(@DelegatesToBuilder(LabelMatchExpressions) Closure<?> body) {
        if (body == null) { nullMatchExpressions(); return }
        matchExpressionsSlot(body)
        matchExpressionsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyMatchExpressions() { matchExpressionsSlot = null; matchExpressionsSlot({}); matchExpressionsPresence = PresenceState.VALUE }
    @Builder.Method void nullMatchExpressions() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector/properties/matchExpressions: field is not nullable") }
    @Builder.Method void omitMatchExpressions() { matchExpressionsSlot = null; matchExpressionsPresence = PresenceState.ABSENT }

}
