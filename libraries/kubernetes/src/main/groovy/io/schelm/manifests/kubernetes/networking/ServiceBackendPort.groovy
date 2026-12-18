// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.networking
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.

@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ServiceBackendPort {
    /** name is the name of the port on the Service. This is a mutually exclusive setting with "Number". */
    @TargetField(name="name", operation="name", presence="namePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort/properties/name", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=false, itemOperation="nameItem")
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
    @Builder.Method void nullName() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort/properties/name: field is not nullable") }
    @Builder.Method void omitName() { nameSlot = null; namePresence = PresenceState.ABSENT }

    /** number is the numerical port number (e.g. 80) on the Service. This is a mutually exclusive setting with "Name". */
    @TargetField(name="number", operation="number", presence="numberPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort/properties/number", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="numberItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer numberSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState numberPresence = PresenceState.ABSENT
    Integer getNumber() { numberPresence == PresenceState.VALUE ? numberSlot : null }
    @Builder.Method void number(Integer supplied) {
        if (supplied == null) { nullNumber(); return }
        numberSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort/properties/number")
        numberPresence = PresenceState.VALUE
    }
    @Builder.Method void number(Number supplied) { if (supplied == null) { nullNumber(); return }; number(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort/properties/number")) }
    @Builder.Method void nullNumber() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.networking.v1.ServiceBackendPort/properties/number: field is not nullable") }
    @Builder.Method void omitNumber() { numberSlot = null; numberPresence = PresenceState.ABSENT }

}
