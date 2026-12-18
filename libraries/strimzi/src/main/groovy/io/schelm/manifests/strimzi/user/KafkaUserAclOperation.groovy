// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.strimzi.user

/** Exact operation tokens from the pinned Strimzi 1.3.0 KafkaUser CRD. */
enum KafkaUserAclOperation {
    Read, Write, Create, Delete, Alter, Describe, ClusterAction,
    AlterConfigs, DescribeConfigs, IdempotentWrite, All
}
