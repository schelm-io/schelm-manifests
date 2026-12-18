// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class IngressServiceBackend {
    /** name is the referenced service. The service must exist in the same namespace as the Ingress object. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressServiceBackend/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressServiceBackend/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** port of the referenced service. A port name or port number is required for a IngressServiceBackend. */
    @TargetField(name="port", operation="port", presence="portPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort", shape=FieldShape.OBJECT, valueType=ServiceBackendPort, nullable=false, required=false, itemOperation="portItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ServiceBackendPort portSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState portPresence = PresenceState.ABSENT
    ServiceBackendPort getPort() { portPresence == PresenceState.VALUE ? portSlot : null }
    @Builder.Method void port(@DelegatesToBuilder(ServiceBackendPort) Closure<?> body) {
        if (body == null) { nullPort(); return }
        portSlot(body)
        portPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPort() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort: field is not nullable") }
    @Builder.Method void omitPort() { portSlot = null; portPresence = PresenceState.ABSENT }

}
