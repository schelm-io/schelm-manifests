// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.semantics
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained semantic test fixture; its schema is in libraries/kubernetes-strimzi/src/testDefinitions/.
enum SemanticProbeSpecMode {
    @Struct.Name("fast-mode") V0,
    @Struct.Name("safe") V1
}
