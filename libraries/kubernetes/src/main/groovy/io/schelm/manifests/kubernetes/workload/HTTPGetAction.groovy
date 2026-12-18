// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class HTTPGetAction {
    /** Path to access on the HTTP server. */
    @TargetField(name="path", operation="path", presence="pathPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/path", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="pathItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String pathSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState pathPresence = PresenceState.ABSENT
    String getPath() { pathPresence == PresenceState.VALUE ? pathSlot : null }
    @Builder.Method void path(String supplied) {
        if (supplied == null) { nullPath(); return }
        pathSlot = supplied
        pathPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPath() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/path: field is not nullable") }
    @Builder.Method void omitPath() { pathSlot = null; pathPresence = PresenceState.ABSENT }

    /** Name or number of the port to access on the container. Number must be in the range 1 to 65535. Name must be an IANA_SVC_NAME. */
    @TargetField(name="port", operation="port", presence="portPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString", shape=FieldShape.SCALAR, valueType=IntOrString, nullable=false, required=true, itemOperation="portItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IntOrString portSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState portPresence = PresenceState.ABSENT
    IntOrString getPort() { portPresence == PresenceState.VALUE ? portSlot : null }
    @Builder.Method @Struct.Ignore void port(IntOrString supplied) {
        if (supplied == null) { nullPort(); return }
        portSlot = supplied; portPresence = PresenceState.VALUE
    }
    @Builder.Method @Struct.Ignore void port(Integer supplied) { if (supplied == null) { nullPort(); return }; port(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void port(Number supplied) { if (supplied == null) { nullPort(); return }; port(IntOrString.of(supplied)) }
    @Builder.Method @Struct.Ignore void port(String supplied) { if (supplied == null) { nullPort(); return }; port(IntOrString.of(supplied)) }
    @Builder.Method void nullPort() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.util.intstr.IntOrString: field is not nullable") }
    @Builder.Method void omitPort() { portSlot = null; portPresence = PresenceState.ABSENT }

    /** Scheme to use for connecting to the host. Defaults to HTTP. */
    @TargetField(name="scheme", operation="scheme", presence="schemePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/scheme", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="schemeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String schemeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState schemePresence = PresenceState.ABSENT
    String getScheme() { schemePresence == PresenceState.VALUE ? schemeSlot : null }
    @Builder.Method void scheme(String supplied) {
        if (supplied == null) { nullScheme(); return }
        schemeSlot = supplied
        schemePresence = PresenceState.VALUE
    }
    @Builder.Method void nullScheme() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/scheme: field is not nullable") }
    @Builder.Method void omitScheme() { schemeSlot = null; schemePresence = PresenceState.ABSENT }

    /** Host name to connect to, defaults to the pod IP. You probably want to set "Host" in httpHeaders instead. */
    @TargetField(name="host", operation="host", presence="hostPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/host", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="hostItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String hostSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState hostPresence = PresenceState.ABSENT
    String getHost() { hostPresence == PresenceState.VALUE ? hostSlot : null }
    @Builder.Method void host(String supplied) {
        if (supplied == null) { nullHost(); return }
        hostSlot = supplied
        hostPresence = PresenceState.VALUE
    }
    @Builder.Method void nullHost() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/host: field is not nullable") }
    @Builder.Method void omitHost() { hostSlot = null; hostPresence = PresenceState.ABSENT }

    /** Custom headers to set in the request. HTTP allows repeated headers. */
    @TargetField(name="httpHeaders", operation="httpHeaders", presence="httpHeadersPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/httpHeaders", shape=FieldShape.OBJECT_LIST, valueType=HTTPHeader, nullable=false, required=false, itemOperation="header")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    HTTPHeaders httpHeadersSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState httpHeadersPresence = PresenceState.ABSENT
    List<HTTPHeader> getHttpHeaders() { httpHeadersPresence == PresenceState.VALUE ? httpHeadersSlot.elements : null }
    @Builder.Method void httpHeaders(@DelegatesToBuilder(HTTPHeaders) Closure<?> body) {
        if (body == null) { nullHttpHeaders(); return }
        httpHeadersSlot(body)
        httpHeadersPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyHttpHeaders() { httpHeadersSlot = null; httpHeadersSlot({}); httpHeadersPresence = PresenceState.VALUE }
    @Builder.Method void nullHttpHeaders() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction/properties/httpHeaders: field is not nullable") }
    @Builder.Method void omitHttpHeaders() { httpHeadersSlot = null; httpHeadersPresence = PresenceState.ABSENT }

}
