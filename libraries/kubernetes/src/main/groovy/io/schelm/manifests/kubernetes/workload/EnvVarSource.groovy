// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class EnvVarSource {
    /** Selects a key of a secret in the pod's namespace */
    @TargetField(name="secretKeyRef", operation="secretKeyRef", presence="secretKeyRefPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector", shape=FieldShape.OBJECT, valueType=SecretKeySelector, nullable=false, required=false, itemOperation="secretKeyRefItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    SecretKeySelector secretKeyRefSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState secretKeyRefPresence = PresenceState.ABSENT
    SecretKeySelector getSecretKeyRef() { secretKeyRefPresence == PresenceState.VALUE ? secretKeyRefSlot : null }
    @Builder.Method void secretKeyRef(@DelegatesToBuilder(SecretKeySelector) Closure<?> body) {
        if (body == null) { nullSecretKeyRef(); return }
        secretKeyRefSlot(body)
        secretKeyRefPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSecretKeyRef() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/env/*/valueFrom/secretKeyRef (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.SecretKeySelector): field is not nullable") }
    @Builder.Method void omitSecretKeyRef() { secretKeyRefSlot = null; secretKeyRefPresence = PresenceState.ABSENT }

}
