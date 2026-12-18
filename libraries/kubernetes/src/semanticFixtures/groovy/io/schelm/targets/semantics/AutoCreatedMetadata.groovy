// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.semantics

import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.layer3.AutoCreate
import io.schelm.targets.*

/** Test fixture for allocation and explicit authoring of an owned child. */
@DSL
class AutoCreatedMetadata {
    @AutoCreate
    @TargetField(name = 'metadata', operation = 'metadata', presence = 'metadataPresence',
        schemaPath = '/fixture/metadata', shape = FieldShape.OBJECT, valueType = Child,
        nullable = false, required = false, itemOperation = 'metadataItem')
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Child metadataSlot

    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState metadataPresence = PresenceState.ABSENT

    Child getMetadata() {
        metadataPresence == PresenceState.VALUE ? metadataSlot : null
    }

    /**
     * Records explicit metadata even if the Builder body is empty.
     * @param body operations to apply to the allocated metadata
     */
    @Builder.Method
    void metadata(@DelegatesToBuilder(Child) Closure<?> body) {
        metadataSlot(body)
        metadataPresence = PresenceState.VALUE
    }
    /** Empty owned DSL child used to distinguish allocation from presence. */
    @DSL
    static class Child {
        @TargetField(name = 'name', operation = 'name', presence = 'namePresence',
            schemaPath = '/fixture/metadata/name', shape = FieldShape.SCALAR, valueType = String,
            nullable = false, required = false, itemOperation = 'nameItem')
        final String name = null
        final PresenceState namePresence = PresenceState.ABSENT
    }
}
