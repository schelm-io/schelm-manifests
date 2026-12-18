// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class SecurityContext {
    /** The UID to run the entrypoint of the container process. Defaults to user specified in image metadata if unspecified. May also be set in PodSecurityContext.  If set in both SecurityContext and PodSecurityContext, the value specified in SecurityContext takes precedence. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="runAsUser", operation="runAsUser", presence="runAsUserPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsUser", shape=FieldShape.SCALAR, valueType=Long, nullable=false, required=false, itemOperation="runAsUserItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Long runAsUserSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState runAsUserPresence = PresenceState.ABSENT
    Long getRunAsUser() { runAsUserPresence == PresenceState.VALUE ? runAsUserSlot : null }
    @Builder.Method void runAsUser(Long supplied) {
        if (supplied == null) { nullRunAsUser(); return }
        runAsUserSlot = TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsUser")
        runAsUserPresence = PresenceState.VALUE
    }
    @Builder.Method void runAsUser(Number supplied) { if (supplied == null) { nullRunAsUser(); return }; runAsUser(TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsUser")) }
    @Builder.Method void nullRunAsUser() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsUser: field is not nullable") }
    @Builder.Method void omitRunAsUser() { runAsUserSlot = null; runAsUserPresence = PresenceState.ABSENT }

    /** The GID to run the entrypoint of the container process. Uses runtime default if unset. May also be set in PodSecurityContext.  If set in both SecurityContext and PodSecurityContext, the value specified in SecurityContext takes precedence. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="runAsGroup", operation="runAsGroup", presence="runAsGroupPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsGroup", shape=FieldShape.SCALAR, valueType=Long, nullable=false, required=false, itemOperation="runAsGroupItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Long runAsGroupSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState runAsGroupPresence = PresenceState.ABSENT
    Long getRunAsGroup() { runAsGroupPresence == PresenceState.VALUE ? runAsGroupSlot : null }
    @Builder.Method void runAsGroup(Long supplied) {
        if (supplied == null) { nullRunAsGroup(); return }
        runAsGroupSlot = TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsGroup")
        runAsGroupPresence = PresenceState.VALUE
    }
    @Builder.Method void runAsGroup(Number supplied) { if (supplied == null) { nullRunAsGroup(); return }; runAsGroup(TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsGroup")) }
    @Builder.Method void nullRunAsGroup() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsGroup: field is not nullable") }
    @Builder.Method void omitRunAsGroup() { runAsGroupSlot = null; runAsGroupPresence = PresenceState.ABSENT }

    /** Indicates that the container must run as a non-root user. If true, the Kubelet will validate the image at runtime to ensure that it does not run as UID 0 (root) and fail to start the container if it does. If unset or false, no such validation will be performed. May also be set in PodSecurityContext.  If set in both SecurityContext and PodSecurityContext, the value specified in SecurityContext takes precedence. */
    @TargetField(name="runAsNonRoot", operation="runAsNonRoot", presence="runAsNonRootPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsNonRoot", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="runAsNonRootItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean runAsNonRootSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState runAsNonRootPresence = PresenceState.ABSENT
    Boolean getRunAsNonRoot() { runAsNonRootPresence == PresenceState.VALUE ? runAsNonRootSlot : null }
    @Builder.Method void runAsNonRoot(Boolean supplied) {
        if (supplied == null) { nullRunAsNonRoot(); return }
        runAsNonRootSlot = supplied
        runAsNonRootPresence = PresenceState.VALUE
    }
    @Builder.Method void nullRunAsNonRoot() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/runAsNonRoot: field is not nullable") }
    @Builder.Method void omitRunAsNonRoot() { runAsNonRootSlot = null; runAsNonRootPresence = PresenceState.ABSENT }

    /** Whether this container has a read-only root filesystem. Default is false. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="readOnlyRootFilesystem", operation="readOnlyRootFilesystem", presence="readOnlyRootFilesystemPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/readOnlyRootFilesystem", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="readOnlyRootFilesystemItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean readOnlyRootFilesystemSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState readOnlyRootFilesystemPresence = PresenceState.ABSENT
    Boolean getReadOnlyRootFilesystem() { readOnlyRootFilesystemPresence == PresenceState.VALUE ? readOnlyRootFilesystemSlot : null }
    @Builder.Method void readOnlyRootFilesystem(Boolean supplied) {
        if (supplied == null) { nullReadOnlyRootFilesystem(); return }
        readOnlyRootFilesystemSlot = supplied
        readOnlyRootFilesystemPresence = PresenceState.VALUE
    }
    @Builder.Method void nullReadOnlyRootFilesystem() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/readOnlyRootFilesystem: field is not nullable") }
    @Builder.Method void omitReadOnlyRootFilesystem() { readOnlyRootFilesystemSlot = null; readOnlyRootFilesystemPresence = PresenceState.ABSENT }

    /** AllowPrivilegeEscalation controls whether a process can gain more privileges than its parent process. This bool directly controls if the no_new_privs flag will be set on the container process. AllowPrivilegeEscalation is true always when the container is: 1) run as Privileged 2) has CAP_SYS_ADMIN Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="allowPrivilegeEscalation", operation="allowPrivilegeEscalation", presence="allowPrivilegeEscalationPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/allowPrivilegeEscalation", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="allowPrivilegeEscalationItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean allowPrivilegeEscalationSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState allowPrivilegeEscalationPresence = PresenceState.ABSENT
    Boolean getAllowPrivilegeEscalation() { allowPrivilegeEscalationPresence == PresenceState.VALUE ? allowPrivilegeEscalationSlot : null }
    @Builder.Method void allowPrivilegeEscalation(Boolean supplied) {
        if (supplied == null) { nullAllowPrivilegeEscalation(); return }
        allowPrivilegeEscalationSlot = supplied
        allowPrivilegeEscalationPresence = PresenceState.VALUE
    }
    @Builder.Method void nullAllowPrivilegeEscalation() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/allowPrivilegeEscalation: field is not nullable") }
    @Builder.Method void omitAllowPrivilegeEscalation() { allowPrivilegeEscalationSlot = null; allowPrivilegeEscalationPresence = PresenceState.ABSENT }

    /** Run container in privileged mode. Processes in privileged containers are essentially equivalent to root on the host. Defaults to false. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="privileged", operation="privileged", presence="privilegedPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/privileged", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="privilegedItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean privilegedSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState privilegedPresence = PresenceState.ABSENT
    Boolean getPrivileged() { privilegedPresence == PresenceState.VALUE ? privilegedSlot : null }
    @Builder.Method void privileged(Boolean supplied) {
        if (supplied == null) { nullPrivileged(); return }
        privilegedSlot = supplied
        privilegedPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPrivileged() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecurityContext/properties/privileged: field is not nullable") }
    @Builder.Method void omitPrivileged() { privilegedSlot = null; privilegedPresence = PresenceState.ABSENT }

    /** The capabilities to add/drop when running containers. Defaults to the default set of capabilities granted by the container runtime. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="capabilities", operation="capabilities", presence="capabilitiesPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Capabilities", shape=FieldShape.OBJECT, valueType=Capabilities, nullable=false, required=false, itemOperation="capabilitiesItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Capabilities capabilitiesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState capabilitiesPresence = PresenceState.ABSENT
    Capabilities getCapabilities() { capabilitiesPresence == PresenceState.VALUE ? capabilitiesSlot : null }
    @Builder.Method void capabilities(@DelegatesToBuilder(Capabilities) Closure<?> body) {
        if (body == null) { nullCapabilities(); return }
        capabilitiesSlot(body)
        capabilitiesPresence = PresenceState.VALUE
    }
    @Builder.Method void nullCapabilities() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Capabilities: field is not nullable") }
    @Builder.Method void omitCapabilities() { capabilitiesSlot = null; capabilitiesPresence = PresenceState.ABSENT }

}
