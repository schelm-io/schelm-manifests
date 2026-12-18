// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class DeploymentSpecTemplateMetadata {
    /** Map of string keys and values that can be used to organize and categorize (scope and select) objects. May match selectors of replication controllers and services. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/labels */
    @TargetField(name="labels", operation="labels", presence="labelsPresence", schemaPath="/Deployment/spec/template/metadata/labels (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/labels)", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="labelsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> labelsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState labelsPresence = PresenceState.ABSENT
    /** Returns a read-only copy of the labels, or null when absent. */
    @Builder.Query
    Map<String, String> getLabels() { labelsPresence == PresenceState.VALUE ? TargetValues.copyMap(labelsSlot) : null }
    @Builder.Method void labels(Map<String, String> supplied) {
        if (supplied == null) { nullLabels(); return }
        labelsSlot = TargetValues.storeMap(supplied)
        labelsPresence = PresenceState.VALUE
    }
    @Builder.Method void label(String key, String supplied) { labelsSlot = TargetValues.putStored(labelsPresence == PresenceState.VALUE ? labelsSlot : [:], key, supplied); labelsPresence = PresenceState.VALUE }
    @Builder.Method void emptyLabels() { labelsSlot = [:]; labelsPresence = PresenceState.VALUE }
    @Builder.Method void nullLabels() { throw new IllegalArgumentException("/Deployment/spec/template/metadata/labels (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta/properties/labels): field is not nullable") }
    @Builder.Method void omitLabels() { labelsSlot = [:]; labelsPresence = PresenceState.ABSENT }

}
