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
    PresenceState getTypePresence() { typeSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getType() { typeSlot }
    @Builder.Method void type(String supplied) {
        if (supplied == null) { nullType(); return }
        typeSlot = supplied
    }
    @Builder.Method void nullType() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.DeploymentStrategy/properties/type: field is not nullable") }
    @Builder.Method void omitType() { typeSlot = null }

    /** Rolling update config params. Present only if DeploymentStrategyType = RollingUpdate. */
    @TargetField(name="rollingUpdate", operation="rollingUpdate", presence="rollingUpdatePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.RollingUpdateDeployment", shape=FieldShape.OBJECT, valueType=RollingUpdateDeployment, nullable=false, required=false, itemOperation="rollingUpdateItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    RollingUpdateDeployment rollingUpdateSlot
    PresenceState getRollingUpdatePresence() { rollingUpdateSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    RollingUpdateDeployment getRollingUpdate() { rollingUpdateSlot }
    @Builder.Method void rollingUpdate(@DelegatesToBuilder(RollingUpdateDeployment) Closure<?> body) {
        if (body == null) { nullRollingUpdate(); return }
        rollingUpdateSlot(body)
    }
    @Builder.Method void nullRollingUpdate() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.apps.v1.RollingUpdateDeployment: field is not nullable") }
    @Builder.Method void omitRollingUpdate() { rollingUpdateSlot = null }

}
