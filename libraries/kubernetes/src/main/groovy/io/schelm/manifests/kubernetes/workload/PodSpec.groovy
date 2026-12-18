// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import io.schelm.manifests.kubernetes.rbac.ServiceAccount
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class PodSpec {
    /** Restart policy for all containers within the pod. One of Always, OnFailure, Never. In some contexts, only a subset of those values may be permitted. Default to Always. More info: https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle/#restart-policy */
    @TargetField(name="restartPolicy", operation="restartPolicy", presence="restartPolicyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/restartPolicy", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="restartPolicyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String restartPolicySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState restartPolicyPresence = PresenceState.ABSENT
    String getRestartPolicy() { restartPolicyPresence == PresenceState.VALUE ? restartPolicySlot : null }
    @Builder.Method void restartPolicy(String supplied) {
        if (supplied == null) { nullRestartPolicy(); return }
        restartPolicySlot = supplied
        restartPolicyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullRestartPolicy() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/restartPolicy: field is not nullable") }
    @Builder.Method void omitRestartPolicy() { restartPolicySlot = null; restartPolicyPresence = PresenceState.ABSENT }

    /** ServiceAccountName is the name of the ServiceAccount to use to run this pod. More info: https://kubernetes.io/docs/tasks/configure-pod-container/configure-service-account/ */
    @TargetField(name="serviceAccountName", operation="serviceAccountName", presence="serviceAccountNamePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/serviceAccountName", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="serviceAccountNameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String serviceAccountNameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState serviceAccountNamePresence = PresenceState.ABSENT
    String getServiceAccountName() { serviceAccountNamePresence == PresenceState.VALUE ? serviceAccountNameSlot : null }
    @Builder.Method void serviceAccountName(String supplied) {
        if (supplied == null) { nullServiceAccountName(); return }
        serviceAccountNameSlot = supplied
        serviceAccountNamePresence = PresenceState.VALUE
    }
    @Builder.Method void nullServiceAccountName() { throw new IllegalArgumentException("/Deployment/spec/template/spec/serviceAccountName (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/serviceAccountName): field is not nullable") }
    @Builder.Method void omitServiceAccountName() { serviceAccountNameSlot = null; serviceAccountNamePresence = PresenceState.ABSENT }

    /** List of containers belonging to the pod. Containers cannot currently be added or removed. There must be at least one container in a Pod. Cannot be updated. */
    @TargetField(name="containers", operation="containers", presence="containersPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/containers", shape=FieldShape.OBJECT_LIST, valueType=Container, nullable=false, required=true, itemOperation="container")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Containers containersSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState containersPresence = PresenceState.ABSENT
    List<Container> getContainers() { containersPresence == PresenceState.VALUE ? containersSlot.elements : null }
    @Builder.Method void containers(@DelegatesToBuilder(Containers) Closure<?> body) {
        if (body == null) { nullContainers(); return }
        containersSlot(body)
        containersPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyContainers() { containersSlot = null; containersSlot({}); containersPresence = PresenceState.VALUE }
    @Builder.Method void nullContainers() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/containers: field is not nullable") }
    @Builder.Method void omitContainers() { containersSlot = null; containersPresence = PresenceState.ABSENT }

    /** List of initialization containers belonging to the pod. Init containers are executed in order prior to containers being started. If any init container fails, the pod is considered to have failed and is handled according to its restartPolicy. The name for an init container or normal container must be unique among all containers. Init containers may not have Lifecycle actions, Readiness probes, Liveness probes, or Startup probes. The resourceRequirements of an init container are taken into account during scheduling by finding the highest request/limit for each resource type, and then using the max of that value or the sum of the normal containers. Limits are applied to init containers in a similar fashion. Init containers cannot currently be added or removed. Cannot be updated. More info: https://kubernetes.io/docs/concepts/workloads/pods/init-containers/ */
    @TargetField(name="initContainers", operation="initContainers", presence="initContainersPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/initContainers", shape=FieldShape.OBJECT_LIST, valueType=Container, nullable=false, required=false, itemOperation="initContainer")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    InitContainers initContainersSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState initContainersPresence = PresenceState.ABSENT
    List<Container> getInitContainers() { initContainersPresence == PresenceState.VALUE ? initContainersSlot.elements : null }
    @Builder.Method void initContainers(@DelegatesToBuilder(InitContainers) Closure<?> body) {
        if (body == null) { nullInitContainers(); return }
        initContainersSlot(body)
        initContainersPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyInitContainers() { initContainersSlot = null; initContainersSlot({}); initContainersPresence = PresenceState.VALUE }
    @Builder.Method void nullInitContainers() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/initContainers: field is not nullable") }
    @Builder.Method void omitInitContainers() { initContainersSlot = null; initContainersPresence = PresenceState.ABSENT }

    /** List of volumes that can be mounted by containers belonging to the pod. More info: https://kubernetes.io/docs/concepts/storage/volumes */
    @TargetField(name="volumes", operation="volumes", presence="volumesPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/volumes", shape=FieldShape.OBJECT_LIST, valueType=Volume, nullable=false, required=false, itemOperation="volume")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodSpecVolumesItems volumesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState volumesPresence = PresenceState.ABSENT
    List<Volume> getVolumes() { volumesPresence == PresenceState.VALUE ? volumesSlot.elements : null }
    @Builder.Method void volumes(@DelegatesToBuilder(PodSpecVolumesItems) Closure<?> body) {
        if (body == null) { nullVolumes(); return }
        volumesSlot(body)
        volumesPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyVolumes() { volumesSlot = null; volumesSlot({}); volumesPresence = PresenceState.VALUE }
    @Builder.Method void nullVolumes() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec/properties/volumes: field is not nullable") }
    @Builder.Method void omitVolumes() { volumesSlot = null; volumesPresence = PresenceState.ABSENT }

    /** SecurityContext holds pod-level security attributes and common container settings. Optional: Defaults to empty.  See type description for default values of each field. */
    @TargetField(name="securityContext", operation="securityContext", presence="securityContextPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext", shape=FieldShape.OBJECT, valueType=PodSecurityContext, nullable=false, required=false, itemOperation="securityContextItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodSecurityContext securityContextSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState securityContextPresence = PresenceState.ABSENT
    PodSecurityContext getSecurityContext() { securityContextPresence == PresenceState.VALUE ? securityContextSlot : null }
    @Builder.Method void securityContext(@DelegatesToBuilder(PodSecurityContext) Closure<?> body) {
        if (body == null) { nullSecurityContext(); return }
        securityContextSlot(body)
        securityContextPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSecurityContext() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext: field is not nullable") }
    @Builder.Method void omitSecurityContext() { securityContextSlot = null; securityContextPresence = PresenceState.ABSENT }

    /** If specified, the pod's scheduling constraints */
    @TargetField(name="affinity", operation="affinity", presence="affinityPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Affinity", shape=FieldShape.OBJECT, valueType=Affinity, nullable=false, required=false, itemOperation="affinityItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Affinity affinitySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState affinityPresence = PresenceState.ABSENT
    Affinity getAffinity() { affinityPresence == PresenceState.VALUE ? affinitySlot : null }
    @Builder.Method void affinity(@DelegatesToBuilder(Affinity) Closure<?> body) {
        if (body == null) { nullAffinity(); return }
        affinitySlot(body)
        affinityPresence = PresenceState.VALUE
    }
    @Builder.Method void nullAffinity() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Affinity: field is not nullable") }
    @Builder.Method void omitAffinity() { affinitySlot = null; affinityPresence = PresenceState.ABSENT }

}
