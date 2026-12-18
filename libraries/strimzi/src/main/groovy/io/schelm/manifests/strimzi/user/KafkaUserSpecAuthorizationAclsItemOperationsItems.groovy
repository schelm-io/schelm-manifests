// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user
import com.blackbuild.klum.ast.*
import com.blackbuild.klum.ast.copy.*
import io.schelm.targets.*

// Maintained selected Schema; original authority and scope: META-INF/schelm/targets/contract.json.
@DSL
@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))
class KafkaUserSpecAuthorizationAclsItemOperationsItems {
    @Field(members = "operation") List<KafkaUserAclOperation> elements
}
