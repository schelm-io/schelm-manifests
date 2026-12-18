// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class PodTemplateSpec {
    /** Standard object's metadata. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#metadata */
    @TargetField(name="metadata", operation="metadata", presence="metadataPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta", shape=FieldShape.OBJECT, valueType=DeploymentSpecTemplateMetadata, nullable=false, required=false, itemOperation="metadataItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    DeploymentSpecTemplateMetadata metadataSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState metadataPresence = PresenceState.ABSENT
    /** Returns a read-only copy of labels, or null when metadata or labels are absent. */
    @Builder.Query
    Map<String, String> podLabels() {
        metadataPresence == PresenceState.VALUE ? metadataSlot.getLabels() : null
    }

    DeploymentSpecTemplateMetadata getMetadata() { metadataPresence == PresenceState.VALUE ? metadataSlot : null }
    @Builder.Method void metadata(@DelegatesToBuilder(DeploymentSpecTemplateMetadata) Closure<?> body) {
        if (body == null) { nullMetadata(); return }
        metadataSlot(body)
        metadataPresence = PresenceState.VALUE
    }
    @Builder.Method void nullMetadata() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta: field is not nullable") }
    @Builder.Method void omitMetadata() { metadataSlot = null; metadataPresence = PresenceState.ABSENT }

    /** Specification of the desired behavior of the pod. More info: https://git.k8s.io/community/contributors/devel/sig-architecture/api-conventions.md#spec-and-status */
    @TargetField(name="spec", operation="spec", presence="specPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec", shape=FieldShape.OBJECT, valueType=PodSpec, nullable=false, required=false, itemOperation="specItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PodSpec specSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState specPresence = PresenceState.ABSENT
    PodSpec getSpec() { specPresence == PresenceState.VALUE ? specSlot : null }
    @Builder.Method void spec(@DelegatesToBuilder(PodSpec) Closure<?> body) {
        if (body == null) { nullSpec(); return }
        specSlot(body)
        specPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSpec() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.PodSpec: field is not nullable") }
    @Builder.Method void omitSpec() { specSlot = null; specPresence = PresenceState.ABSENT }

}
