// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class IngressHttpRule {
    /** paths is a collection of paths that map requests to backends. */
    @TargetField(name="paths", operation="paths", presence="pathsPresence", schemaPath="/Ingress/spec/rules/*/http/paths (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressRuleValue/properties/paths)", shape=FieldShape.OBJECT_LIST, valueType=IngressPath, nullable=false, required=true, itemOperation="path")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressPaths pathsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState pathsPresence = PresenceState.ABSENT
    List<IngressPath> getPaths() { pathsPresence == PresenceState.VALUE ? pathsSlot.elements : null }
    @Builder.Method void paths(@DelegatesToBuilder(IngressPaths) Closure<?> body) {
        if (body == null) { nullPaths(); return }
        pathsSlot(body)
        pathsPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyPaths() { pathsSlot = null; pathsSlot({}); pathsPresence = PresenceState.VALUE }
    @Builder.Method void nullPaths() { throw new IllegalArgumentException("/Ingress/spec/rules/*/http/paths (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.HTTPIngressRuleValue/properties/paths): field is not nullable") }
    @Builder.Method void omitPaths() { pathsSlot = null; pathsPresence = PresenceState.ABSENT }

}
