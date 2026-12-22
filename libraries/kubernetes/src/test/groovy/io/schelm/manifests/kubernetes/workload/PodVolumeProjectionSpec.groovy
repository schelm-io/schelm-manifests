// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload

import spock.lang.Specification

class PodVolumeProjectionSpec extends Specification {
    def 'wire comparisons ignore map insertion order and distinguish null and scalar types'() {
        given:
        def first = [values: [[name: 'test', optional: null, mode: 0]]]
        def reordered = [values: [[mode: 0, optional: null, name: 'test']]]

        expect:
        PodVolumeProjection.firstDifference(first, reordered, '') == null
        PodVolumeProjection.firstDifference(first, [values: [[mode: 0, name: 'test']]], '') == '/values/0/optional'
        PodVolumeProjection.firstDifference(first, [values: [[mode: 0L, optional: null, name: 'test']]], '') ==
            '/values/0/mode'
    }
}
