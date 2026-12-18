// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ContainerPort {
    /** Number of port to expose on the pod's IP address. This must be a valid port number, 0 < x < 65536. */
    @TargetField(name="containerPort", operation="containerPort", presence="containerPortPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/containerPort", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=true, itemOperation="containerPortItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer containerPortSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState containerPortPresence = PresenceState.ABSENT
    Integer getContainerPort() { containerPortPresence == PresenceState.VALUE ? containerPortSlot : null }
    @Builder.Method void containerPort(Integer supplied) {
        if (supplied == null) { nullContainerPort(); return }
        containerPortSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/containerPort")
        containerPortPresence = PresenceState.VALUE
    }
    @Builder.Method void containerPort(Number supplied) { if (supplied == null) { nullContainerPort(); return }; containerPort(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/containerPort")) }
    @Builder.Method void nullContainerPort() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/containerPort: field is not nullable") }
    @Builder.Method void omitContainerPort() { containerPortSlot = null; containerPortPresence = PresenceState.ABSENT }

    /** If specified, this must be an IANA_SVC_NAME and unique within the pod. Each named port in a pod must have a unique name. Name for the port that can be referred to by services. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** Protocol for port. Must be UDP, TCP, or SCTP. Defaults to "TCP". */
    @TargetField(name="protocol", operation="protocol", presence="protocolPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/protocol", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="protocolItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String protocolSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState protocolPresence = PresenceState.ABSENT
    String getProtocol() { protocolPresence == PresenceState.VALUE ? protocolSlot : null }
    @Builder.Method void protocol(String supplied) {
        if (supplied == null) { nullProtocol(); return }
        protocolSlot = supplied
        protocolPresence = PresenceState.VALUE
    }
    @Builder.Method void nullProtocol() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ContainerPort/properties/protocol: field is not nullable") }
    @Builder.Method void omitProtocol() { protocolSlot = null; protocolPresence = PresenceState.ABSENT }

}
