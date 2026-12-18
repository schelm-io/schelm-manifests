// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class IngressBackend {
    /** service references a service as a backend. This is a mutually exclusive setting with "Resource". */
    @TargetField(name="service", operation="service", presence="servicePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressServiceBackend", shape=FieldShape.OBJECT, valueType=IngressServiceBackend, nullable=false, required=false, itemOperation="serviceItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    IngressServiceBackend serviceSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState servicePresence = PresenceState.ABSENT
    IngressServiceBackend getService() { servicePresence == PresenceState.VALUE ? serviceSlot : null }
    @Builder.Method void service(@DelegatesToBuilder(IngressServiceBackend) Closure<?> body) {
        if (body == null) { nullService(); return }
        serviceSlot(body)
        servicePresence = PresenceState.VALUE
    }
    @Builder.Method void nullService() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.IngressServiceBackend: field is not nullable") }
    @Builder.Method void omitService() { serviceSlot = null; servicePresence = PresenceState.ABSENT }

}
