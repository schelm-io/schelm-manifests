// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class IngressPath {
    /** path is matched against the path of an incoming request. Currently it can contain characters disallowed from the conventional "path" part of a URL as defined by RFC 3986. Paths must begin with a '/' and must be present when using PathType with value "Exact" or "Prefix". */
    @TargetField(name="path", operation="path", presence="pathPresence", schemaPath="/Ingress/spec/rules/*/http/paths/*/path (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressPath/properties/path)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="pathItem")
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
    @Builder.Method void nullPath() { throw new IllegalArgumentException("/Ingress/spec/rules/*/http/paths/*/path (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressPath/properties/path): field is not nullable") }
    @Builder.Method void omitPath() { pathSlot = null; pathPresence = PresenceState.ABSENT }

    /** pathType determines the interpretation of the path matching. PathType can be one of the following values: * Exact: Matches the URL path exactly. * Prefix: Matches based on a URL path prefix split by '/'. Matching is   done on a path element by element basis. A path element refers is the   list of labels in the path split by the '/' separator. A request is a   match for path p if every p is an element-wise prefix of p of the   request path. Note that if the last element of the path is a substring   of the last element in request path, it is not a match (e.g. /foo/bar   matches /foo/bar/baz, but does not match /foo/barbaz). * ImplementationSpecific: Interpretation of the Path matching is up to   the IngressClass. Implementations can treat this as a separate PathType   or treat it identically to Prefix or Exact path types. Implementations are required to support all path types. */
    @TargetField(name="pathType", operation="pathType", presence="pathTypePresence", schemaPath="/Ingress/spec/rules/*/http/paths/*/pathType (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressPath/properties/pathType)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="pathTypeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String pathTypeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState pathTypePresence = PresenceState.ABSENT
    String getPathType() { pathTypePresence == PresenceState.VALUE ? pathTypeSlot : null }
    @Builder.Method void pathType(String supplied) {
        if (supplied == null) { nullPathType(); return }
        pathTypeSlot = supplied
        pathTypePresence = PresenceState.VALUE
    }
    @Builder.Method void nullPathType() { throw new IllegalArgumentException("/Ingress/spec/rules/*/http/paths/*/pathType (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressPath/properties/pathType): field is not nullable") }
    @Builder.Method void omitPathType() { pathTypeSlot = null; pathTypePresence = PresenceState.ABSENT }

    /** backend defines the referenced service endpoint to which the traffic will be forwarded to. */
    @TargetField(name="backend", operation="backend", presence="backendPresence", schemaPath="/Ingress/spec/rules/*/http/paths/*/backend (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressBackend)", shape=FieldShape.OBJECT, valueType=IngressBackend, nullable=false, required=true, itemOperation="backendItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressBackend backendSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState backendPresence = PresenceState.ABSENT
    IngressBackend getBackend() { backendPresence == PresenceState.VALUE ? backendSlot : null }
    @Builder.Method void backend(@DelegatesToBuilder(IngressBackend) Closure<?> body) {
        if (body == null) { nullBackend(); return }
        backendSlot(body)
        backendPresence = PresenceState.VALUE
    }
    @Builder.Method void nullBackend() { throw new IllegalArgumentException("/Ingress/spec/rules/*/http/paths/*/backend (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressBackend): field is not nullable") }
    @Builder.Method void omitBackend() { backendSlot = null; backendPresence = PresenceState.ABSENT }

}
