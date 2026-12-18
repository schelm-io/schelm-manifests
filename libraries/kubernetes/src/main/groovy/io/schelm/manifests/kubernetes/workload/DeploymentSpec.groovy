// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

/**
 * Defines a Deployment's Pod selection and template. Use
 * {@code matchPodLabels(identity)} to author an equality selector and its
 * matching Pod identity together. The original authority and supported fields
 * are recorded in {@code contract.json}.
 */
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class DeploymentSpec {
    /** Number of desired pods. This is a pointer to distinguish between explicit zero and not specified. Defaults to 1. */
    @TargetField(name="replicas", operation="replicas", presence="replicasPresence", schemaPath="/Deployment/spec/replicas (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/replicas)", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="replicasItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer replicasSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState replicasPresence = PresenceState.ABSENT
    Integer getReplicas() { replicasPresence == PresenceState.VALUE ? replicasSlot : null }
    @Builder.Method void replicas(Integer supplied) {
        if (supplied == null) { nullReplicas(); return }
        replicasSlot = TargetValues.int32(supplied, "/Deployment/spec/replicas (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/replicas)")
        replicasPresence = PresenceState.VALUE
    }
    @Builder.Method void replicas(Number supplied) { if (supplied == null) { nullReplicas(); return }; replicas(TargetValues.int32(supplied, "/Deployment/spec/replicas (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/replicas)")) }
    @Builder.Method void nullReplicas() { throw new IllegalArgumentException("/Deployment/spec/replicas (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/replicas): field is not nullable") }
    @Builder.Method void omitReplicas() { replicasSlot = null; replicasPresence = PresenceState.ABSENT }

    /** The number of old ReplicaSets to retain to allow rollback. This is a pointer to distinguish between explicit zero and not specified. Defaults to 10. */
    @TargetField(name="revisionHistoryLimit", operation="revisionHistoryLimit", presence="revisionHistoryLimitPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/revisionHistoryLimit", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="revisionHistoryLimitItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer revisionHistoryLimitSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState revisionHistoryLimitPresence = PresenceState.ABSENT
    Integer getRevisionHistoryLimit() { revisionHistoryLimitPresence == PresenceState.VALUE ? revisionHistoryLimitSlot : null }
    @Builder.Method void revisionHistoryLimit(Integer supplied) {
        if (supplied == null) { nullRevisionHistoryLimit(); return }
        revisionHistoryLimitSlot = TargetValues.int32(supplied, "/Deployment/spec/revisionHistoryLimit (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/revisionHistoryLimit)")
        revisionHistoryLimitPresence = PresenceState.VALUE
    }
    @Builder.Method void revisionHistoryLimit(Number supplied) { if (supplied == null) { nullRevisionHistoryLimit(); return }; revisionHistoryLimit(TargetValues.int32(supplied, "/Deployment/spec/revisionHistoryLimit (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/revisionHistoryLimit)")) }
    @Builder.Method void nullRevisionHistoryLimit() { throw new IllegalArgumentException("/Deployment/spec/revisionHistoryLimit (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/revisionHistoryLimit): field is not nullable") }
    @Builder.Method void omitRevisionHistoryLimit() { revisionHistoryLimitSlot = null; revisionHistoryLimitPresence = PresenceState.ABSENT }

    /** Indicates that the deployment is paused. */
    @TargetField(name="paused", operation="paused", presence="pausedPresence", schemaPath="/Deployment/spec/paused (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/paused)", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="pausedItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean pausedSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState pausedPresence = PresenceState.ABSENT
    Boolean getPaused() { pausedPresence == PresenceState.VALUE ? pausedSlot : null }
    @Builder.Method void paused(Boolean supplied) {
        if (supplied == null) { nullPaused(); return }
        pausedSlot = supplied
        pausedPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPaused() { throw new IllegalArgumentException("/Deployment/spec/paused (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentSpec/properties/paused): field is not nullable") }
    @Builder.Method void omitPaused() { pausedSlot = null; pausedPresence = PresenceState.ABSENT }

    /** The deployment strategy to use to replace existing pods with new ones. */
    @TargetField(name="strategy", operation="strategy", presence="strategyPresence", schemaPath="/Deployment/spec/strategy (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentStrategy)", shape=FieldShape.OBJECT, valueType=DeploymentStrategy, nullable=false, required=false, itemOperation="strategyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    DeploymentStrategy strategySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState strategyPresence = PresenceState.ABSENT
    DeploymentStrategy getStrategy() { strategyPresence == PresenceState.VALUE ? strategySlot : null }
    @Builder.Method void strategy(@DelegatesToBuilder(DeploymentStrategy) Closure<?> body) {
        if (body == null) { nullStrategy(); return }
        strategySlot(body)
        strategyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullStrategy() { throw new IllegalArgumentException("/Deployment/spec/strategy (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentStrategy): field is not nullable") }
    @Builder.Method void omitStrategy() { strategySlot = null; strategyPresence = PresenceState.ABSENT }

    /** Label selector for pods. Existing ReplicaSets whose pods are selected by this will be the ones affected by this deployment. It must match the pod template's labels. */
    @TargetField(name="selector", operation="selector", presence="selectorPresence", schemaPath="/Deployment/spec/selector (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector)", shape=FieldShape.OBJECT, valueType=LabelSelector, nullable=false, required=true, itemOperation="selectorItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    LabelSelector selectorSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState selectorPresence = PresenceState.ABSENT
    LabelSelector getSelector() { selectorPresence == PresenceState.VALUE ? selectorSlot : null }
    @Builder.Method void selector(@DelegatesToBuilder(LabelSelector) Closure<?> body) {
        if (body == null) { nullSelector(); return }
        selectorSlot(body)
        selectorPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSelector() { throw new IllegalArgumentException("/Deployment/spec/selector (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.LabelSelector): field is not nullable") }
    @Builder.Method void omitSelector() { selectorSlot = null; selectorPresence = PresenceState.ABSENT }

    /** Template describes the pods that will be created. The only allowed template.spec.restartPolicy value is "Always". */
    @TargetField(name="template", operation="template", presence="templatePresence", schemaPath="/Deployment/spec/template (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodTemplateSpec)", shape=FieldShape.OBJECT, valueType=PodTemplateSpec, nullable=false, required=true, itemOperation="templateItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodTemplateSpec templateSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState templatePresence = PresenceState.ABSENT
    PodTemplateSpec getTemplate() { templatePresence == PresenceState.VALUE ? templateSlot : null }
    @Builder.Method void template(@DelegatesToBuilder(PodTemplateSpec) Closure<?> body) {
        if (body == null) { nullTemplate(); return }
        templateSlot(body)
        templatePresence = PresenceState.VALUE
    }
    @Builder.Method void nullTemplate() { throw new IllegalArgumentException("/Deployment/spec/template (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodTemplateSpec): field is not nullable") }
    @Builder.Method void omitTemplate() { templateSlot = null; templatePresence = PresenceState.ABSENT }

    /**
     * Returns a read-only copy of the equality selector labels, or null when
     * the selector or its equality labels are absent.
     */
    @Builder.Query
    Map<String, String> podSelectorLabels() {
        selectorPresence == PresenceState.VALUE ? selectorSlot.getMatchLabels() : null
    }

    /** Returns whether the current Pod selector contains any expressions. */
    @Builder.Query
    boolean hasPodSelectorExpressions() {
        selectorPresence == PresenceState.VALUE && selectorSlot.hasMatchExpressions()
    }

    /**
     * Returns a read-only copy of the Pod template labels, or null when the
     * template, its metadata or its labels are absent.
     */
    @Builder.Query
    Map<String, String> podTemplateLabels() {
        templatePresence == PresenceState.VALUE ? templateSlot.podLabels() : null
    }

    /**
     * Sets the Pod equality selector and adds matching Pod template labels.
     * An absent or empty {@code matchLabels} map can be set. A nonempty map
     * must equal the supplied identity exactly. Empty {@code matchExpressions}
     * remain empty and nonempty expressions are rejected. Pod identity labels
     * may already have the same values. Unrelated Pod labels are retained.
     * Repeating the same identity is idempotent. Later Builder operations
     * retain their usual behavior, including replacement by {@code labels(Map)}.
     *
     * @param identity nonempty map of String label names to non-null String
     *                 values used in both the selector and the Pod template
     * @throws IllegalArgumentException before either write for invalid input,
     *         a different existing equality selector, nonempty expressions,
     *         or a conflicting Pod identity label
     */
    @Builder.Method @Struct.Ignore
    void matchPodLabels(Map<String, String> identity) {
        if (identity == null) {
            throw new IllegalArgumentException('matchPodLabels requires a nonempty identity map')
        }
        Map<String, String> labels = new LinkedHashMap<>(identity)
        if (labels.isEmpty()) {
            throw new IllegalArgumentException('matchPodLabels requires a nonempty identity map')
        }
        for (Map.Entry<?, ?> entry : labels.entrySet()) {
            if (!(entry.key instanceof String) || !(entry.value instanceof String)) {
                throw new IllegalArgumentException('matchPodLabels requires String keys and non-null String values')
            }
        }

        Map<String, String> currentMatchLabels = podSelectorLabels()
        if (currentMatchLabels && !currentMatchLabels.equals(labels)) {
            throw new IllegalArgumentException('matchPodLabels conflicts with existing selector.matchLabels')
        }
        if (hasPodSelectorExpressions()) {
            throw new IllegalArgumentException('matchPodLabels requires selector.matchExpressions to be empty or absent')
        }
        Map<String, String> podLabels = podTemplateLabels()
        for (Map.Entry<String, String> entry : labels.entrySet()) {
            if (podLabels?.containsKey(entry.key) && !entry.value.equals(podLabels.get(entry.key))) {
                throw new IllegalArgumentException("matchPodLabels conflicts with existing Pod label '${entry.key}'")
            }
        }

        selector { matchLabels labels }
        template {
            metadata {
                for (Map.Entry<String, String> entry : labels.entrySet()) {
                    label(entry.key, entry.value)
                }
            }
        }
    }

}
