// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class Container {
    /** Name of the container specified as a DNS_LABEL. Each container in a pod must have a unique name (DNS_LABEL). Cannot be updated. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** Container image name. More info: https://kubernetes.io/docs/concepts/containers/images This field is optional to allow higher level config management to default or override container images in workload controllers like Deployments and StatefulSets. */
    @TargetField(name="image", operation="image", presence="imagePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/image", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="imageItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String imageSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState imagePresence = PresenceState.ABSENT
    String getImage() { imagePresence == PresenceState.VALUE ? imageSlot : null }
    @Builder.Method void image(String supplied) {
        if (supplied == null) { nullImage(); return }
        imageSlot = supplied
        imagePresence = PresenceState.VALUE
    }
    @Builder.Method void nullImage() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/image: field is not nullable") }
    @Builder.Method void omitImage() { imageSlot = null; imagePresence = PresenceState.ABSENT }

    /** List of ports to expose from the container. Not specifying a port here DOES NOT prevent that port from being exposed. Any port which is listening on the default "0.0.0.0" address inside a container will be accessible from the network. Modifying this array with strategic merge patch may corrupt the data. For more information See https://github.com/kubernetes/kubernetes/issues/108255. Cannot be updated. */
    @TargetField(name="ports", operation="ports", presence="portsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/ports", shape=FieldShape.OBJECT_LIST, valueType=ContainerPort, nullable=false, required=false, itemOperation="port")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ContainerPortsItems portsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState portsPresence = PresenceState.ABSENT
    List<ContainerPort> getPorts() { portsPresence == PresenceState.VALUE ? portsSlot.elements : null }
    @Builder.Method void ports(@DelegatesToBuilder(ContainerPortsItems) Closure<?> body) {
        if (body == null) { nullPorts(); return }
        portsSlot(body)
        portsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyPorts() { portsSlot = null; portsSlot({}); portsPresence = PresenceState.VALUE }
    @Builder.Method void nullPorts() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/ports: field is not nullable") }
    @Builder.Method void omitPorts() { portsSlot = null; portsPresence = PresenceState.ABSENT }

    /** List of environment variables to set in the container. Cannot be updated. */
    @TargetField(name="env", operation="env", presence="envPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/env", shape=FieldShape.OBJECT_LIST, valueType=EnvVar, nullable=false, required=false, itemOperation="entry")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ContainerEnvItems envSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState envPresence = PresenceState.ABSENT
    List<EnvVar> getEnv() { envPresence == PresenceState.VALUE ? envSlot.elements : null }
    @Builder.Method void env(@DelegatesToBuilder(ContainerEnvItems) Closure<?> body) {
        if (body == null) { nullEnv(); return }
        envSlot(body)
        envPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyEnv() { envSlot = null; envSlot({}); envPresence = PresenceState.VALUE }
    @Builder.Method void nullEnv() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/env: field is not nullable") }
    @Builder.Method void omitEnv() { envSlot = null; envPresence = PresenceState.ABSENT }

    /** Entrypoint array. Not executed within a shell. The container image's ENTRYPOINT is used if this is not provided. Variable references $(VAR_NAME) are expanded using the container's environment. If a variable cannot be resolved, the reference in the input string will be unchanged. Double $$ are reduced to a single $, which allows for escaping the $(VAR_NAME) syntax: i.e. "$$(VAR_NAME)" will produce the string literal "$(VAR_NAME)". Escaped references will never be expanded, regardless of whether the variable exists or not. Cannot be updated. More info: https://kubernetes.io/docs/tasks/inject-data-application/define-command-argument-container/#running-a-command-in-a-shell */
    @TargetField(name="command", operation="command", presence="commandPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/command", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="commandItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ContainerCommandItems commandSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState commandPresence = PresenceState.ABSENT
    List<String> getCommand() { commandPresence == PresenceState.VALUE ? commandSlot.elements : null }
    @Builder.Method void command(@DelegatesToBuilder(ContainerCommandItems) Closure<?> body) {
        if (body == null) { nullCommand(); return }
        commandSlot(body)
        commandPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyCommand() { commandSlot = null; commandSlot({}); commandPresence = PresenceState.VALUE }
    @Builder.Method void nullCommand() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/command: field is not nullable") }
    @Builder.Method void omitCommand() { commandSlot = null; commandPresence = PresenceState.ABSENT }

    /** Arguments to the entrypoint. The container image's CMD is used if this is not provided. Variable references $(VAR_NAME) are expanded using the container's environment. If a variable cannot be resolved, the reference in the input string will be unchanged. Double $$ are reduced to a single $, which allows for escaping the $(VAR_NAME) syntax: i.e. "$$(VAR_NAME)" will produce the string literal "$(VAR_NAME)". Escaped references will never be expanded, regardless of whether the variable exists or not. Cannot be updated. More info: https://kubernetes.io/docs/tasks/inject-data-application/define-command-argument-container/#running-a-command-in-a-shell */
    @TargetField(name="args", operation="args", presence="argsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/args", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="argsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ContainerArgsItems argsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState argsPresence = PresenceState.ABSENT
    List<String> getArgs() { argsPresence == PresenceState.VALUE ? argsSlot.elements : null }
    @Builder.Method void args(@DelegatesToBuilder(ContainerArgsItems) Closure<?> body) {
        if (body == null) { nullArgs(); return }
        argsSlot(body)
        argsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyArgs() { argsSlot = null; argsSlot({}); argsPresence = PresenceState.VALUE }
    @Builder.Method void nullArgs() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/args: field is not nullable") }
    @Builder.Method void omitArgs() { argsSlot = null; argsPresence = PresenceState.ABSENT }

    /** Image pull policy. One of Always, Never, IfNotPresent. Defaults to Always if :latest tag is specified, or IfNotPresent otherwise. Cannot be updated. More info: https://kubernetes.io/docs/concepts/containers/images#updating-images */
    @TargetField(name="imagePullPolicy", operation="imagePullPolicy", presence="imagePullPolicyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/imagePullPolicy", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="imagePullPolicyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String imagePullPolicySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState imagePullPolicyPresence = PresenceState.ABSENT
    String getImagePullPolicy() { imagePullPolicyPresence == PresenceState.VALUE ? imagePullPolicySlot : null }
    @Builder.Method void imagePullPolicy(String supplied) {
        if (supplied == null) { nullImagePullPolicy(); return }
        imagePullPolicySlot = supplied
        imagePullPolicyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullImagePullPolicy() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/imagePullPolicy: field is not nullable") }
    @Builder.Method void omitImagePullPolicy() { imagePullPolicySlot = null; imagePullPolicyPresence = PresenceState.ABSENT }

    /** Compute Resources required by this container. Cannot be updated. More info: https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/ */
    @TargetField(name="resources", operation="resources", presence="resourcesPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ResourceRequirements", shape=FieldShape.OBJECT, valueType=ResourceRequirements, nullable=false, required=false, itemOperation="resourcesItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ResourceRequirements resourcesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState resourcesPresence = PresenceState.ABSENT
    ResourceRequirements getResources() { resourcesPresence == PresenceState.VALUE ? resourcesSlot : null }
    @Builder.Method void resources(@DelegatesToBuilder(ResourceRequirements) Closure<?> body) {
        if (body == null) { nullResources(); return }
        resourcesSlot(body)
        resourcesPresence = PresenceState.VALUE
    }
    @Builder.Method void nullResources() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/resources (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ResourceRequirements): field is not nullable") }
    @Builder.Method void omitResources() { resourcesSlot = null; resourcesPresence = PresenceState.ABSENT }

    /** Pod volumes to mount into the container's filesystem. Cannot be updated. */
    @TargetField(name="volumeMounts", operation="volumeMounts", presence="volumeMountsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/volumeMounts", shape=FieldShape.OBJECT_LIST, valueType=VolumeMount, nullable=false, required=false, itemOperation="volumeMount")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ContainerVolumeMountsItems volumeMountsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState volumeMountsPresence = PresenceState.ABSENT
    List<VolumeMount> getVolumeMounts() { volumeMountsPresence == PresenceState.VALUE ? volumeMountsSlot.elements : null }
    @Builder.Method void volumeMounts(@DelegatesToBuilder(ContainerVolumeMountsItems) Closure<?> body) {
        if (body == null) { nullVolumeMounts(); return }
        volumeMountsSlot(body)
        volumeMountsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyVolumeMounts() { volumeMountsSlot = null; volumeMountsSlot({}); volumeMountsPresence = PresenceState.VALUE }
    @Builder.Method void nullVolumeMounts() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Container/properties/volumeMounts: field is not nullable") }
    @Builder.Method void omitVolumeMounts() { volumeMountsSlot = null; volumeMountsPresence = PresenceState.ABSENT }

    /** SecurityContext defines the security options the container should be run with. If set, the fields of SecurityContext override the equivalent fields of PodSecurityContext. More info: https://kubernetes.io/docs/tasks/configure-pod-container/security-context/ */
    @TargetField(name="securityContext", operation="securityContext", presence="securityContextPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext", shape=FieldShape.OBJECT, valueType=SecurityContext, nullable=false, required=false, itemOperation="securityContextItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    SecurityContext securityContextSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState securityContextPresence = PresenceState.ABSENT
    SecurityContext getSecurityContext() { securityContextPresence == PresenceState.VALUE ? securityContextSlot : null }
    @Builder.Method void securityContext(@DelegatesToBuilder(SecurityContext) Closure<?> body) {
        if (body == null) { nullSecurityContext(); return }
        securityContextSlot(body)
        securityContextPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSecurityContext() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext: field is not nullable") }
    @Builder.Method void omitSecurityContext() { securityContextSlot = null; securityContextPresence = PresenceState.ABSENT }

    /** Periodic probe of container service readiness. Container will be removed from service endpoints if the probe fails. Cannot be updated. More info: https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle#container-probes */
    @TargetField(name="readinessProbe", operation="readinessProbe", presence="readinessProbePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe", shape=FieldShape.OBJECT, valueType=Probe, nullable=false, required=false, itemOperation="readinessProbeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Probe readinessProbeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState readinessProbePresence = PresenceState.ABSENT
    Probe getReadinessProbe() { readinessProbePresence == PresenceState.VALUE ? readinessProbeSlot : null }
    @Builder.Method void readinessProbe(@DelegatesToBuilder(Probe) Closure<?> body) {
        if (body == null) { nullReadinessProbe(); return }
        readinessProbeSlot(body)
        readinessProbePresence = PresenceState.VALUE
    }
    @Builder.Method void nullReadinessProbe() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe: field is not nullable") }
    @Builder.Method void omitReadinessProbe() { readinessProbeSlot = null; readinessProbePresence = PresenceState.ABSENT }

    /** Periodic probe of container liveness. Container will be restarted if the probe fails. Cannot be updated. More info: https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle#container-probes */
    @TargetField(name="livenessProbe", operation="livenessProbe", presence="livenessProbePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe", shape=FieldShape.OBJECT, valueType=Probe, nullable=false, required=false, itemOperation="livenessProbeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Probe livenessProbeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState livenessProbePresence = PresenceState.ABSENT
    Probe getLivenessProbe() { livenessProbePresence == PresenceState.VALUE ? livenessProbeSlot : null }
    @Builder.Method void livenessProbe(@DelegatesToBuilder(Probe) Closure<?> body) {
        if (body == null) { nullLivenessProbe(); return }
        livenessProbeSlot(body)
        livenessProbePresence = PresenceState.VALUE
    }
    @Builder.Method void nullLivenessProbe() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe: field is not nullable") }
    @Builder.Method void omitLivenessProbe() { livenessProbeSlot = null; livenessProbePresence = PresenceState.ABSENT }

    /** StartupProbe indicates that the Pod has successfully initialized. If specified, no other probes are executed until this completes successfully. If this probe fails, the Pod will be restarted, just as if the livenessProbe failed. This can be used to provide different probe parameters at the beginning of a Pod's lifecycle, when it might take a long time to load data or warm a cache, than during steady-state operation. This cannot be updated. More info: https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle#container-probes */
    @TargetField(name="startupProbe", operation="startupProbe", presence="startupProbePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe", shape=FieldShape.OBJECT, valueType=Probe, nullable=false, required=false, itemOperation="startupProbeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Probe startupProbeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState startupProbePresence = PresenceState.ABSENT
    Probe getStartupProbe() { startupProbePresence == PresenceState.VALUE ? startupProbeSlot : null }
    @Builder.Method void startupProbe(@DelegatesToBuilder(Probe) Closure<?> body) {
        if (body == null) { nullStartupProbe(); return }
        startupProbeSlot(body)
        startupProbePresence = PresenceState.VALUE
    }
    @Builder.Method void nullStartupProbe() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe: field is not nullable") }
    @Builder.Method void omitStartupProbe() { startupProbeSlot = null; startupProbePresence = PresenceState.ABSENT }

}
