// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import io.schelm.artifact.*
import io.schelm.renderexec.ContributionContent
import io.schelm.renderexec.ContributionLedger
import io.schelm.renderplan.InputRoot
import io.schelm.renderplan.SourceIdentity
import io.schelm.targets.yaml.KubernetesDuplicateCheck
import io.schelm.targets.yaml.YamlBundle
import org.yaml.snakeyaml.Yaml
import spock.lang.Specification
import spock.lang.TempDir
import spock.lang.Unroll

import java.nio.file.Files
import java.nio.file.Path

import static io.schelm.artifact.ArtifactFinalizer.Assignment.*
import static io.schelm.artifact.ArtifactChecks.Status.*

class ArtifactChecksSpec extends Specification {
    @TempDir Path checkout
    static final Path ROOT = Path.of(System.getProperty('targets.root'))
    static final YamlBundle BUNDLE = new YamlBundle()
    static final KubernetesDuplicateCheck CHECK = new KubernetesDuplicateCheck()
    static final def CONTEXT = KubernetesDuplicateCheck.Inputs.maintainedTargets('test')

    static ContributionLedger literals(List<String> contents) {
        new ContributionLedger(contents.withIndex().collect { String content, int i ->
            new ContributionLedger.Contribution(new ContributionContent(content, 'application/yaml'),
                new ContributionLedger.Origin(new SourceIdentity(new InputRoot('literals', Path.of('/tmp')),
                    "literal-${i}.yaml", URI.create("file:/literal-${i}.yaml")), 'literal-yaml', i, 0, 'Literal', 0))
        }, java.util.List.of())
    }
    static String resource(String name, String namespace = 'test', String kind = 'Deployment', String version = 'apps/v1') {
        "apiVersion: $version\nkind: $kind\nmetadata:\n  name: $name\n" +
            (namespace == null ? '' : "  namespace: $namespace\n")
    }
    static ArtifactSnapshot standalone(ContributionLedger ledger) {
        new ArtifactFinalizer().finish(ledger, (0..<ledger.contributions().size()).collect { single(it, "out/${it}.yaml") })
    }
    static ArtifactChecks.Report check(ArtifactSnapshot snapshot, KubernetesDuplicateCheck.Inputs inputs = CONTEXT) {
        ArtifactChecks.check(snapshot, [new ArtifactChecks.Request(CHECK, inputs)])
    }
    static List parsed(String text) { new Yaml().loadAll(text).toList() }

    @Unroll
    def 'Java host finalizes and checks #count Topics individually and in an explicit bundle'() {
        given:
        Files.copy(ROOT.resolve('integration/examples/10-resources.render.groovy'), checkout.resolve('10-resources.render.groovy'))
        def source = KubernetesRenderHostSpec.model(count)
        def before = KubernetesRenderHostSpec.model(count)
        def ledger = KubernetesRenderHost.render(checkout, source)
        def contributionsBefore = List.copyOf(ledger.contributions())
        def order = (0..<ledger.contributions().size()).toList()

        when:
        def singles = standalone(ledger)
        def assignments = [bundle('all.yaml', order, BUNDLE)]
        def grouped = KubernetesRenderHost.finalizeArtifacts(ledger, assignments, CONTEXT)

        then:
        source == before
        ledger.contributions() == contributionsBefore
        singles.artifacts()*.content() == ledger.contributions()*.output()*.content()
        grouped.artifacts()[0].origins() == ledger.contributions()*.origin()
        parsed(grouped.artifacts()[0].content()) == ledger.contributions().collect { parsed(it.output().content())[0] }
        grouped == new ArtifactFinalizer().finish(ledger, assignments)
        check(singles).passed()
        check(grouped).passed()
        grouped.artifacts()[0].originSpans().size() == count + 1

        and: 'caller-owned content is checked again without rendering or target instances'
        def postprocessed = new ArtifactSnapshot(singles.artifacts().collect {
            new Artifact(it.path(), it.mediaType(), it.content().replace('name: "orders"', 'name: "ops-orders"'), it.origins())
        }, java.util.List.of())
        postprocessed.artifacts()[0].content() != singles.artifacts()[0].content()
        check(postprocessed).passed()
        // Checking still works after the authored input disappears.
        Files.delete(checkout.resolve('10-resources.render.groovy'))
        check(grouped).passed()

        where:
        count << [0, 1, 5]
    }

