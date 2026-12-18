// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class RollingUpdateDeployment {
    /** The maximum number of pods that can be scheduled above the desired number of pods. Value can be an absolute number (ex: 5) or a percentage of desired pods (ex: 10%). This can not be 0 if MaxUnavailable is 0. Absolute number is calculated from percentage by rounding up. Defaults to 25%. Example: when this is set to 30%, the new ReplicaSet can be scaled up immediately when the rolling update starts, such that the total number of old and new pods do not exceed 130% of desired pods. Once old pods have been killed, new ReplicaSet can be scaled up further, ensuring that total number of pods running at any time during the update is at most 130% of desired pods. */
    @TargetField(name="maxSurge", operation="maxSurge", presence="maxSurgePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString", shape=FieldShape.SCALAR, valueType=IntOrString, nullable=false, required=false, itemOperation="maxSurgeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IntOrString maxSurgeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState maxSurgePresence = PresenceState.ABSENT
    IntOrString getMaxSurge() { maxSurgePresence == PresenceState.VALUE ? maxSurgeSlot : null }
    @Builder.Method @Struct.Ignore void maxSurge(IntOrString supplied) {
        if (supplied == null) { nullMaxSurge(); return }
        maxSurgeSlot = supplied; maxSurgePresence = PresenceState.VALUE
    }
    @Builder.Method @Struct.Ignore void maxSurge(Integer supplied) { if (supplied == null) { nullMaxSurge(); return }; maxSurge(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void maxSurge(Number supplied) { if (supplied == null) { nullMaxSurge(); return }; maxSurge(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void maxSurge(String supplied) { if (supplied == null) { nullMaxSurge(); return }; maxSurge(IntOrString.of(supplied)) }
    @Builder.Method void nullMaxSurge() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString: field is not nullable") }
    @Builder.Method void omitMaxSurge() { maxSurgeSlot = null; maxSurgePresence = PresenceState.ABSENT }

    /** The maximum number of pods that can be unavailable during the update. Value can be an absolute number (ex: 5) or a percentage of desired pods (ex: 10%). Absolute number is calculated from percentage by rounding down. This can not be 0 if MaxSurge is 0. Defaults to 25%. Example: when this is set to 30%, the old ReplicaSet can be scaled down to 70% of desired pods immediately when the rolling update starts. Once new pods are ready, old ReplicaSet can be scaled down further, followed by scaling up the new ReplicaSet, ensuring that the total number of pods available at all times during the update is at least 70% of desired pods. */
    @TargetField(name="maxUnavailable", operation="maxUnavailable", presence="maxUnavailablePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString", shape=FieldShape.SCALAR, valueType=IntOrString, nullable=false, required=false, itemOperation="maxUnavailableItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IntOrString maxUnavailableSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState maxUnavailablePresence = PresenceState.ABSENT
    IntOrString getMaxUnavailable() { maxUnavailablePresence == PresenceState.VALUE ? maxUnavailableSlot : null }
    @Builder.Method @Struct.Ignore void maxUnavailable(IntOrString supplied) {
        if (supplied == null) { nullMaxUnavailable(); return }
        maxUnavailableSlot = supplied; maxUnavailablePresence = PresenceState.VALUE
    }
    @Builder.Method @Struct.Ignore void maxUnavailable(Integer supplied) { if (supplied == null) { nullMaxUnavailable(); return }; maxUnavailable(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void maxUnavailable(Number supplied) { if (supplied == null) { nullMaxUnavailable(); return }; maxUnavailable(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void maxUnavailable(String supplied) { if (supplied == null) { nullMaxUnavailable(); return }; maxUnavailable(IntOrString.of(supplied)) }
    @Builder.Method void nullMaxUnavailable() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString: field is not nullable") }
    @Builder.Method void omitMaxUnavailable() { maxUnavailableSlot = null; maxUnavailablePresence = PresenceState.ABSENT }

}
