// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class ExecAction {
    /** Command is the command line to execute inside the container, the working directory for the command  is root ('/') in the container's filesystem. The command is simply exec'd, it is not run inside a shell, so traditional shell instructions ('|', etc) won't work. To use a shell, you need to explicitly call out to that shell. Exit status of 0 is treated as live/healthy and non-zero is unhealthy. */
    @TargetField(name="command", operation="command", presence="commandPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ExecAction/properties/command", shape=FieldShape.SCALAR_LIST, valueType=String, nullable=false, required=false, itemOperation="commandItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ExecCommand commandSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState commandPresence = PresenceState.ABSENT
    List<String> getCommand() { commandPresence == PresenceState.VALUE ? commandSlot.elements : null }
    @Builder.Method void command(@DelegatesToBuilder(ExecCommand) Closure<?> body) {
        if (body == null) { nullCommand(); return }
        commandSlot(body)
        commandPresence = PresenceState.VALUE
    }
    @Builder.Method void emptyCommand() { commandSlot = null; commandSlot({}); commandPresence = PresenceState.VALUE }
    @Builder.Method void nullCommand() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ExecAction/properties/command: field is not nullable") }
    @Builder.Method void omitCommand() { commandSlot = null; commandPresence = PresenceState.ABSENT }

}
