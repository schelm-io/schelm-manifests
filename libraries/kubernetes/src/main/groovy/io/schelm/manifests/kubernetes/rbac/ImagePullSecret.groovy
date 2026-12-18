// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.rbac
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ImagePullSecret {
    /** Name of the referent. This field is effectively required, but due to backwards compatibility is allowed to be empty. Instances of this type with an empty value here are almost certainly wrong. More info: https://kubernetes.io/docs/concepts/overview/working-with-objects/names/#names */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/ServiceAccount/imagePullSecrets/*/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.LocalObjectReference/properties/name)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("/ServiceAccount/imagePullSecrets/*/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.LocalObjectReference/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

}
