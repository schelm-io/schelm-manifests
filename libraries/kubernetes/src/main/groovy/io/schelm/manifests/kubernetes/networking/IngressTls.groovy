// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class IngressTls {
    /** hosts is a list of hosts included in the TLS certificate. The values in this list must match the name/s used in the tlsSecret. Defaults to the wildcard host setting for the loadbalancer controller fulfilling this Ingress, if left unspecified. */
    @TargetField(name="hosts", operation="hosts", presence="hostsPresence", schemaPath="/Ingress/spec/tls/*/hosts (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressTLS/properties/hosts)", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="host")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressTlsHosts hostsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState hostsPresence = PresenceState.ABSENT
    List<String> getHosts() { hostsPresence == PresenceState.VALUE ? hostsSlot.elements : null }
    @Builder.Method void hosts(@DelegatesToBuilder(IngressTlsHosts) Closure<?> body) {
        if (body == null) { nullHosts(); return }
        hostsSlot(body)
        hostsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyHosts() { hostsSlot = null; hostsSlot({}); hostsPresence = PresenceState.VALUE }
    @Builder.Method void nullHosts() { throw new IllegalArgumentException("/Ingress/spec/tls/*/hosts (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressTLS/properties/hosts): field is not nullable") }
    @Builder.Method void omitHosts() { hostsSlot = null; hostsPresence = PresenceState.ABSENT }

    /** secretName is the name of the secret used to terminate TLS traffic on port 443. Field is left optional to allow TLS routing based on SNI hostname alone. If the SNI host in a listener conflicts with the "Host" header field used by an IngressRule, the SNI host is used for termination and value of the "Host" header is used for routing. */
    @TargetField(name="secretName", operation="secretName", presence="secretNamePresence", schemaPath="/Ingress/spec/tls/*/secretName (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressTLS/properties/secretName)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="secretNameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String secretNameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState secretNamePresence = PresenceState.ABSENT
    String getSecretName() { secretNamePresence == PresenceState.VALUE ? secretNameSlot : null }
    @Builder.Method void secretName(String supplied) {
        if (supplied == null) { nullSecretName(); return }
        secretNameSlot = supplied
        secretNamePresence = PresenceState.VALUE
    }
    @Builder.Method void nullSecretName() { throw new IllegalArgumentException("/Ingress/spec/tls/*/secretName (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressTLS/properties/secretName): field is not nullable") }
    @Builder.Method void omitSecretName() { secretNameSlot = null; secretNamePresence = PresenceState.ABSENT }

}
