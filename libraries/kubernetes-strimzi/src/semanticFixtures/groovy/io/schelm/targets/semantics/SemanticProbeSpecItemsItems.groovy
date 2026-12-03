// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.semantics
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained semantic test fixture; its schema is in libraries/kubernetes-strimzi/src/testDefinitions/.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class SemanticProbeSpecItemsItems {
    @Field(members = 'item') List<String> elements
}
