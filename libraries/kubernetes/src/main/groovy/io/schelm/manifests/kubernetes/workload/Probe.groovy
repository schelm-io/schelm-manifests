// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained Schema; original authority and supported scope are recorded in contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class Probe {
    /** HTTPGet specifies an HTTP GET request to perform. */
    @TargetField(name="httpGet", operation="httpGet", presence="httpGetPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction", shape=FieldShape.OBJECT, valueType=HTTPGetAction, nullable=false, required=false, itemOperation="httpGetItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    HTTPGetAction httpGetSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState httpGetPresence = PresenceState.ABSENT
    HTTPGetAction getHttpGet() { httpGetPresence == PresenceState.VALUE ? httpGetSlot : null }
    @Builder.Method void httpGet(@DelegatesToBuilder(HTTPGetAction) Closure<?> body) {
        if (body == null) { nullHttpGet(); return }
        httpGetSlot(body)
        httpGetPresence = PresenceState.VALUE
    }
    @Builder.Method void nullHttpGet() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.HTTPGetAction: field is not nullable") }
    @Builder.Method void omitHttpGet() { httpGetSlot = null; httpGetPresence = PresenceState.ABSENT }

    /** TCPSocket specifies a connection to a TCP port. */
    @TargetField(name="tcpSocket", operation="tcpSocket", presence="tcpSocketPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.TCPSocketAction", shape=FieldShape.OBJECT, valueType=TCPSocketAction, nullable=false, required=false, itemOperation="tcpSocketItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    TCPSocketAction tcpSocketSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState tcpSocketPresence = PresenceState.ABSENT
    TCPSocketAction getTcpSocket() { tcpSocketPresence == PresenceState.VALUE ? tcpSocketSlot : null }
    @Builder.Method void tcpSocket(@DelegatesToBuilder(TCPSocketAction) Closure<?> body) {
        if (body == null) { nullTcpSocket(); return }
        tcpSocketSlot(body)
        tcpSocketPresence = PresenceState.VALUE
    }
    @Builder.Method void nullTcpSocket() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.TCPSocketAction: field is not nullable") }
    @Builder.Method void omitTcpSocket() { tcpSocketSlot = null; tcpSocketPresence = PresenceState.ABSENT }

    /** Exec specifies a command to execute in the container. */
    @TargetField(name="exec", operation="exec", presence="execPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ExecAction", shape=FieldShape.OBJECT, valueType=ExecAction, nullable=false, required=false, itemOperation="execItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    ExecAction execSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState execPresence = PresenceState.ABSENT
    ExecAction getExec() { execPresence == PresenceState.VALUE ? execSlot : null }
    @Builder.Method void exec(@DelegatesToBuilder(ExecAction) Closure<?> body) {
        if (body == null) { nullExec(); return }
        execSlot(body)
        execPresence = PresenceState.VALUE
    }
    @Builder.Method void nullExec() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.ExecAction: field is not nullable") }
    @Builder.Method void omitExec() { execSlot = null; execPresence = PresenceState.ABSENT }

    /** Number of seconds after the container has started before liveness probes are initiated. More info: https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle#container-probes */
    @TargetField(name="initialDelaySeconds", operation="initialDelaySeconds", presence="initialDelaySecondsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/initialDelaySeconds", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="initialDelaySecondsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer initialDelaySecondsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState initialDelaySecondsPresence = PresenceState.ABSENT
    Integer getInitialDelaySeconds() { initialDelaySecondsPresence == PresenceState.VALUE ? initialDelaySecondsSlot : null }
    @Builder.Method void initialDelaySeconds(Integer supplied) {
        if (supplied == null) { nullInitialDelaySeconds(); return }
        initialDelaySecondsSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/initialDelaySeconds")
        initialDelaySecondsPresence = PresenceState.VALUE
    }
    @Builder.Method void initialDelaySeconds(Number supplied) { if (supplied == null) { nullInitialDelaySeconds(); return }; initialDelaySeconds(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/initialDelaySeconds")) }
    @Builder.Method void nullInitialDelaySeconds() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/initialDelaySeconds: field is not nullable") }
    @Builder.Method void omitInitialDelaySeconds() { initialDelaySecondsSlot = null; initialDelaySecondsPresence = PresenceState.ABSENT }

    /** How often (in seconds) to perform the probe. Default to 10 seconds. Minimum value is 1. */
    @TargetField(name="periodSeconds", operation="periodSeconds", presence="periodSecondsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/periodSeconds", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="periodSecondsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer periodSecondsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState periodSecondsPresence = PresenceState.ABSENT
    Integer getPeriodSeconds() { periodSecondsPresence == PresenceState.VALUE ? periodSecondsSlot : null }
    @Builder.Method void periodSeconds(Integer supplied) {
        if (supplied == null) { nullPeriodSeconds(); return }
        periodSecondsSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/periodSeconds")
        periodSecondsPresence = PresenceState.VALUE
    }
    @Builder.Method void periodSeconds(Number supplied) { if (supplied == null) { nullPeriodSeconds(); return }; periodSeconds(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/periodSeconds")) }
    @Builder.Method void nullPeriodSeconds() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/periodSeconds: field is not nullable") }
    @Builder.Method void omitPeriodSeconds() { periodSecondsSlot = null; periodSecondsPresence = PresenceState.ABSENT }

    /** Number of seconds after which the probe times out. Defaults to 1 second. Minimum value is 1. More info: https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle#container-probes */
    @TargetField(name="timeoutSeconds", operation="timeoutSeconds", presence="timeoutSecondsPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/timeoutSeconds", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="timeoutSecondsItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer timeoutSecondsSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState timeoutSecondsPresence = PresenceState.ABSENT
    Integer getTimeoutSeconds() { timeoutSecondsPresence == PresenceState.VALUE ? timeoutSecondsSlot : null }
    @Builder.Method void timeoutSeconds(Integer supplied) {
        if (supplied == null) { nullTimeoutSeconds(); return }
        timeoutSecondsSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/timeoutSeconds")
        timeoutSecondsPresence = PresenceState.VALUE
    }
    @Builder.Method void timeoutSeconds(Number supplied) { if (supplied == null) { nullTimeoutSeconds(); return }; timeoutSeconds(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/timeoutSeconds")) }
    @Builder.Method void nullTimeoutSeconds() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/timeoutSeconds: field is not nullable") }
    @Builder.Method void omitTimeoutSeconds() { timeoutSecondsSlot = null; timeoutSecondsPresence = PresenceState.ABSENT }

    /** Minimum consecutive successes for the probe to be considered successful after having failed. Defaults to 1. Must be 1 for liveness and startup. Minimum value is 1. */
    @TargetField(name="successThreshold", operation="successThreshold", presence="successThresholdPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/successThreshold", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="successThresholdItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer successThresholdSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState successThresholdPresence = PresenceState.ABSENT
    Integer getSuccessThreshold() { successThresholdPresence == PresenceState.VALUE ? successThresholdSlot : null }
    @Builder.Method void successThreshold(Integer supplied) {
        if (supplied == null) { nullSuccessThreshold(); return }
        successThresholdSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/successThreshold")
        successThresholdPresence = PresenceState.VALUE
    }
    @Builder.Method void successThreshold(Number supplied) { if (supplied == null) { nullSuccessThreshold(); return }; successThreshold(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/successThreshold")) }
    @Builder.Method void nullSuccessThreshold() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/successThreshold: field is not nullable") }
    @Builder.Method void omitSuccessThreshold() { successThresholdSlot = null; successThresholdPresence = PresenceState.ABSENT }

    /** Minimum consecutive failures for the probe to be considered failed after having succeeded. Defaults to 3. Minimum value is 1. */
    @TargetField(name="failureThreshold", operation="failureThreshold", presence="failureThresholdPresence", schemaPath="kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/failureThreshold", shape=FieldShape.SCALAR, valueType=Integer, nullable=false, required=false, itemOperation="failureThresholdItem")
    @Field(FieldType.PROTECTED) @Struct.Ignore
    Integer failureThresholdSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore
    PresenceState failureThresholdPresence = PresenceState.ABSENT
    Integer getFailureThreshold() { failureThresholdPresence == PresenceState.VALUE ? failureThresholdSlot : null }
    @Builder.Method void failureThreshold(Integer supplied) {
        if (supplied == null) { nullFailureThreshold(); return }
        failureThresholdSlot = TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/failureThreshold")
        failureThresholdPresence = PresenceState.VALUE
    }
    @Builder.Method void failureThreshold(Number supplied) { if (supplied == null) { nullFailureThreshold(); return }; failureThreshold(TargetValues.int32(supplied, "kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/failureThreshold")) }
    @Builder.Method void nullFailureThreshold() { throw new IllegalArgumentException("kubernetes-v1.35.0-swagger.json#/definitions/io.k8s.api.core.v1.Probe/properties/failureThreshold: field is not nullable") }
    @Builder.Method void omitFailureThreshold() { failureThresholdSlot = null; failureThresholdPresence = PresenceState.ABSENT }

}
