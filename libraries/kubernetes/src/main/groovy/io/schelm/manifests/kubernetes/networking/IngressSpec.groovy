// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class IngressSpec {
    /** ingressClassName is the name of an IngressClass cluster resource. Ingress controller implementations use this field to know whether they should be serving this Ingress resource, by a transitive connection (controller -> IngressClass -> Ingress resource). Although the `kubernetes.io/ingress.class` annotation (simple constant name) was never formally defined, it was widely supported by Ingress controllers to create a direct binding between Ingress controller and Ingress resources. Newly created Ingress resources should prefer using the field. However, even though the annotation is officially deprecated, for backwards compatibility reasons, ingress controllers should still honor that annotation if present. */
    @TargetField(name="ingressClassName", operation="ingressClassName", presence="ingressClassNamePresence", schemaPath="/Ingress/spec/ingressClassName (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec/properties/ingressClassName)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="ingressClassNameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String ingressClassNameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState ingressClassNamePresence = PresenceState.ABSENT
    String getIngressClassName() { ingressClassNamePresence == PresenceState.VALUE ? ingressClassNameSlot : null }
    @Builder.Method void ingressClassName(String supplied) {
        if (supplied == null) { nullIngressClassName(); return }
        ingressClassNameSlot = supplied
        ingressClassNamePresence = PresenceState.VALUE
    }
    @Builder.Method void nullIngressClassName() { throw new IllegalArgumentException("/Ingress/spec/ingressClassName (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec/properties/ingressClassName): field is not nullable") }
    @Builder.Method void omitIngressClassName() { ingressClassNameSlot = null; ingressClassNamePresence = PresenceState.ABSENT }

    /** rules is a list of host rules used to configure the Ingress. If unspecified, or no rule matches, all traffic is sent to the default backend. */
    @TargetField(name="rules", operation="rules", presence="rulesPresence", schemaPath="/Ingress/spec/rules (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec/properties/rules)", shape=FieldShape.OBJECT_LIST, valueType=IngressRule, nullable=false, required=false, itemOperation="rule")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressRules rulesSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState rulesPresence = PresenceState.ABSENT
    List<IngressRule> getRules() { rulesPresence == PresenceState.VALUE ? rulesSlot.elements : null }
    @Builder.Method void rules(@DelegatesToBuilder(IngressRules) Closure<?> body) {
        if (body == null) { nullRules(); return }
        rulesSlot(body)
        rulesPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyRules() { rulesSlot = null; rulesSlot({}); rulesPresence = PresenceState.VALUE }
    @Builder.Method void nullRules() { throw new IllegalArgumentException("/Ingress/spec/rules (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec/properties/rules): field is not nullable") }
    @Builder.Method void omitRules() { rulesSlot = null; rulesPresence = PresenceState.ABSENT }

    /** tls represents the TLS configuration. Currently the Ingress only supports a single TLS port, 443. If multiple members of this list specify different hosts, they will be multiplexed on the same port according to the hostname specified through the SNI TLS extension, if the ingress controller fulfilling the ingress supports SNI. */
    @TargetField(name="tls", operation="tls", presence="tlsPresence", schemaPath="/Ingress/spec/tls (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec/properties/tls)", shape=FieldShape.OBJECT_LIST, valueType=IngressTls, nullable=false, required=false, itemOperation="entry")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressTlsEntries tlsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState tlsPresence = PresenceState.ABSENT
    List<IngressTls> getTls() { tlsPresence == PresenceState.VALUE ? tlsSlot.elements : null }
    @Builder.Method void tls(@DelegatesToBuilder(IngressTlsEntries) Closure<?> body) {
        if (body == null) { nullTls(); return }
        tlsSlot(body)
        tlsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyTls() { tlsSlot = null; tlsSlot({}); tlsPresence = PresenceState.VALUE }
    @Builder.Method void nullTls() { throw new IllegalArgumentException("/Ingress/spec/tls (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressSpec/properties/tls): field is not nullable") }
    @Builder.Method void omitTls() { tlsSlot = null; tlsPresence = PresenceState.ABSENT }

    /** defaultBackend is the backend that should handle requests that don't match any rule. If Rules are not specified, DefaultBackend must be specified. If DefaultBackend is not set, the handling of requests that do not match any of the rules will be up to the Ingress controller. */
    @TargetField(name="defaultBackend", operation="defaultBackend", presence="defaultBackendPresence", schemaPath="/Ingress/spec/defaultBackend (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressBackend)", shape=FieldShape.OBJECT, valueType=IngressBackend, nullable=false, required=false, itemOperation="defaultBackendItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressBackend defaultBackendSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState defaultBackendPresence = PresenceState.ABSENT
    IngressBackend getDefaultBackend() { defaultBackendPresence == PresenceState.VALUE ? defaultBackendSlot : null }
    @Builder.Method void defaultBackend(@DelegatesToBuilder(IngressBackend) Closure<?> body) {
        if (body == null) { nullDefaultBackend(); return }
        defaultBackendSlot(body)
        defaultBackendPresence = PresenceState.VALUE
    }
    @Builder.Method void nullDefaultBackend() { throw new IllegalArgumentException("/Ingress/spec/defaultBackend (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressBackend): field is not nullable") }
    @Builder.Method void omitDefaultBackend() { defaultBackendSlot = null; defaultBackendPresence = PresenceState.ABSENT }

}
