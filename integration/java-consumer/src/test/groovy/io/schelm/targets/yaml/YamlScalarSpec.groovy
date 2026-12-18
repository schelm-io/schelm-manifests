// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.yaml

import io.schelm.renderexec.ContributionContent
import io.schelm.manifests.kubernetes.configuration.ConfigMap
import com.fasterxml.jackson.databind.ObjectMapper
import spock.lang.Specification
import spock.lang.TempDir
import java.util.concurrent.TimeUnit

class YamlScalarSpec extends Specification {
    @TempDir File decoderDirectory
    static final String STRING_INPUT = YamlScalarSpec.getResource('/yaml-scalars/strings-configmap.yaml').text
    // Captured with the same sigs.k8s.io/yaml v1.4.0 oracle as EXPECTED below.
    static final Map STRING_EXPECTED = new ObjectMapper().readValue(
        YamlScalarSpec.getResource('/yaml-scalars/strings-configmap.json'), Map)

    static final String INPUT = YamlScalarSpec.getResource('/yaml-scalars/input.yaml').text
    // Captured with sigs.k8s.io/yaml v1.4.0 YAMLToJSONStrict; see README for scope/source comparison.
    static final Map EXPECTED = new ObjectMapper().readValue(
        YamlScalarSpec.getResource('/yaml-scalars/expected.json'), Map)

    def 'supported scalars agree with Kubernetes YAML-to-JSON interpretation'() {
        when:
        Map actual = YamlDocuments.parse(INPUT)[0].value()
        then:
        actual.keySet() == EXPECTED.keySet()
        EXPECTED.each { key, value -> assert actual[key] == value }
        actual.date instanceof String
        actual.invalidDate instanceof String
        actual.timestamp instanceof String
        actual.truth instanceof Boolean
        actual.integer instanceof Number
        actual.exponent instanceof Number
    }

    def 'bundle equivalence uses the same scalar interpretation and retains text'() {
        given:
        String commented = '# dates remain strings\n' + INPUT
        when:
        def bundle = new YamlBundle().bundle([
            new ContributionContent(commented, 'Application/YAML'),
            new ContributionContent(INPUT, 'application/yaml')])
        def documents = YamlDocuments.parse(bundle.content())
        then:
        bundle.content().contains(commented)
        documents.size() == 2
        documents.every { document ->
            EXPECTED.every { key, value -> document.value()[key] == value }
        }
        documents*.value()*.date == ['2026-11-25', '2026-11-25']
    }
    private static ContributionContent ownership(String values) {
        String resource = 'apiVersion: example.io/v1\nkind: ScalarFixture\nmetadata: {name: sample}\nspec:\n' +
            values.readLines().collect { '  ' + it }.join('\n') + '\n'
        new KubernetesOwnership(new KubernetesOwnership.Context('scalar-test', 'fixture', '1', 'test'))
            .process(new ContributionContent(resource, 'application/yaml'), null)
    }

    def 'ownership round-trip preserves the established Kubernetes scalar corpus'() {
        given:
        def intended = YamlDocuments.parse(INPUT)[0].value()

        when:
        def changed = ownership(INPUT)
        Map actual = YamlDocuments.parse(changed.content())[0].value().spec

        then:
        Objects.equals(intended, actual)
        EXPECTED.each { key, value -> assert actual[key] == value }
        actual.date instanceof String
        actual.invalidDate instanceof String
        actual.timestamp instanceof String
        actual.quotedBool instanceof String
        actual.quotedNull instanceof String
    }

    def 'ownership round-trip preserves supported nested collections and multiline strings'() {
        given:
        String input = """mapping: !!map {one: !!int '1', quoted: !!str 'yes'}
sequence: !!seq [null, [], {}, [false, 'null']]
set: !!set {one: null, two: null}
omap: !!omap [{one: 1}, {two: 2}]
merge: {<<: {one: 1}, two: 2}
literal: |
  first
  second
folded: >-
  first
  second
nel: "a\\u0085b"
escaped: "a\\r\\n\\t\\u2028\\u2029😀"
"""
        def intended = YamlDocuments.parse(input)[0].value()

        when:
        def actual = YamlDocuments.parse(ownership(input).content())[0].value().spec

        then:
        Objects.equals(intended, actual)
        actual.set instanceof Set
        actual.omap instanceof Map
        actual.literal == 'first\nsecond\n'
        actual.folded == 'first second'
    }

    def 'ownership rejects #problem instead of returning semantically changed or unsupported YAML'() {
        when:
        ownership(input)

        then:
        def failure = thrown(IllegalArgumentException)
        failureChain(failure).any { it.message?.contains(message) }

        where:
        problem | input | message
        'binary emission for NUL' | 'value: "a\\0b"' | 'Cannot parse emitted ownership YAML'
        'explicit timestamp tags' | 'value: !!timestamp 2026-11-25' | 'Unsupported YAML tags'
        'explicit binary tags' | 'value: !!binary YQ==' | 'Unsupported YAML tags'
        'aliases' | 'one: &anchor [1]\ntwo: *anchor' | 'aliases'
    }