    def 'bundle and independent artifact on the same path still conflict with every member origin'() {
        given:
        def ledger = literals([resource('a'), resource('b'), resource('c')])
        def result = null
        when:
        result = new ArtifactFinalizer().finish(ledger, [bundle('a/../all.yaml', [0, 1], BUNDLE), single(2, 'ALL.yaml')])
        then:
        def failure = thrown(ArtifactChecks.CheckFailure)
        result == null
        failure.report().findings()[0].locations()*.origins().flatten() == ledger.contributions()*.origin()
    }

    def 'bundling preserves multi-doc streams, marker styles, nested values and output comments'() {
        given:
        String first = '# before\n--- # first\n' + resource('a') + 'spec:\n  config: {nested: [0, false, null, {text: "---"}]} # inline\n... # end\n# after\n'
        String second = '# member two\n' + resource('b') + 'spec:\n  message: |\n    one\n    ---\n---\n' + resource('c')
        def ledger = literals([first, second])

        when:
        def snapshot = new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0, 1], BUNDLE)])
        String output = snapshot.artifacts()[0].content()
        then:
        output.contains(first)
        output.contains(second)
        parsed(output) == parsed(first) + parsed(second)
        parsed(output).size() == 3
        check(snapshot).passed()
        ledger.contributions()*.output()*.content() == [first, second]
        snapshot.artifacts()[0].origins() == ledger.contributions()*.origin()
    }

    def 'member order is explicit and no-newline ordinary scalars are safe'() {
        given:
        def ledger = literals(['a: 1', 'b: false\r\n'])
        when:
        def snapshot = new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [1, 0], BUNDLE)])
        then:
        snapshot.artifacts()[0].content() == '---\nb: false\r\n---\na: 1\n'
        parsed(snapshot.artifacts()[0].content()) == [[b: false], [a: 1]]
        snapshot.artifacts()[0].origins() == [ledger.contributions()[1].origin(), ledger.contributions()[0].origin()]
    }

    @Unroll
    def 'unsupported bundle member #label fails with original cause and all real origins'() {
        given:
        def ledger = literals([resource('good'), text])
        when:
        new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0, 1], BUNDLE)])
        then:
        def failure = thrown(ArtifactFinalizer.FinalizationFailure)
        failure.cause != null
        failure.origins() == ledger.contributions()*.origin()
        failureChain(failure.cause).any { it.message?.contains(message) }
        where:
        label                   | text                              | message
        'empty'                 | ''                                | 'no documents'
        'comments only'          | '# comment\n'                     | 'no documents'
        'malformed'              | 'a: [\n'                          | 'YAML document'
        'duplicate keys'         | 'a: 1\na: 2\n'                    | 'duplicate key'
        'directive'              | '%YAML 1.1\n---\na: 1\n'          | 'directives'
        'alias'                  | 'a: &x value\nb: *x\n'             | 'aliases'
        'custom tag'             | 'a: !unregistered value\n'         | 'tags'
        'newline changes value'  | 'a: |\n  no-final-newline'          | 'values change'
    }

    def 'standalone is an exact pass-through even for unsupported YAML or marker policies'() {
        given:
        String text = '%YAML 1.1\n---\n# retained\na: |\n  no-final-newline'
        def ledger = literals([text])
        expect:
        standalone(ledger).artifacts()[0].content() == text
    }

    def 'bundle rejects a non-YAML media type and repeated membership'() {
        given:
        def original = literals([resource('a')]).contributions()[0]
        def ledger = new ContributionLedger([new ContributionLedger.Contribution(new ContributionContent('plain', 'text/plain'), original.origin())], java.util.List.of())
        when:
        new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0], BUNDLE)])
        then:
        def failure = thrown(ArtifactFinalizer.FinalizationFailure)
        failureChain(failure.cause).any { it.message?.contains('application/yaml') }
        when:
        new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0, 0], BUNDLE)])
        then:
        thrown(ArtifactFinalizer.FinalizationFailure)
    }

    @Unroll
    def 'checker finds typed plus literal duplicate #kind across final files and inside bundles'() {
        given:
        Files.copy(ROOT.resolve('integration/examples/10-resources.render.groovy'), checkout.resolve('10-resources.render.groovy'))
        def typed = KubernetesRenderHost.render(checkout, KubernetesRenderHostSpec.model(1))
        def literal = literals([resource(name, 'test', kind, version)]).contributions()[0]
        def ledger = new ContributionLedger(typed.contributions() + [literal], java.util.List.of())
        def finalizer = new ArtifactFinalizer()
        def snapshot = bundled ? finalizer.finish(ledger, [bundle('all.yaml', [0, 1, 2], BUNDLE)]) : standalone(ledger)
        def before = snapshot.artifacts()*.content()

        when:
        def report = check(snapshot)

        then:
        !report.passed()
        report.findings()*.code() == ['DUPLICATE_RESOURCE']
        def locations = report.findings()[0].locations()
        locations*.artifactPosition() == (bundled ? [0, 0] : [typedPosition, 2])
        locations*.documentPosition() == (bundled ? [typedPosition, 2] : [0, 0])
        locations*.origins() == [[typed.contributions()[typedPosition].origin()], [literal.origin()]]
        snapshot.artifacts()*.content() == before
        when:
        report.requireValid()
        then:
        thrown(ArtifactChecks.CheckFailure)
        where:
        kind         | version                | name       | typedPosition | bundled
        'Deployment' | 'apps/v1'              | 'orders'   | 0             | false
        'Deployment' | 'apps/v1'              | 'orders'   | 0             | true
        'KafkaTopic' | 'kafka.strimzi.io/v1'  | 'orders-0' | 1             | false
        'KafkaTopic' | 'kafka.strimzi.io/v1'  | 'orders-0' | 1             | true
    }

    def 'a postprocessed independently constructed stream reports all duplicates across versions and preserves Unicode provenance'() {
        given:
        def ledger = literals(['# 😀 unicode\n' + resource('a'), resource('a', 'test', 'Deployment', 'apps/v1beta1') + '---\n' + resource('a')])
        def grouped = new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0, 1], BUNDLE)])
        def report = check(grouped)
        expect:
        report.findings()*.code() == ['DUPLICATE_RESOURCE']
        report.findings()[0].locations()*.documentPosition() == [0, 1, 2]
        report.findings()[0].locations()*.origins() == [[ledger.contributions()[0].origin()], [ledger.contributions()[1].origin()], [ledger.contributions()[1].origin()]]

        when:
        def caller = new ArtifactSnapshot([new Artifact('ops.yaml', 'application/yaml', grouped.artifacts()[0].content(), grouped.artifacts()[0].origins())], java.util.List.of())
        def callerReport = check(caller)
        then:
        callerReport.findings()*.code() == ['DUPLICATE_RESOURCE']
        callerReport.findings()[0].locations()*.origins().every { it == ledger.contributions()*.origin() }
    }

    def 'Operations postprocessing can introduce conflicts that the same checker rejects without rendering'() {
        given:
        Files.copy(ROOT.resolve('integration/examples/10-resources.render.groovy'), checkout.resolve('10-resources.render.groovy'))
        def engine = standalone(KubernetesRenderHost.render(checkout, KubernetesRenderHostSpec.model(5)))
        assert check(engine).passed()
        Files.delete(checkout.resolve('10-resources.render.groovy'))
        def changed = new ArtifactSnapshot(engine.artifacts().collect { artifact ->
            new Artifact(artifact.path(), artifact.mediaType(),
                artifact.content().replaceAll('name: "orders-[0-4]"', 'name: "same-topic"'), artifact.origins())
        }, java.util.List.of())
        when:
        def report = check(changed)
        then:
        !report.passed()
        report.findings()*.code() == ['DUPLICATE_RESOURCE']
        report.findings()[0].locations()*.artifactPosition() == [1, 2, 3, 4, 5]
        report.findings()[0].locations()*.origins() == engine.artifacts().drop(1)*.origins()
        engine.artifacts().drop(1).every { !it.content().contains('same-topic') }
        when:
        KubernetesRenderHost.finalizeArtifacts(literals([resource('a'), resource('a')]),
            [single(0, 'a.yaml'), single(1, 'b.yaml')], CONTEXT)
        then:
        thrown(ArtifactChecks.CheckFailure)
    }

    @Unroll
    def 'date-shaped name #name is a string identity across quoted literals with bundle=#bundled'() {
        given:
        def ledger = literals([resource(name), resource('"' + name + '"')])
        def snapshot = bundled ? new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0, 1], BUNDLE)]) : standalone(ledger)
        when:
        def report = check(snapshot)
        then:
        report.findings()*.code() == ['DUPLICATE_RESOURCE']
        report.findings()[0].locations()*.origins() == ledger.contributions().collect { [it.origin()] }
        report.findings()[0].locations()*.documentPosition() == (bundled ? [0, 1] : [0, 0])
        where:
        [name, bundled] << [['2026-11-25', '2026-02-31'], [false, true]].combinations()
    }

    @Unroll
    def 'empty namespace uses explicit context for #kind with bundle=#bundled'() {
        given:
        def ledger = literals([resource('same', '""', kind, version), resource('same', explicitNamespace, kind, version)])
        def snapshot = bundled ? new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0, 1], BUNDLE)]) : standalone(ledger)
        when:
        def report = check(snapshot, inputs)
        then:
        report.findings()*.code() == ['DUPLICATE_RESOURCE']
        report.findings()[0].locations()*.origins() == ledger.contributions().collect { [it.origin()] }
        snapshot.artifacts().every { it.content().contains('namespace: ""') || !bundled }
        where:
        kind         | version  | explicitNamespace | inputs | bundled
        'Deployment' | 'apps/v1' | 'test' | CONTEXT | false
        'Deployment' | 'apps/v1' | 'test' | CONTEXT | true
        'Deployment' | 'apps/v1' | null   | CONTEXT | false
        'Node'       | 'v1'      | null   | clusterInputs() | false
        'Node'       | 'v1'      | '""'   | clusterInputs() | true
    }

    def 'empty namespace still requires a caller default for namespaced resources'() {
        given:
        def snapshot = standalone(literals([resource('same', '""')]))
        expect:
        check(snapshot, KubernetesDuplicateCheck.Inputs.maintainedTargets(null)).findings()*.code() == ['MISSING_NAMESPACE']
        check(snapshot, KubernetesDuplicateCheck.Inputs.maintainedTargets('')).findings()*.code() == ['MISSING_NAMESPACE']
        check(standalone(literals([resource('same', '""'), resource('same', 'other')]))).passed()
    }

    @Unroll
    def 'malformed namespace #namespace remains rejected for #kind'() {
        given:
        def snapshot = standalone(literals([resource('same', namespace, kind, version)]))
        expect:
        check(snapshot, inputs).findings()*.code() == ['INVALID_NAMESPACE']
        where:
        [namespace, kind, version, inputs] << [
            ['null', '42', 'false', '[]', '{}', '" "'],
            [['Deployment', 'apps/v1', CONTEXT], ['Node', 'v1', clusterInputs()]]
        ].combinations().collect { namespace, type -> [namespace] + type }
    }

    static KubernetesDuplicateCheck.Inputs clusterInputs() {
        new KubernetesDuplicateCheck.Inputs([(new KubernetesDuplicateCheck.GroupKind('', 'Node')): KubernetesDuplicateCheck.Scope.CLUSTER], null)
    }

    @Unroll
    def 'YAML media type #mediaType is accepted consistently by bundle and independent checker'() {
        given:
        def original = literals([resource('a')]).contributions()[0]
        def ledger = new ContributionLedger([new ContributionLedger.Contribution(
            new ContributionContent(original.output().content(), mediaType), original.origin())], java.util.List.of())
        when:
        def single = standalone(ledger)
        def grouped = new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0], BUNDLE)])
        then:
        check(single).passed()
        check(grouped).passed()
        single.artifacts()[0].mediaType() == mediaType
        single.artifacts()[0].content() == original.output().content()
        where:
        mediaType << ['application/yaml', 'Application/Yaml', 'APPLICATION/YAML']
    }

    def 'namespace and caller-declared scopes control identity without guessing'() {
        given:
        def differentNamespaces = standalone(literals([resource('a', 'one'), resource('a', 'two')]))
        def defaulted = standalone(literals([resource('a', null), resource('a')]))
        def cluster = standalone(literals([resource('x', null, 'Node', 'v1'), resource('x', null, 'Node', 'v1')]))
        def scopes = new KubernetesDuplicateCheck.Inputs([(new KubernetesDuplicateCheck.GroupKind('', 'Node')): KubernetesDuplicateCheck.Scope.CLUSTER], null)
        expect:
        check(differentNamespaces).passed()
        check(defaulted).findings()*.code() == ['DUPLICATE_RESOURCE']
        check(defaulted, KubernetesDuplicateCheck.Inputs.maintainedTargets(null)).findings()*.code() == ['MISSING_NAMESPACE']
        check(cluster, scopes).findings()*.code() == ['DUPLICATE_RESOURCE']
        check(standalone(literals([resource('x', 'test', 'Node', 'v1')])), scopes).findings()*.code() == ['CLUSTER_NAMESPACE']
        check(differentNamespaces, null).findings()*.code() == ['MISSING_SCOPE', 'MISSING_SCOPE']
    }

    @Unroll
    def 'named core List with duplicate Deployment items is uncheckable even with supplied #scope scope'() {
        given:
        def ledger = literals(['''
apiVersion: v1
kind: List
metadata: {name: named-list}
items:
  - apiVersion: apps/v1
    kind: Deployment
    metadata: {name: duplicate, namespace: test}
  - apiVersion: apps/v1
    kind: Deployment
    metadata: {name: duplicate, namespace: test}
'''])
        def snapshot = standalone(ledger)
        def scopes = new LinkedHashMap(CONTEXT.scopes())
        scopes[new KubernetesDuplicateCheck.GroupKind('', 'List')] = scope
        def inputs = new KubernetesDuplicateCheck.Inputs(scopes, 'test')

        when:
        def report = check(snapshot, inputs)

        then:
        !report.passed()
        report.findings()*.status() == [UNCHECKABLE]
        report.findings()*.code() == ['UNSUPPORTED_LIST']
        report.findings()[0].locations()*.documentPosition() == [0]
        report.findings()[0].locations()*.origins() == [ledger.contributions()*.origin()]

        when:
        report.requireValid()
        then:
        thrown(ArtifactChecks.CheckFailure)

        where:
        scope << KubernetesDuplicateCheck.Scope.values().toList()
    }

    @Unroll
    def 'List guard does not reject caller-known resource #version #kind by name heuristic'() {
        given:
        String group = version.contains('/') ? version.split('/')[0] : ''
        def inputs = new KubernetesDuplicateCheck.Inputs([
            (new KubernetesDuplicateCheck.GroupKind(group, kind)): KubernetesDuplicateCheck.Scope.CLUSTER], null)
        expect:
        check(standalone(literals([resource('known-resource', null, kind, version)])), inputs).passed()
        where:
        version   | kind
        'acme/v1' | 'List'
        'v1'      | 'DeploymentList'
    }

    @Unroll
    def 'checker honestly diagnoses #label as #status'() {
        given:
        def snapshot = new ArtifactSnapshot([new Artifact('ops.yaml', mediaType, text, literals(['']).contributions()*.origin())], java.util.List.of())
        when:
        def report = check(snapshot)
        then:
        !report.passed()
        report.findings()*.code() == [code]
        report.findings()*.status() == [status]
        report.findings()[0].locations()[0].path() == 'ops.yaml'
        report.findings()[0].locations()[0].origins() == snapshot.artifacts()[0].origins()
        if (code == 'INVALID_YAML') assert report.findings()[0].cause() != null
        where:
        label                  | text                                       | mediaType          | code                       | status
        'malformed stream'     | 'apiVersion: [\n'                           | 'application/yaml' | 'INVALID_YAML'             | VIOLATION
        'duplicate YAML keys'  | 'kind: Deployment\nkind: KafkaTopic\n'       | 'application/yaml' | 'INVALID_YAML'             | VIOLATION
        'unknown scope'        | resource('x', 'test', 'Custom', 'acme/v1')  | 'application/yaml' | 'MISSING_SCOPE'            | UNCHECKABLE
        'missing name'         | 'apiVersion: apps/v1\nkind: Deployment\n'    | 'application/yaml' | 'MISSING_IDENTITY'         | UNCHECKABLE
        'missing apiVersion'   | 'kind: Deployment\nmetadata: {name: x}\n'    | 'application/yaml' | 'MISSING_IDENTITY'         | UNCHECKABLE
        'invalid namespace'    | resource('x').replace('namespace: test', 'namespace: 42') | 'application/yaml' | 'INVALID_NAMESPACE' | UNCHECKABLE
        'list envelope'        | 'apiVersion: v1\nkind: List\nitems: []\n'    | 'application/yaml' | 'UNSUPPORTED_LIST'         | UNCHECKABLE
        'empty document'       | '---\n'                                     | 'application/yaml' | 'MISSING_IDENTITY'         | UNCHECKABLE
        'empty stream'         | '# no resources\n'                          | 'application/yaml' | 'NO_KUBERNETES_DOCUMENTS'  | UNCHECKABLE
        'unsupported version rejected by parser' | '%YAML 2.0\n---\na: 1\n' | 'application/yaml' | 'INVALID_YAML' | VIOLATION
        'undefined tag handle rejected by parser' | 'a: !unknown!value x\n' | 'application/yaml' | 'INVALID_YAML' | VIOLATION
        'alias policy'         | 'a: &x value\nb: *x\n'                     | 'application/yaml' | 'UNSUPPORTED_YAML'         | UNCHECKABLE
        'directive policy'     | '%YAML 1.1\n---\na: 1\n'                  | 'application/yaml' | 'UNSUPPORTED_YAML'         | UNCHECKABLE
        'explicit timestamp tag policy' | 'a: !!timestamp 2026-11-25\n' | 'application/yaml' | 'UNSUPPORTED_YAML' | UNCHECKABLE
        'binary tag policy'    | 'a: !!binary SGVsbG8=\n'                    | 'application/yaml' | 'UNSUPPORTED_YAML'         | UNCHECKABLE
        'custom tag policy'    | 'a: !custom value\n'                       | 'application/yaml' | 'UNSUPPORTED_YAML'         | UNCHECKABLE
        'non-YAML'             | 'hello'                                     | 'text/plain'       | 'UNSUPPORTED_MEDIA_TYPE'   | UNCHECKABLE
    }

    def 'failure in a later document retains document position and parser cause, without invented source lines'() {
        given:
        def snapshot = standalone(literals([resource('ok') + '---\na: [\n']))
        when:
        def finding = check(snapshot).findings()[0]
        then:
        finding.code() == 'INVALID_YAML'
        finding.locations()[0].documentPosition() == 1
        finding.locations()[0].origins() == snapshot.artifacts()[0].origins()
        finding.cause().cause instanceof org.yaml.snakeyaml.error.YAMLException
    }

    def 'empty explicit document retains its own member origin at a bundle boundary'() {
        given:
        def ledger = literals(['---\n', resource('ok')])
        def snapshot = new ArtifactFinalizer().finish(ledger, [bundle('all.yaml', [0, 1], BUNDLE)])
        when:
        def finding = check(snapshot).findings()[0]
        then:
        finding.code() == 'MISSING_IDENTITY'
        finding.locations()[0].documentPosition() == 0
        finding.locations()[0].origins() == [ledger.contributions()[0].origin()]
    }

    def 'empty snapshot checks successfully even without context because there is no resource to identify'() {
        expect:
        check(new ArtifactSnapshot([], java.util.List.of()), null).passed()
    }
    private static List<Throwable> failureChain(Throwable failure) {
        def failures = []
        for (Throwable current = failure; current != null && failures.size() < 12; current = current.cause) failures << current
        failures
    }

}
