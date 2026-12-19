// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class SecretKeySelector {
    /** Name of the referent. This field is effectively required, but due to backwards compatibility is allowed to be empty. Instances of this type with an empty value here are almost certainly wrong. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/names/#names */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="nameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nameSlot
    PresenceState getNamePresence() { nameSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getName() { nameSlot }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/env/*/valueFrom/secretKeyRef/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null }

    /** The key of the secret to select from.  Must be a valid secret key. */
    @TargetField(name="key", operation="key", presence="keyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector/properties/key", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="keyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String keySlot
    PresenceState getKeyPresence() { keySlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getKey() { keySlot }
    @Builder.Method void key(String supplied) {
        if (supplied == null) { nullKey(); return }
        keySlot = supplied
    }
    @Builder.Method void nullKey() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/env/*/valueFrom/secretKeyRef/key (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector/properties/key): field is not nullable") }
    @Builder.Method void omitKey() { keySlot = null }

    /** Specify whether the Secret or its key must be defined */
    @TargetField(name="optional", operation="optional", presence="optionalPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector/properties/optional", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="optionalItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean optionalSlot
    PresenceState getOptionalPresence() { optionalSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    Boolean getOptional() { optionalSlot }
    @Builder.Method void optional(Boolean supplied) {
        if (supplied == null) { nullOptional(); return }
        optionalSlot = supplied
    }
    @Builder.Method void nullOptional() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/env/*/valueFrom/secretKeyRef/optional (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector/properties/optional): field is not nullable") }
    @Builder.Method void omitOptional() { optionalSlot = null }

}
