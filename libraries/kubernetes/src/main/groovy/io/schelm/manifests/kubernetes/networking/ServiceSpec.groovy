// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ServiceSpec {
    /** type determines how the Service is exposed. Defaults to ClusterIP. Valid options are ExternalName, ClusterIP, NodePort, and LoadBalancer. "ClusterIP" allocates a cluster-internal IP address for load-balancing to endpoints. Endpoints are determined by the selector or if that is not specified, by manual construction of an Endpoints object or EndpointSlice objects. If clusterIP is "None", no virtual IP is allocated and the endpoints are published as a set of endpoints rather than a virtual IP. "NodePort" builds on ClusterIP and allocates a port on every node which routes to the same endpoints as the clusterIP. "LoadBalancer" builds on NodePort and creates an external load-balancer (if supported in the current cloud) which routes to the same endpoints as the clusterIP. "ExternalName" aliases this service to the specified externalName. Several other fields do not apply to ExternalName services. More info: https://kubernetes.io/docs/concepts/services-networking/service/#publishing-services-service-types */
    @TargetField(name="type", operation="type", presence="typePresence", schemaPath="/Service/spec/type (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/type)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="typeItem")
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
    @Builder.Method void nullType() { throw new IllegalArgumentException("/Service/spec/type (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/type): field is not nullable") }
    @Builder.Method void omitType() { typeSlot = null; typePresence = PresenceState.ABSENT }

    /** Route service traffic to pods with label keys and values matching this selector. If empty or not present, the service is assumed to have an external process managing its endpoints, which Kubernetes will not modify. Only applies to types ClusterIP, NodePort, and LoadBalancer. Ignored if type is ExternalName. More info: https://kubernetes.io/docs/concepts/services-networking/service/ */
    @TargetField(name="selector", operation="selector", presence="selectorPresence", schemaPath="/Service/spec/selector (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/selector)", shape=FieldShape.MAP, valueType=String, nullable=false, required=false, itemOperation="selectorItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Map<String, String> selectorSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState selectorPresence = PresenceState.ABSENT
    Map<String, String> getSelector() { selectorPresence == PresenceState.VALUE ? TargetValues.copyMap(selectorSlot) : null }
    @Builder.Method void selector(Map<String, String> supplied) {
        if (supplied == null) { nullSelector(); return }
        selectorSlot = TargetValues.storeMap(supplied)
        selectorPresence = PresenceState.VALUE
    }
    @Builder.Method void selectorEntry(String key, String supplied) { selectorSlot = TargetValues.putStored(selectorPresence == PresenceState.VALUE ? selectorSlot : [:], key, supplied); selectorPresence = PresenceState.VALUE }
    @Builder.Method void emptySelector() { selectorSlot = [:]; selectorPresence = PresenceState.VALUE }
    @Builder.Method void nullSelector() { throw new IllegalArgumentException("/Service/spec/selector (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/selector): field is not nullable") }
    @Builder.Method void omitSelector() { selectorSlot = [:]; selectorPresence = PresenceState.ABSENT }

    /** The list of ports that are exposed by this service. More info: https://kubernetes.io/docs/concepts/services-networking/service/#virtual-ips-and-service-proxies */
    @TargetField(name="ports", operation="ports", presence="portsPresence", schemaPath="/Service/spec/ports (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/ports)", shape=FieldShape.OBJECT_LIST, valueType=ServicePort, nullable=false, required=false, itemOperation="port")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ServiceSpecPortsItems portsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState portsPresence = PresenceState.ABSENT
    List<ServicePort> getPorts() { portsPresence == PresenceState.VALUE ? portsSlot.elements : null }
    @Builder.Method void ports(@DelegatesToBuilder(ServiceSpecPortsItems) Closure<?> body) {
        if (body == null) { nullPorts(); return }
        portsSlot(body)
        portsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyPorts() { portsSlot = null; portsSlot({}); portsPresence = PresenceState.VALUE }
    @Builder.Method void nullPorts() { throw new IllegalArgumentException("/Service/spec/ports (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/ports): field is not nullable") }
    @Builder.Method void omitPorts() { portsSlot = null; portsPresence = PresenceState.ABSENT }

    /** clusterIP is the IP address of the service and is usually assigned randomly. If an address is specified manually, is in-range (as per system configuration), and is not in use, it will be allocated to the service; otherwise creation of the service will fail. This field may not be changed through updates unless the type field is also being changed to ExternalName (which requires this field to be blank) or the type field is being changed from ExternalName (in which case this field may optionally be specified, as describe above).  Valid values are "None", empty string (""), or a valid IP address. Setting this to "None" makes a "headless service" (no virtual IP), which is useful when direct endpoint connections are preferred and proxying is not required.  Only applies to types ClusterIP, NodePort, and LoadBalancer. If this field is specified when creating a Service of type ExternalName, creation will fail. This field will be wiped when updating a Service to type ExternalName. More info: https://kubernetes.io/docs/concepts/services-networking/service/#virtual-ips-and-service-proxies */
    @TargetField(name="clusterIP", operation="clusterIP", presence="clusterIPPresence", schemaPath="/Service/spec/clusterIP (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/clusterIP)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="clusterIPItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String clusterIPSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState clusterIPPresence = PresenceState.ABSENT
    String getClusterIP() { clusterIPPresence == PresenceState.VALUE ? clusterIPSlot : null }
    @Builder.Method void clusterIP(String supplied) {
        if (supplied == null) { nullClusterIP(); return }
        clusterIPSlot = supplied
        clusterIPPresence = PresenceState.VALUE
    }
    @Builder.Method void nullClusterIP() { throw new IllegalArgumentException("/Service/spec/clusterIP (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/clusterIP): field is not nullable") }
    @Builder.Method void omitClusterIP() { clusterIPSlot = null; clusterIPPresence = PresenceState.ABSENT }

    /** externalTrafficPolicy describes how nodes distribute service traffic they receive on one of the Service's "externally-facing" addresses (NodePorts, ExternalIPs, and LoadBalancer IPs). If set to "Local", the proxy will configure the service in a way that assumes that external load balancers will take care of balancing the service traffic between nodes, and so each node will deliver traffic only to the node-local endpoints of the service, without masquerading the client source IP. (Traffic mistakenly sent to a node with no endpoints will be dropped.) The default value, "Cluster", uses the standard behavior of routing to all endpoints evenly (possibly modified by topology and other features). Note that traffic sent to an External IP or LoadBalancer IP from within the cluster will always get "Cluster" semantics, but clients sending to a NodePort from within the cluster may need to take traffic policy into account when picking a node. */
    @TargetField(name="externalTrafficPolicy", operation="externalTrafficPolicy", presence="externalTrafficPolicyPresence", schemaPath="/Service/spec/externalTrafficPolicy (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/externalTrafficPolicy)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="externalTrafficPolicyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String externalTrafficPolicySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState externalTrafficPolicyPresence = PresenceState.ABSENT
    String getExternalTrafficPolicy() { externalTrafficPolicyPresence == PresenceState.VALUE ? externalTrafficPolicySlot : null }
    @Builder.Method void externalTrafficPolicy(String supplied) {
        if (supplied == null) { nullExternalTrafficPolicy(); return }
        externalTrafficPolicySlot = supplied
        externalTrafficPolicyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullExternalTrafficPolicy() { throw new IllegalArgumentException("/Service/spec/externalTrafficPolicy (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/externalTrafficPolicy): field is not nullable") }
    @Builder.Method void omitExternalTrafficPolicy() { externalTrafficPolicySlot = null; externalTrafficPolicyPresence = PresenceState.ABSENT }

    /** Supports "ClientIP" and "None". Used to maintain session affinity. Enable client IP based session affinity. Must be ClientIP or None. Defaults to None. More info: https://kubernetes.io/docs/concepts/services-networking/service/#virtual-ips-and-service-proxies */
    @TargetField(name="sessionAffinity", operation="sessionAffinity", presence="sessionAffinityPresence", schemaPath="/Service/spec/sessionAffinity (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/sessionAffinity)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="sessionAffinityItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String sessionAffinitySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState sessionAffinityPresence = PresenceState.ABSENT
    String getSessionAffinity() { sessionAffinityPresence == PresenceState.VALUE ? sessionAffinitySlot : null }
    @Builder.Method void sessionAffinity(String supplied) {
        if (supplied == null) { nullSessionAffinity(); return }
        sessionAffinitySlot = supplied
        sessionAffinityPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSessionAffinity() { throw new IllegalArgumentException("/Service/spec/sessionAffinity (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/sessionAffinity): field is not nullable") }
    @Builder.Method void omitSessionAffinity() { sessionAffinitySlot = null; sessionAffinityPresence = PresenceState.ABSENT }

    /** publishNotReadyAddresses indicates that any agent which deals with endpoints for this Service should disregard any indications of ready/not-ready. The primary use case for setting this field is for a StatefulSet's Headless Service to propagate SRV DNS records for its Pods for the purpose of peer discovery. The Kubernetes controllers that generate Endpoints and EndpointSlice resources for Services interpret this to mean that all endpoints are considered "ready" even if the Pods themselves are not. Agents which consume only Kubernetes generated endpoints through the Endpoints or EndpointSlice resources can safely assume this behavior. */
    @TargetField(name="publishNotReadyAddresses", operation="publishNotReadyAddresses", presence="publishNotReadyAddressesPresence", schemaPath="/Service/spec/publishNotReadyAddresses (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/publishNotReadyAddresses)", shape=FieldShape.SCALAR, valueType=Boolean, nullable=false, required=false, itemOperation="publishNotReadyAddressesItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Boolean publishNotReadyAddressesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState publishNotReadyAddressesPresence = PresenceState.ABSENT
    Boolean getPublishNotReadyAddresses() { publishNotReadyAddressesPresence == PresenceState.VALUE ? publishNotReadyAddressesSlot : null }
    @Builder.Method void publishNotReadyAddresses(Boolean supplied) {
        if (supplied == null) { nullPublishNotReadyAddresses(); return }
        publishNotReadyAddressesSlot = supplied
        publishNotReadyAddressesPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPublishNotReadyAddresses() { throw new IllegalArgumentException("/Service/spec/publishNotReadyAddresses (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ServiceSpec/properties/publishNotReadyAddresses): field is not nullable") }
    @Builder.Method void omitPublishNotReadyAddresses() { publishNotReadyAddressesSlot = null; publishNotReadyAddressesPresence = PresenceState.ABSENT }

}