    // kubeconform v0.7.0 already used by full qualification embeds sigs.k8s.io/yaml
    // v1.4.0. Exact string enums check its decoded values, not SnakeYAML's resolver.
    private static Map stringContract(Map data = STRING_EXPECTED.data) {
        [type: 'object', required: ['apiVersion', 'kind', 'data'], properties: [
            apiVersion: [enum: ['v1']], kind: [enum: ['ConfigMap']],
            data: [type: 'object', required: data.keySet().toList(), additionalProperties: false,
                properties: data.collectEntries { key, value -> [(key): [type: 'string', enum: [value]]] }]]]
    }

    private Map kubernetesDecode(String emitted, Map contract) {
        File schema = new File(decoderDirectory, 'contract.schema.json')
        new ObjectMapper().writeValue(schema, contract)
        File resource = new File(decoderDirectory, 'resource.yaml')
        resource.setText(emitted, 'UTF-8')
        File report = new File(decoderDirectory, 'validation.json')
        String executable = System.getProperty('targets.kubeconform', 'kubeconform')
        Process process
        try {
            process = new ProcessBuilder(executable, '-output', 'json', '-schema-location',
                schema.toURI().toString(), resource.absolutePath)
                .redirectErrorStream(true).redirectOutput(report).start()
        } catch (IOException failure) {
            throw new IllegalStateException(
                "Could not start kubeconform at '${executable}'. Put kubeconform v0.7.0 on PATH " +
                    "or pass -PschelmKubeconform=/absolute/path/to/kubeconform to Gradle.", failure)
        }
        try {
            assert process.waitFor(30, TimeUnit.SECONDS): 'Kubernetes decoder validation timed out'
            [exitCode: process.exitValue(), output: report.getText('UTF-8')]
        } finally {
            if (process.alive) process.destroyForcibly()
        }
    }

    def 'ownership emits exact Kubernetes-sensitive string values from #source'() {
        given:
        assert STRING_EXPECTED.data.mode == '0o10'
        assert STRING_EXPECTED.data.every { key, value -> key instanceof String && value instanceof String }
        def processor = new KubernetesOwnership(new KubernetesOwnership.Context('scalar-test', 'fixture', '1', 'test'))
        ContributionContent input = new ContributionContent(STRING_INPUT, 'application/yaml')
        if (source == 'maintained target') {
            Map<String, String> entries = STRING_EXPECTED.data
            Map<String, String> labelEntries = STRING_EXPECTED.metadata.labels
            def target = ConfigMap.Create.With {
                apiVersion 'v1'
                kind 'ConfigMap'
                metadata { name 'scalar-strings'; labels labelEntries }
                data entries
            }
            input = new TargetYamlBackend().render(target).first()
        }

        when:
        def emitted = processor.process(input, null)
        def decoded = kubernetesDecode(emitted.content(), stringContract())

        then:
        assert decoded.exitCode == 0: decoded.output
        Objects.equals(YamlDocuments.parse(emitted.content())[0].value().data, STRING_EXPECTED.data)
        emitted.content().contains('\napiVersion: "v1"\n')
        emitted.content().contains('\nkind: "ConfigMap"\n')
        emitted.content().contains('\nmetadata:\n')
        emitted.content().contains('\n  labels:\n    app.kubernetes.io/name: "scalar-strings"\n')
        emitted.content().contains('\n  annotations:\n')
        emitted.content().contains('\n    schelm.io/deployment-id: "scalar-test"\n')
        emitted.content().contains('\n  mode: "0o10"\n')
        ['0o10', '8', 'true', 'yes', 'null', '1e3', '2026-11-25', 'y', 'n'].each { key ->
            assert emitted.content().contains('\n  "' + key + '": ')
        }
        processor.process(emitted, null) == emitted
        processor.process(input, null) == emitted

        where:
        source << ['literal YAML', 'maintained target']
    }

    static final Map MULTILINE = [
        'application.yaml': 'server:\n  port: 8080\nlogging:\n  level: INFO',
        'notes.txt': 'First line\nSecond line\n',
        keep: 'first\nsecond\n\n\n',
        indent: '  first\n    second\n',
        blankLines: '\nfirst\n\nsecond\n',
        spaces: 'first \nsecond  \n',
        whitespace: '  \n \n', empty: '', onlyLf: '\n', onlyLfs: '\n\n',
        markers: '---\n...\nnull\ntrue\n123\n',
        literalEscape: 'first\\nsecond',
        crlf: 'first\r\nsecond\r\n', cr: 'first\rsecond\n',
        nel: 'first\u0085second\n', lineSeparator: 'first\u2028second\n',
        paragraphSeparator: 'first\u2029second\n', tab: 'first\n\tsecond',
        unicode: 'Grüße 😀\n日本語',
        'unusual: key': 'one\ntwo', 'multi\nline key': 'three\nfour'
    ]

