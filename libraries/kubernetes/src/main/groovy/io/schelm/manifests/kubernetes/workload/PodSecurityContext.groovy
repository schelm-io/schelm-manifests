// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class PodSecurityContext {
    /** The UID to run the entrypoint of the container process. Defaults to user specified in image metadata if unspecified. May also be set in SecurityContext.  If set in both SecurityContext and PodSecurityContext, the value specified in SecurityContext takes precedence for that container. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="runAsUser", operation="runAsUser", presence="runAsUserPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsUser", shape=FieldShape.SCALAR, valueType=Long, nullable=false, required=false, itemOperation="runAsUserItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Long runAsUserSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState runAsUserPresence = PresenceState.ABSENT
    Long getRunAsUser() { runAsUserPresence == PresenceState.VALUE ? runAsUserSlot : null }
    @Builder.Method void runAsUser(Long supplied) {
        if (supplied == null) { nullRunAsUser(); return }
        runAsUserSlot = TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsUser")
        runAsUserPresence = PresenceState.VALUE
    }
    @Builder.Method void runAsUser(Number supplied) { if (supplied == null) { nullRunAsUser(); return }; runAsUser(TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsUser")) }
    @Builder.Method void nullRunAsUser() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsUser: field is not nullable") }
    @Builder.Method void omitRunAsUser() { runAsUserSlot = null; runAsUserPresence = PresenceState.ABSENT }

    /** The GID to run the entrypoint of the container process. Uses runtime default if unset. May also be set in SecurityContext.  If set in both SecurityContext and PodSecurityContext, the value specified in SecurityContext takes precedence for that container. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="runAsGroup", operation="runAsGroup", presence="runAsGroupPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsGroup", shape=FieldShape.SCALAR, valueType=Long, nullable=false, required=false, itemOperation="runAsGroupItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Long runAsGroupSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState runAsGroupPresence = PresenceState.ABSENT
    Long getRunAsGroup() { runAsGroupPresence == PresenceState.VALUE ? runAsGroupSlot : null }
    @Builder.Method void runAsGroup(Long supplied) {
        if (supplied == null) { nullRunAsGroup(); return }
        runAsGroupSlot = TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsGroup")
        runAsGroupPresence = PresenceState.VALUE
    }
    @Builder.Method void runAsGroup(Number supplied) { if (supplied == null) { nullRunAsGroup(); return }; runAsGroup(TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsGroup")) }
    @Builder.Method void nullRunAsGroup() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsGroup: field is not nullable") }
    @Builder.Method void omitRunAsGroup() { runAsGroupSlot = null; runAsGroupPresence = PresenceState.ABSENT }

    /** Indicates that the container must run as a non-root user. If true, the Kubelet will validate the image at runtime to ensure that it does not run as UID 0 (root) and fail to start the container if it does. If unset or false, no such validation will be performed. May also be set in SecurityContext.  If set in both SecurityContext and PodSecurityContext, the value specified in SecurityContext takes precedence. */
    @TargetField(name="runAsNonRoot", operation="runAsNonRoot", presence="runAsNonRootPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsNonRoot", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="runAsNonRootItem")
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
    @Builder.Method void nullRunAsNonRoot() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/runAsNonRoot: field is not nullable") }
    @Builder.Method void omitRunAsNonRoot() { runAsNonRootSlot = null; runAsNonRootPresence = PresenceState.ABSENT }

    /** A special supplemental group that applies to all containers in a pod. Some volume types allow the Kubelet to change the ownership of that volume to be owned by the pod:  1. The owning GID will be the FSGroup 2. The setgid bit is set (new files created in the volume will be owned by FSGroup) 3. The permission bits are OR'd with rw-rw----  If unset, the Kubelet will not modify the ownership and permissions of any volume. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="fsGroup", operation="fsGroup", presence="fsGroupPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/fsGroup", shape=FieldShape.SCALAR, valueType=Long, nullable=false, required=false, itemOperation="fsGroupItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Long fsGroupSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState fsGroupPresence = PresenceState.ABSENT
    Long getFsGroup() { fsGroupPresence == PresenceState.VALUE ? fsGroupSlot : null }
    @Builder.Method void fsGroup(Long supplied) {
        if (supplied == null) { nullFsGroup(); return }
        fsGroupSlot = TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/fsGroup")
        fsGroupPresence = PresenceState.VALUE
    }
    @Builder.Method void fsGroup(Number supplied) { if (supplied == null) { nullFsGroup(); return }; fsGroup(TargetValues.int64(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/fsGroup")) }
    @Builder.Method void nullFsGroup() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/fsGroup: field is not nullable") }
    @Builder.Method void omitFsGroup() { fsGroupSlot = null; fsGroupPresence = PresenceState.ABSENT }

    /** fsGroupChangePolicy defines behavior of changing ownership and permission of the volume before being exposed inside Pod. This field will only apply to volume types which support fsGroup based ownership(and permissions). It will have no effect on ephemeral volume types such as: secret, configmaps and emptydir. Valid values are "OnRootMismatch" and "Always". If not specified, "Always" is used. Note that this field cannot be set when spec.os.name is windows. */
    @TargetField(name="fsGroupChangePolicy", operation="fsGroupChangePolicy", presence="fsGroupChangePolicyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/fsGroupChangePolicy", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="fsGroupChangePolicyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String fsGroupChangePolicySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState fsGroupChangePolicyPresence = PresenceState.ABSENT
    String getFsGroupChangePolicy() { fsGroupChangePolicyPresence == PresenceState.VALUE ? fsGroupChangePolicySlot : null }
    @Builder.Method void fsGroupChangePolicy(String supplied) {
        if (supplied == null) { nullFsGroupChangePolicy(); return }
        fsGroupChangePolicySlot = supplied
        fsGroupChangePolicyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullFsGroupChangePolicy() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSecurityContext/properties/fsGroupChangePolicy: field is not nullable") }
    @Builder.Method void omitFsGroupChangePolicy() { fsGroupChangePolicySlot = null; fsGroupChangePolicyPresence = PresenceState.ABSENT }

}
