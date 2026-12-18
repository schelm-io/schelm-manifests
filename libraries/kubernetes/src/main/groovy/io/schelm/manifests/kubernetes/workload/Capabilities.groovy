// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class Capabilities {
    /** Added capabilities */
    @TargetField(name="add", operation="add", presence="addPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Capabilities/properties/add", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="addItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    CapabilitiesAddItems addSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState addPresence = PresenceState.ABSENT
    List<String> getAdd() { addPresence == PresenceState.VALUE ? addSlot.elements : null }
    @Builder.Method void add(@DelegatesToBuilder(CapabilitiesAddItems) Closure<?> body) {
        if (body == null) { nullAdd(); return }
        addSlot(body)
        addPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyAdd() { addSlot = null; addSlot({}); addPresence = PresenceState.VALUE }
    @Builder.Method void nullAdd() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Capabilities/properties/add: field is not nullable") }
    @Builder.Method void omitAdd() { addSlot = null; addPresence = PresenceState.ABSENT }

    /** Removed capabilities */
    @TargetField(name="drop", operation="drop", presence="dropPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Capabilities/properties/drop", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="dropItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    CapabilitiesDropItems dropSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState dropPresence = PresenceState.ABSENT
    List<String> getDrop() { dropPresence == PresenceState.VALUE ? dropSlot.elements : null }
    @Builder.Method void drop(@DelegatesToBuilder(CapabilitiesDropItems) Closure<?> body) {
        if (body == null) { nullDrop(); return }
        dropSlot(body)
        dropPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyDrop() { dropSlot = null; dropSlot({}); dropPresence = PresenceState.VALUE }
    @Builder.Method void nullDrop() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Capabilities/properties/drop: field is not nullable") }
    @Builder.Method void omitDrop() { dropSlot = null; dropPresence = PresenceState.ABSENT }

}
