// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import spock.lang.Specification

/** Executable public-API reproduction for KlumAST Hive; no workaround in production. */
class ScalarUnionTriageSpec extends Specification {
    def 'public overloaded Builder preserves both scalar arms but FromStruct reports an external-name collision'() {
        expect:
        MinimalScalarUnion.Create.With { port 8080 }.numericPort == 8080
        MinimalScalarUnion.Create.With { port 'http' }.namedPort == 'http'
        when:
        MinimalScalarUnion.Create.FromStruct([port: value])
        then:
        def failure = thrown(Exception)
        failure.message.contains("external-name collision for 'port'")
        failure.message.contains('java.lang.Integer')
        failure.message.contains('java.lang.String')
        where:
        value << [8080, 'http']
    }
}
