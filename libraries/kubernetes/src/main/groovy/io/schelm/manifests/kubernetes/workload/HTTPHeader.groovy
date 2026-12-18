// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class HTTPHeader {
    /** The header field name. This will be canonicalized upon output, so case-variant names will be understood as the same header. */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPHeader/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPHeader/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** The header field value */
    @TargetField(name="value", operation="value", presence="valuePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPHeader/properties/value", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="valueItem")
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
    @Builder.Method void nullValue() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPHeader/properties/value: field is not nullable") }
    @Builder.Method void omitValue() { valueSlot = null; valuePresence = PresenceState.ABSENT }

}