    def 'multiline strings survive standalone backend and ownership bundle through the Kubernetes decoder'() {
        given:
        Map entries = MULTILINE
        def target = ConfigMap.Create.With {
            apiVersion 'v1'; kind 'ConfigMap'
            metadata { name 'multiline' }
            data entries
        }
        def processor = new KubernetesOwnership(new KubernetesOwnership.Context('scalar-test', 'fixture', '1', 'test'))

        when:
        def initial = new TargetYamlBackend().render(target).first()
        def finalContent = processor.process(initial, null)
        def bundle = new YamlBundle().bundle([finalContent, finalContent])

        then:
        [initial.content(), finalContent.content(), bundle.content()].each { text ->
            def decoded = kubernetesDecode(text, stringContract(MULTILINE))
            assert decoded.exitCode == 0: decoded.output
            assert YamlDocuments.parse(text).every { Objects.equals(it.value().data, MULTILINE) }
            assert text.contains('application.yaml: |-\n')
            assert text.contains('notes.txt: |\n')
            assert text.contains('keep: |+\n')
            assert text.contains('indent: |2\n')
            assert text.contains('crlf: "')
            assert text.contains('nel: "')
            assert text.contains('literalEscape: "first\\\\nsecond"')
            assert text.contains('? "multi\\nline key"\n  : |-\n')
        }
        YamlDocuments.parse(bundle.content())*.value()*.metadata*.name == ['multiline', 'multiline']
        processor.process(finalContent, null) == finalContent
        processor.process(initial, null) == finalContent
    }

    def 'standalone output escapes controls as strings and expands shared container values'() {
        given:
        Map entries = [nul: 'a\u0000b', control: 'a\u0001b\n', bell: 'a\u0007b',
                       del: 'a\u007fb', c1: 'a\u0080b', lastC1: 'a\u009fb']
        def target = ConfigMap.Create.With {
            apiVersion 'v1'; kind 'ConfigMap'; metadata { name 'controls' }; data entries
        }
        Map shared = [app: 'sample']
        List repeated = ['one\ntwo']
        Map document = [apiVersion: 'v1', kind: 'ConfigMap', metadata: [name: 'shared', labels: shared],
                        spec: [first: shared, second: shared, one: repeated, two: repeated]]

        when:
        String controls = new TargetYamlBackend().render(target).first().content()
        String emitted = ManifestYaml.dump(document)
        def decoded = kubernetesDecode(controls, stringContract(entries))

        then:
        assert decoded.exitCode == 0: decoded.output
        YamlDocuments.parse(controls).first().value().data == entries
        YamlDocuments.parse(emitted).first().value() == document
        !emitted.contains('&id')
        !emitted.contains('*id')

        when:
        new KubernetesOwnership(new KubernetesOwnership.Context('scalar-test', 'fixture', '1', 'test'))
            .process(new ContributionContent(controls, 'application/yaml'), null)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message == 'Cannot parse emitted ownership YAML'
    }

    def 'Kubernetes decoder control rejects an unquoted octal string despite SnakeYAML equivalence'() {
        given:
        String unquoted = STRING_INPUT.replace('mode: "0o10"', 'mode: 0o10')
        assert unquoted != STRING_INPUT
        assert YamlDocuments.parse(unquoted)[0].value().data.mode == '0o10'

        when:
        def decoded = kubernetesDecode(unquoted, stringContract())

        then:
        decoded.exitCode != 0
        decoded.output.contains('/data/mode')
    }

    def 'Kubernetes decoder catches an octal mapping-key identity collision that SnakeYAML misses'() {
        given:
        String unquoted = STRING_INPUT.replace('  "0o10":', '  0o10:')
        assert unquoted != STRING_INPUT
        assert Objects.equals(YamlDocuments.parse(unquoted)[0].value().data, STRING_EXPECTED.data)

        when:
        def decoded = kubernetesDecode(unquoted, stringContract())

        then:
        decoded.exitCode != 0
    }

    def 'readable ownership emission retains actual numeric boolean and null types in Kubernetes decoding'() {
        given:
        def emitted = ownership(INPUT)
        def contract = [type: 'object', required: ['spec'], properties: [spec: [
            type: 'object', enum: [EXPECTED], properties: [
                integer: [type: 'integer'], fraction: [type: 'number'],
                truth: [type: 'boolean'], nil: [type: 'null']]]]]

        when:
        def decoded = kubernetesDecode(emitted.content(), contract)

        then:
        assert decoded.exitCode == 0: decoded.output
        emitted.content().contains('\n  integer: -12\n')
        emitted.content().contains('\n  truth: true\n')
        emitted.content().contains('\n  nil: null\n')
    }

    private static List<Throwable> failureChain(Throwable failure) {
        def failures = []
        for (Throwable current = failure; current != null && failures.size() < 12; current = current.cause) failures << current
        failures
    }

}
