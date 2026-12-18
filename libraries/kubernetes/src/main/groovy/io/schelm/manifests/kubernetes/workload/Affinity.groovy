// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class Affinity {
    /** Describes node affinity scheduling rules for the pod. */
    @TargetField(name="nodeAffinity", operation="nodeAffinity", presence="nodeAffinityPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeAffinity", shape=FieldShape.OBJECT, valueType=NodeAffinity, nullable=false, required=false, itemOperation="nodeAffinityItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    NodeAffinity nodeAffinitySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState nodeAffinityPresence = PresenceState.ABSENT
    NodeAffinity getNodeAffinity() { nodeAffinityPresence == PresenceState.VALUE ? nodeAffinitySlot : null }
    @Builder.Method void nodeAffinity(@DelegatesToBuilder(NodeAffinity) Closure<?> body) {
        if (body == null) { nullNodeAffinity(); return }
        nodeAffinitySlot(body)
        nodeAffinityPresence = PresenceState.VALUE
    }
    @Builder.Method void nullNodeAffinity() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.NodeAffinity: field is not nullable") }
    @Builder.Method void omitNodeAffinity() { nodeAffinitySlot = null; nodeAffinityPresence = PresenceState.ABSENT }

    /** Describes pod affinity scheduling rules (e.g. co-locate this pod in the same node, zone, etc. as some other pod(s)). */
    @TargetField(name="podAffinity", operation="podAffinity", presence="podAffinityPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinity", shape=FieldShape.OBJECT, valueType=PodAffinity, nullable=false, required=false, itemOperation="podAffinityItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodAffinity podAffinitySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState podAffinityPresence = PresenceState.ABSENT
    PodAffinity getPodAffinity() { podAffinityPresence == PresenceState.VALUE ? podAffinitySlot : null }
    @Builder.Method void podAffinity(@DelegatesToBuilder(PodAffinity) Closure<?> body) {
        if (body == null) { nullPodAffinity(); return }
        podAffinitySlot(body)
        podAffinityPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPodAffinity() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAffinity: field is not nullable") }
    @Builder.Method void omitPodAffinity() { podAffinitySlot = null; podAffinityPresence = PresenceState.ABSENT }

    /** Describes pod anti-affinity scheduling rules (e.g. avoid putting this pod in the same node, zone, etc. as some other pod(s)). */
    @TargetField(name="podAntiAffinity", operation="podAntiAffinity", presence="podAntiAffinityPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAntiAffinity", shape=FieldShape.OBJECT, valueType=PodAntiAffinity, nullable=false, required=false, itemOperation="podAntiAffinityItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodAntiAffinity podAntiAffinitySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState podAntiAffinityPresence = PresenceState.ABSENT
    PodAntiAffinity getPodAntiAffinity() { podAntiAffinityPresence == PresenceState.VALUE ? podAntiAffinitySlot : null }
    @Builder.Method void podAntiAffinity(@DelegatesToBuilder(PodAntiAffinity) Closure<?> body) {
        if (body == null) { nullPodAntiAffinity(); return }
        podAntiAffinitySlot(body)
        podAntiAffinityPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPodAntiAffinity() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodAntiAffinity: field is not nullable") }
    @Builder.Method void omitPodAntiAffinity() { podAntiAffinitySlot = null; podAntiAffinityPresence = PresenceState.ABSENT }

}
