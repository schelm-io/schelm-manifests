// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ResourceRequirements {
    /** Requests describes the minimum amount of compute resources required. If Requests is omitted for a container, it defaults to Limits if that is explicitly specified, otherwise to an implementation-defined value. Requests cannot exceed Limits. More info: https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/ */
    @TargetField(name="requests", operation="requests", presence="requestsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ResourceRequirements/properties/requests", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="requestsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> requestsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState requestsPresence = PresenceState.ABSENT
    Map<String, String> getRequests() { requestsPresence == PresenceState.VALUE ? TargetValues.copyMap(requestsSlot) : null }
    @Builder.Method void requests(Map<String, String> supplied) {
        if (supplied == null) { nullRequests(); return }
        requestsSlot = TargetValues.storeMap(supplied)
        requestsPresence = PresenceState.VALUE
    }
    @Builder.Method void requestsEntry(String key, String supplied) { requestsSlot = TargetValues.putStored(requestsPresence == PresenceState.VALUE ? requestsSlot : [:], key, supplied); requestsPresence = PresenceState.VALUE }
    @Builder.Method void emptyRequests() { requestsSlot = [:]; requestsPresence = PresenceState.VALUE }
    @Builder.Method void nullRequests() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/resources/requests (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ResourceRequirements/properties/requests): field is not nullable") }
    @Builder.Method void omitRequests() { requestsSlot = [:]; requestsPresence = PresenceState.ABSENT }

    /** Limits describes the maximum amount of compute resources allowed. More info: https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/ */
    @TargetField(name="limits", operation="limits", presence="limitsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ResourceRequirements/properties/limits", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="limitsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> limitsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState limitsPresence = PresenceState.ABSENT
    Map<String, String> getLimits() { limitsPresence == PresenceState.VALUE ? TargetValues.copyMap(limitsSlot) : null }
    @Builder.Method void limits(Map<String, String> supplied) {
        if (supplied == null) { nullLimits(); return }
        limitsSlot = TargetValues.storeMap(supplied)
        limitsPresence = PresenceState.VALUE
    }
    @Builder.Method void limitsEntry(String key, String supplied) { limitsSlot = TargetValues.putStored(limitsPresence == PresenceState.VALUE ? limitsSlot : [:], key, supplied); limitsPresence = PresenceState.VALUE }
    @Builder.Method void emptyLimits() { limitsSlot = [:]; limitsPresence = PresenceState.VALUE }
    @Builder.Method void nullLimits() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/resources/limits (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ResourceRequirements/properties/limits): field is not nullable") }
    @Builder.Method void omitLimits() { limitsSlot = [:]; limitsPresence = PresenceState.ABSENT }

}
