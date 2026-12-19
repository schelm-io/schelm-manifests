// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class TCPSocketAction {
    /** Number or name of the port to access on the container. Number must be in the range 1 to 65535. Name must be an IANA_SVC_NAME. */
    @TargetField(name="port", operation="port", presence="portPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString", shape=FieldShape.SCALAR, valueType=IntOrString, nullable=false, required=true, itemOperation="portItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IntOrString portSlot
    PresenceState getPortPresence() { portSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    IntOrString getPort() { portSlot }
    @Builder.Method @Struct.Ignore void port(IntOrString supplied) {
        if (supplied == null) { nullPort(); return }
        portSlot = supplied
    }
    @Builder.Method @Struct.Ignore void port(Integer supplied) { if (supplied == null) { nullPort(); return }; port(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void port(Number supplied) { if (supplied == null) { nullPort(); return }; port(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void port(String supplied) { if (supplied == null) { nullPort(); return }; port(IntOrString.of(supplied)) }
    @Builder.Method void nullPort() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString: field is not nullable") }
    @Builder.Method void omitPort() { portSlot = null }

    /** Optional: Host name to connect to, defaults to the pod IP. */
    @TargetField(name="host", operation="host", presence="hostPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.TCPSocketAction/properties/host", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="hostItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String hostSlot
    PresenceState getHostPresence() { hostSlot == null ? PresenceState.ABSENT : PresenceState.VALUE }
    String getHost() { hostSlot }
    @Builder.Method void host(String supplied) {
        if (supplied == null) { nullHost(); return }
        hostSlot = supplied
    }
    @Builder.Method void nullHost() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.TCPSocketAction/properties/host: field is not nullable") }
    @Builder.Method void omitHost() { hostSlot = null }

}
