// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KeyToPath {
    /** key is the key to project. */
    @TargetField(name="key", operation="key", presence="keyPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/key", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="keyItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String keySlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState keyPresence = PresenceState.ABSENT
    String getKey() { keyPresence == PresenceState.VALUE ? keySlot : null }
    @Builder.Method void key(String supplied) {
        if (supplied == null) { nullKey(); return }
        keySlot = supplied
        keyPresence = PresenceState.VALUE
    }
    @Builder.Method void nullKey() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/key: field is not nullable") }
    @Builder.Method void omitKey() { keySlot = null; keyPresence = PresenceState.ABSENT }

    /** path is the relative path of the file to map the key to. May not be an absolute path. May not contain the path element '..'. May not start with the string '..'. */
    @TargetField(name="path", operation="path", presence="pathPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/path", shape=FieldShape.SCALAR, valueType=String, nullable=false, required=true, itemOperation="pathItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    String pathSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState pathPresence = PresenceState.ABSENT
    String getPath() { pathPresence == PresenceState.VALUE ? pathSlot : null }
    @Builder.Method void path(String supplied) {
        if (supplied == null) { nullPath(); return }
        pathSlot = supplied
        pathPresence = PresenceState.VALUE
    }
    @Builder.Method void nullPath() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/path: field is not nullable") }
    @Builder.Method void omitPath() { pathSlot = null; pathPresence = PresenceState.ABSENT }

    /** mode is Optional: mode bits used to set permissions on this file. Must be an octal value between 0000 and 0777 or a decimal value between 0 and 511. YAML accepts both octal and decimal values, JSON requires decimal values for mode bits. If not specified, the volume defaultMode will be used. This might be in conflict with other options that affect the file mode, like fsGroup, and the result can be other mode bits set. */
    @TargetField(name="mode", operation="mode", presence="modePresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/mode", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="modeItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer modeSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState modePresence = PresenceState.ABSENT
    Integer getMode() { modePresence == PresenceState.VALUE ? modeSlot : null }
    @Builder.Method void mode(Integer supplied) {
        if (supplied == null) { nullMode(); return }
        modeSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/mode")
        modePresence = PresenceState.VALUE
    }
    @Builder.Method void mode(Number supplied) { if (supplied == null) { nullMode(); return }; mode(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/mode")) }
    @Builder.Method void nullMode() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.KeyToPath/properties/mode: field is not nullable") }
    @Builder.Method void omitMode() { modeSlot = null; modePresence = PresenceState.ABSENT }

}
