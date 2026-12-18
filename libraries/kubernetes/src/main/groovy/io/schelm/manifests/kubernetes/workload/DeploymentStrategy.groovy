// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class DeploymentStrategy {
    /** Type of deployment. Can be "Recreate" or "RollingUpdate". Default is RollingUpdate. */
    @TargetField(name="type", operation="type", presence="typePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentStrategy/properties/type", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="typeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String typeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState typePresence = PresenceState.ABSENT
    String getType() { typePresence == PresenceState.VALUE ? typeSlot : null }
    @Builder.Method void type(String supplied) {
        if (supplied == null) { nullType(); return }
        typeSlot = supplied
        typePresence = PresenceState.VALUE
    }
    @Builder.Method void nullType() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentStrategy/properties/type: field is not nullable") }
    @Builder.Method void omitType() { typeSlot = null; typePresence = PresenceState.ABSENT }

    /** Rolling update config params. Present only if DeploymentStrategyType = RollingUpdate. */
    @TargetField(name="rollingUpdate", operation="rollingUpdate", presence="rollingUpdatePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.RollingUpdateDeployment", shape=FieldShape.OBJECT, valueType=RollingUpdateDeployment, nullable=false, required=false, itemOperation="rollingUpdateItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    RollingUpdateDeployment rollingUpdateSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState rollingUpdatePresence = PresenceState.ABSENT
    RollingUpdateDeployment getRollingUpdate() { rollingUpdatePresence == PresenceState.VALUE ? rollingUpdateSlot : null }
    @Builder.Method void rollingUpdate(@DelegatesToBuilder(RollingUpdateDeployment) Closure<?> body) {
        if (body == null) { nullRollingUpdate(); return }
        rollingUpdateSlot(body)
        rollingUpdatePresence = PresenceState.VALUE
    }
    @Builder.Method void nullRollingUpdate() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.RollingUpdateDeployment: field is not nullable") }
    @Builder.Method void omitRollingUpdate() { rollingUpdateSlot = null; rollingUpdatePresence = PresenceState.ABSENT }

}
