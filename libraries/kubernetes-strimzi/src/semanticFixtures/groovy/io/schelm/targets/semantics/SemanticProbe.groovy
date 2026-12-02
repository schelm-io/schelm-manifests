// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.semantics
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained semantic test fixture; its schema is in libraries/kubernetes-strimzi/src/testDefinitions/.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
@TargetResource(scope=TargetResource.Scope.NAMESPACED, apiVersion="research.schelm.test/v1", kind="SemanticProbe", schemaSha256="4a68b69a8d8271a2246f40f5cba1ee4a3fdb2e940f840ac14d6889f4e58f68c1")
class SemanticProbe {
    /**  */
    @TargetField(name="apiVersion", operation="apiVersion", presence="apiVersionPresence", schemaPath="/SemanticProbe/apiVersion (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/apiVersion)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String apiVersionSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState apiVersionPresence = PresenceState.ABSENT
    String getApiVersion() { apiVersionPresence == PresenceState.VALUE ? apiVersionSlot : null }
    @Builder.Method void apiVersion(String supplied) {
        if (supplied == null) { nullApiVersion(); return }
        apiVersionSlot = supplied
        apiVersionPresence = PresenceState.VALUE
    }
    @Builder.Method void nullApiVersion() { throw new IllegalArgumentException("/SemanticProbe/apiVersion (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/apiVersion): field is not nullable") }
    @Builder.Method void omitApiVersion() { apiVersionSlot = null; apiVersionPresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="kind", operation="kind", presence="kindPresence", schemaPath="/SemanticProbe/kind (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/kind)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String kindSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState kindPresence = PresenceState.ABSENT
    String getKind() { kindPresence == PresenceState.VALUE ? kindSlot : null }
    @Builder.Method void kind(String supplied) {
        if (supplied == null) { nullKind(); return }
        kindSlot = supplied
        kindPresence = PresenceState.VALUE
    }
    @Builder.Method void nullKind() { throw new IllegalArgumentException("/SemanticProbe/kind (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/kind): field is not nullable") }
    @Builder.Method void omitKind() { kindSlot = null; kindPresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="spec", operation="spec", presence="specPresence", schemaPath="/SemanticProbe/spec (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec)", shape=FieldShape.OBJECT, valueType=SemanticProbeSpec, nullable=false, required=true, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    SemanticProbeSpec specSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState specPresence = PresenceState.ABSENT
    SemanticProbeSpec getSpec() { specPresence == PresenceState.VALUE ? specSlot : null }
    @Builder.Method void spec(@DelegatesToBuilder(SemanticProbeSpec) Closure<?> body) {
        if (body == null) { nullSpec(); return }
        specSlot(body)
        specPresence = PresenceState.VALUE
    }
    @Builder.Method void nullSpec() { throw new IllegalArgumentException("/SemanticProbe/spec (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/spec): field is not nullable") }
    @Builder.Method void omitSpec() { specSlot = null; specPresence = PresenceState.ABSENT }

    /**  */
    @TargetField(name="emptySpec", operation="emptySpec", presence="emptySpecPresence", schemaPath="/SemanticProbe/emptySpec (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/emptySpec)", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="item")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String emptySpecSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState emptySpecPresence = PresenceState.ABSENT
    String getEmptySpec() { emptySpecPresence == PresenceState.VALUE ? emptySpecSlot : null }
    @Builder.Method void emptySpec(String supplied) {
        if (supplied == null) { nullEmptySpec(); return }
        emptySpecSlot = supplied
        emptySpecPresence = PresenceState.VALUE
    }
    @Builder.Method void nullEmptySpec() { throw new IllegalArgumentException("/SemanticProbe/emptySpec (semantic-probe.yml#/spec/versions/0/schema/openAPIV3Schema/properties/emptySpec): field is not nullable") }
    @Builder.Method void omitEmptySpec() { emptySpecSlot = null; emptySpecPresence = PresenceState.ABSENT }

}
