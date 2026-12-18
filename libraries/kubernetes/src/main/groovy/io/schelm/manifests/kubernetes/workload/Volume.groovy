// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class Volume {
    /** name of the volume. Must be a DNS_LABEL and unique within the pod. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/names/#names */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Volume/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Volume/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** configMap represents a configMap that should populate this volume */
    @TargetField(name="configMap", operation="configMap", presence="configMapPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource", shape=FieldShape.OBJECT, valueType=ConfigMapVolumeSource, nullable=false, required=false, itemOperation="configMapItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ConfigMapVolumeSource configMapSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState configMapPresence = PresenceState.ABSENT
    ConfigMapVolumeSource getConfigMap() { configMapPresence == PresenceState.VALUE ? configMapSlot : null }
    @Builder.Method void configMap(@DelegatesToBuilder(ConfigMapVolumeSource) Closure<?> body) {
        if (body == null) { nullConfigMap(); return }
        configMapSlot(body)
        configMapPresence = PresenceState.VALUE
    }
    @Builder.Method void nullConfigMap() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource: field is not nullable") }
    @Builder.Method void omitConfigMap() { configMapSlot = null; configMapPresence = PresenceState.ABSENT }

    /** secret represents a secret that should populate this volume. More info: https://kubernetes.io/docs/concepts/storage/volumes#secret */
    @TargetField(name="secret", operation="secret", presence="secretPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretVolumeSource", shape=FieldShape.OBJECT, valueType=SecretVolumeSource, nullable=false, required=false, itemOperation="secretItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    SecretVolumeSource secretSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState secretPresence = PresenceState.ABSENT
    SecretVolumeSource getSecret() { secretPresence == PresenceState.VALUE ? secretSlot : null }
    @Builder.Method void secret(@DelegatesToBuilder(SecretVolumeSource) Closure<?> body) {
        if (body == null) { nullSecret(); return }
        secretSlot(body)
        secretPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSecret() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretVolumeSource: field is not nullable") }
    @Builder.Method void omitSecret() { secretSlot = null; secretPresence = PresenceState.ABSENT }

    /** emptyDir represents a temporary directory that shares a pod's lifetime. More info: https://kubernetes.io/docs/concepts/storage/volumes#emptydir */
    @TargetField(name="emptyDir", operation="emptyDir", presence="emptyDirPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EmptyDirVolumeSource", shape=FieldShape.OBJECT, valueType=EmptyDirVolumeSource, nullable=false, required=false, itemOperation="emptyDirItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    EmptyDirVolumeSource emptyDirSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState emptyDirPresence = PresenceState.ABSENT
    EmptyDirVolumeSource getEmptyDir() { emptyDirPresence == PresenceState.VALUE ? emptyDirSlot : null }
    @Builder.Method void emptyDir(@DelegatesToBuilder(EmptyDirVolumeSource) Closure<?> body) {
        if (body == null) { nullEmptyDir(); return }
        emptyDirSlot(body)
        emptyDirPresence = PresenceState.VALUE
    }
    @Builder.Method void nullEmptyDir() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EmptyDirVolumeSource: field is not nullable") }
    @Builder.Method void omitEmptyDir() { emptyDirSlot = null; emptyDirPresence = PresenceState.ABSENT }

    /** persistentVolumeClaimVolumeSource represents a reference to a PersistentVolumeClaim in the same namespace. More info: https://kubernetes.io/docs/concepts/storage/persistent-volumes#persistentvolumeclaims */
    @TargetField(name="persistentVolumeClaim", operation="persistentVolumeClaim", presence="persistentVolumeClaimPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource", shape=FieldShape.OBJECT, valueType=PersistentVolumeClaimVolumeSource, nullable=false, required=false, itemOperation="persistentVolumeClaimItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PersistentVolumeClaimVolumeSource persistentVolumeClaimSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState persistentVolumeClaimPresence = PresenceState.ABSENT
    PersistentVolumeClaimVolumeSource getPersistentVolumeClaim() { persistentVolumeClaimPresence == PresenceState.VALUE ? persistentVolumeClaimSlot : null }
    @Builder.Method void persistentVolumeClaim(@DelegatesToBuilder(PersistentVolumeClaimVolumeSource) Closure<?> body) {
        if (body == null) { nullPersistentVolumeClaim(); return }
        persistentVolumeClaimSlot(body)
        persistentVolumeClaimPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPersistentVolumeClaim() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource: field is not nullable") }
    @Builder.Method void omitPersistentVolumeClaim() { persistentVolumeClaimSlot = null; persistentVolumeClaimPresence = PresenceState.ABSENT }

}
