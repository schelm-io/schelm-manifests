// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.base.metadata

import com.blackbuild.klum.ast.DSL
import groovy.transform.CompileStatic
import io.schelm.targets.PresenceState
import io.schelm.targets.TargetWire
import spock.lang.Issue
import spock.lang.See
import spock.lang.Specification
import spock.lang.Tag

class ObjectMetaSpec extends Specification {
    @Tag("documentary")
    @See("https://github.com/schelm-io/schelm-manifests/blob/main/docs/authoring-style.md#author-shared-resource-metadata")
    @Issue("https://github.com/schelm-io/schelm-manifests/issues/4")
    def 'a local model authors shared metadata without inventing a resource root'() {
        expect:
        TargetWire.document(inventory().metadata) == [
            name: 'inventory', labels: [app: 'inventory'], annotations: [:]]
    }

    @CompileStatic
    private static MetadataExample inventory() {
        MetadataExample.Create.With {
            metadata {
                name 'inventory'
                label 'app', 'inventory'
                emptyAnnotations()
            }
        }
    }

    def 'absent snapshot removes old metadata values before further authoring'() {
        given:
        ObjectMeta donor = ObjectMeta.Create.With { name 'fresh'; emptyAnnotations() }

        when:
        ObjectMeta replaced = ObjectMeta.Create.With {
            name 'stale'
            label 'stale', 'value'
            annotation 'stale', 'value'
            copyFrom donor
        }
        ObjectMeta reauthored = ObjectMeta.Create.With {
            copyFrom replaced
            label 'new', 'value'
        }

        then:
        replaced.labels == null
        TargetWire.presence(replaced, 'labels') == PresenceState.ABSENT
        TargetWire.document(replaced) == [name: 'fresh', annotations: [:]]
        TargetWire.document(reauthored) == [name: 'fresh', labels: [new: 'value'], annotations: [:]]
        TargetWire.document(donor) == [name: 'fresh', annotations: [:]]
    }

    def 'omit, explicit empty and invalid null retain distinct behavior'() {
        given:
        ObjectMeta omitted = ObjectMeta.Create.With {
            namespace 'sandbox'
            labels([app: 'inventory'])
            omitNamespace()
            omitLabels()
        }
        ObjectMeta empty = ObjectMeta.Create.With { name ''; emptyLabels() }

        expect:
        TargetWire.document(omitted) == [:]
        TargetWire.presence(omitted, 'name') == PresenceState.ABSENT
        TargetWire.presence(empty, 'name') == PresenceState.VALUE
        TargetWire.document(empty) == [name: '', labels: [:]]

        when:
        ObjectMeta.Create.With { namespace(null) }

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('/ObjectMeta/namespace')
    }
}

/** A local authoring fixture with no target annotation, GVK or original schema. */
@DSL
class MetadataExample {
    ObjectMeta metadata
}
