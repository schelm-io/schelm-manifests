// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ServicePort {
    /** The name of this port within the service. This must be a DNS_LABEL. All ports within a ServiceSpec must have unique names. When considering the endpoints for a Service, this must match the 'name' field in the EndpointPort. Optional if only one ServicePort is defined on this service. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="/Service/spec/ports/*/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/name)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("/Service/spec/ports/*/name (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/name): field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** The port that will be exposed by this service. */
    @TargetField(name="port", operation="port", presence="portPresence", schemaPath="/Service/spec/ports/*/port (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/port)", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=true, itemOperation="portItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer portSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState portPresence = PresenceState.ABSENT
    Integer getPort() { portPresence == PresenceState.VALUE ? portSlot : null }
    @Builder.Method void port(Integer supplied) {
        if (supplied == null) { nullPort(); return }
        portSlot = TargetValues.int32(supplied, "/Service/spec/ports/*/port (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/port)")
        portPresence = PresenceState.VALUE
    }
    @Builder.Method void port(Number supplied) { if (supplied == null) { nullPort(); return }; port(TargetValues.int32(supplied, "/Service/spec/ports/*/port (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/port)")) }
    @Builder.Method void nullPort() { throw new IllegalArgumentException("/Service/spec/ports/*/port (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/port): field is not nullable") }
    @Builder.Method void omitPort() { portSlot = null; portPresence = PresenceState.ABSENT }

    /** Number or name of the port to access on the pods targeted by the service. Number must be in the range 1 to 65535. Name must be an IANA_SVC_NAME. If this is a string, it will be looked up as a named port in the target Pod's container ports. If this is not specified, the value of the 'port' field is used (an identity map). This field is ignored for services with clusterIP=None, and should be omitted or set equal to the 'port' field. More info: https://kubernetes.io/docs/concepts/services-networking/service/#defining-a-service */
    @TargetField(name="targetPort", operation="targetPort", presence="targetPortPresence", schemaPath="/Service/spec/ports/*/targetPort (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString)", shape=FieldShape.SCALAR, valueType=IntOrString, nullable=false, required=false, itemOperation="targetPortItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IntOrString targetPortSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState targetPortPresence = PresenceState.ABSENT
    IntOrString getTargetPort() { targetPortPresence == PresenceState.VALUE ? targetPortSlot : null }
    @Builder.Method @Struct.Ignore void targetPort(IntOrString supplied) {
        if (supplied == null) { nullTargetPort(); return }
        targetPortSlot = supplied; targetPortPresence = PresenceState.VALUE
    }
    @Builder.Method @Struct.Ignore void targetPort(Integer supplied) { if (supplied == null) { nullTargetPort(); return }; targetPort(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void targetPort(Number supplied) { if (supplied == null) { nullTargetPort(); return }; targetPort(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void targetPort(String supplied) { if (supplied == null) { nullTargetPort(); return }; targetPort(IntOrString.of(supplied)) }
    @Builder.Method void nullTargetPort() { throw new IllegalArgumentException("/Service/spec/ports/*/targetPort (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString): field is not nullable") }
    @Builder.Method void omitTargetPort() { targetPortSlot = null; targetPortPresence = PresenceState.ABSENT }

    /** The IP protocol for this port. Supports "TCP", "UDP", and "SCTP". Default is TCP. */
    @TargetField(name="protocol", operation="protocol", presence="protocolPresence", schemaPath="/Service/spec/ports/*/protocol (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/protocol)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="protocolItem")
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
    @Builder.Method void nullProtocol() { throw new IllegalArgumentException("/Service/spec/ports/*/protocol (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/protocol): field is not nullable") }
    @Builder.Method void omitProtocol() { protocolSlot = null; protocolPresence = PresenceState.ABSENT }

    /** The port on each node on which this service is exposed when type is NodePort or LoadBalancer.  Usually assigned by the system. If a value is specified, in-range, and not in use it will be used, otherwise the operation will fail.  If not specified, a port will be allocated if this Service requires one.  If this field is specified when creating a Service which does not need it, creation will fail. This field will be wiped when updating a Service to no longer need it (e.g. changing type from NodePort to ClusterIP). More info: https://kubernetes.io/docs/concepts/services-networking/service/#type-nodeport */
    @TargetField(name="nodePort", operation="nodePort", presence="nodePortPresence", schemaPath="/Service/spec/ports/*/nodePort (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/nodePort)", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="nodePortItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer nodePortSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState nodePortPresence = PresenceState.ABSENT
    Integer getNodePort() { nodePortPresence == PresenceState.VALUE ? nodePortSlot : null }
    @Builder.Method void nodePort(Integer supplied) {
        if (supplied == null) { nullNodePort(); return }
        nodePortSlot = TargetValues.int32(supplied, "/Service/spec/ports/*/nodePort (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/nodePort)")
        nodePortPresence = PresenceState.VALUE
    }
    @Builder.Method void nodePort(Number supplied) { if (supplied == null) { nullNodePort(); return }; nodePort(TargetValues.int32(supplied, "/Service/spec/ports/*/nodePort (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/nodePort)")) }
    @Builder.Method void nullNodePort() { throw new IllegalArgumentException("/Service/spec/ports/*/nodePort (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/nodePort): field is not nullable") }
    @Builder.Method void omitNodePort() { nodePortSlot = null; nodePortPresence = PresenceState.ABSENT }

    /** The application protocol for this port. This is used as a hint for implementations to offer richer behavior for protocols that they understand. This field follows standard Kubernetes label syntax. Valid values are either:  * Un-prefixed protocol names - reserved for IANA standard service names (as per RFC-6335 and https://www.iana.org/assignments/service-names).  * Kubernetes-defined prefixed names:   * 'kubernetes.io/h2c' - HTTP/2 prior knowledge over cleartext as described in https://www.rfc-editor.org/rfc/rfc9113.html#name-starting-http-2-with-prior-   * 'kubernetes.io/ws'  - WebSocket over cleartext as described in https://www.rfc-editor.org/rfc/rfc6455   * 'kubernetes.io/wss' - WebSocket over TLS as described in https://www.rfc-editor.org/rfc/rfc6455  * Other protocols should use implementation-defined prefixed names such as mycompany.com/my-custom-protocol. */
    @TargetField(name="appProtocol", operation="appProtocol", presence="appProtocolPresence", schemaPath="/Service/spec/ports/*/appProtocol (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/appProtocol)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="appProtocolItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String appProtocolSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState appProtocolPresence = PresenceState.ABSENT
    String getAppProtocol() { appProtocolPresence == PresenceState.VALUE ? appProtocolSlot : null }
    @Builder.Method void appProtocol(String supplied) {
        if (supplied == null) { nullAppProtocol(); return }
        appProtocolSlot = supplied
        appProtocolPresence = PresenceState.VALUE
    }
    @Builder.Method void nullAppProtocol() { throw new IllegalArgumentException("/Service/spec/ports/*/appProtocol (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServicePort/properties/appProtocol): field is not nullable") }
    @Builder.Method void omitAppProtocol() { appProtocolSlot = null; appProtocolPresence = PresenceState.ABSENT }

}
