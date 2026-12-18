// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class EnvVar {
    /** Name of the environment variable. May consist of any printable ASCII characters except '='. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EnvVar/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String nameSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState namePresence = PresenceState.ABSENT
    String getName() { namePresence == PresenceState.VALUE ? nameSlot : null }
    @Builder.Method void name(String supplied) {
        if (supplied == null) { nullName(); return }
        nameSlot = supplied
        namePresence = PresenceState.VALUE
    }
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EnvVar/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** Variable references $(VAR_NAME) are expanded using the previously defined environment variables in the container and any service environment variables. If a variable cannot be resolved, the reference in the input string will be unchanged. Double $$ are reduced to a single $, which allows for escaping the $(VAR_NAME) syntax: i.e. "$$(VAR_NAME)" will produce the string literal "$(VAR_NAME)". Escaped references will never be expanded, regardless of whether the variable exists or not. Defaults to "". */
    @TargetField(name="value", operation="value", presence="valuePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EnvVar/properties/value", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="valueItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String valueSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState valuePresence = PresenceState.ABSENT
    String getValue() { valuePresence == PresenceState.VALUE ? valueSlot : null }
    @Builder.Method void value(String supplied) {
        if (supplied == null) { nullValue(); return }
        valueSlot = supplied
        valuePresence = PresenceState.VALUE
    }
    @Builder.Method void nullValue() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EnvVar/properties/value: field is not nullable") }
    @Builder.Method void omitValue() { valueSlot = null; valuePresence = PresenceState.ABSENT }

    /** Source for the environment variable's value. Cannot be used if value is not empty. */
    @TargetField(name="valueFrom", operation="valueFrom", presence="valueFromPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EnvVarSource", shape=FieldShape.OBJECT, valueType=EnvVarSource, nullable=false, required=false, itemOperation="valueFromItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    EnvVarSource valueFromSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState valueFromPresence = PresenceState.ABSENT
    EnvVarSource getValueFrom() { valueFromPresence == PresenceState.VALUE ? valueFromSlot : null }
    @Builder.Method void valueFrom(@DelegatesToBuilder(EnvVarSource) Closure<?> body) {
        if (body == null) { nullValueFrom(); return }
        valueFromSlot(body)
        valueFromPresence = PresenceState.VALUE
    }
    @Builder.Method void nullValueFrom() { throw new IllegalArgumentException("/Deployment/spec/template/spec/containers/*/env/*/valueFrom (kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.EnvVarSource): field is not nullable") }
    @Builder.Method void omitValueFrom() { valueFromSlot = null; valueFromPresence = PresenceState.ABSENT }

}
