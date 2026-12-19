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
    PresenceState getNamePresence() { nameSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getName() { nameSlot }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Volume/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null }

    /** configMap represents a configMap that should populate this volume */
    @TargetField(name="configMap", operation="configMap", presence="configMapPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource", shape=FieldShape.OBJECT, valueType=ConfigMapVolumeSource, nullable=false, required=false, itemOperation="configMapItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ConfigMapVolumeSource configMapSlot
    PresenceState getConfigMapPresence() { configMapSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    ConfigMapVolumeSource getConfigMap() { configMapSlot }
    @Builder.Method void configMap(@DelegatesToBuilder(ConfigMapVolumeSource) Closure<?> body) {
        if (body == null) { nullConfigMap(); return }
        configMapSlot(body)
    }
    @Builder.Method void nullConfigMap() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ConfigMapVolumeSource: field is not nullable") }
    @Builder.Method void omitConfigMap() { configMapSlot = null }

    /** secret represents a secret that should populate this volume. More info: https://kubernetes.io/docs/concepts/storage/volumes#secret */
    @TargetField(name="secret", operation="secret", presence="secretPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretVolumeSource", shape=FieldShape.OBJECT, valueType=SecretVolumeSource, nullable=false, required=false, itemOperation="secretItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    SecretVolumeSource secretSlot
    PresenceState getSecretPresence() { secretSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    SecretVolumeSource getSecret() { secretSlot }
    @Builder.Method void secret(@DelegatesToBuilder(SecretVolumeSource) Closure<?> body) {
        if (body == null) { nullSecret(); return }
        secretSlot(body)
    }
    @Builder.Method void nullSecret() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretVolumeSource: field is not nullable") }
    @Builder.Method void omitSecret() { secretSlot = null }

    /** emptyDir represents a temporary directory that shares a pod's lifetime. More info: https://kubernetes.io/docs/concepts/storage/volumes#emptydir */
    @TargetField(name="emptyDir", operation="emptyDir", presence="emptyDirPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EmptyDirVolumeSource", shape=FieldShape.OBJECT, valueType=EmptyDirVolumeSource, nullable=false, required=false, itemOperation="emptyDirItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    EmptyDirVolumeSource emptyDirSlot
    PresenceState getEmptyDirPresence() { emptyDirSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    EmptyDirVolumeSource getEmptyDir() { emptyDirSlot }
    @Builder.Method void emptyDir(@DelegatesToBuilder(EmptyDirVolumeSource) Closure<?> body) {
        if (body == null) { nullEmptyDir(); return }
        emptyDirSlot(body)
    }
    @Builder.Method void nullEmptyDir() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EmptyDirVolumeSource: field is not nullable") }
    @Builder.Method void omitEmptyDir() { emptyDirSlot = null }

    /** persistentVolumeClaimVolumeSource represents a reference to a PersistentVolumeClaim in the same namespace. More info: https://kubernetes.io/docs/concepts/storage/persistent-volumes#persistentvolumeclaims */
    @TargetField(name="persistentVolumeClaim", operation="persistentVolumeClaim", presence="persistentVolumeClaimPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource", shape=FieldShape.OBJECT, valueType=PersistentVolumeClaimVolumeSource, nullable=false, required=false, itemOperation="persistentVolumeClaimItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PersistentVolumeClaimVolumeSource persistentVolumeClaimSlot
    PresenceState getPersistentVolumeClaimPresence() { persistentVolumeClaimSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    PersistentVolumeClaimVolumeSource getPersistentVolumeClaim() { persistentVolumeClaimSlot }
    @Builder.Method void persistentVolumeClaim(@DelegatesToBuilder(PersistentVolumeClaimVolumeSource) Closure<?> body) {
        if (body == null) { nullPersistentVolumeClaim(); return }
        persistentVolumeClaimSlot(body)
    }
    @Builder.Method void nullPersistentVolumeClaim() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PersistentVolumeClaimVolumeSource: field is not nullable") }
    @Builder.Method void omitPersistentVolumeClaim() { persistentVolumeClaimSlot = null }

}
