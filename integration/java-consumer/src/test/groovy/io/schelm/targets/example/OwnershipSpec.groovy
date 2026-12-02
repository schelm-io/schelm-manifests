// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import io.schelm.artifact.*
import io.schelm.renderexec.*
import io.schelm.postprocess.*
import io.schelm.renderer.RenderOutput
import io.schelm.targets.yaml.*
import org.yaml.snakeyaml.Yaml
import spock.lang.Specification

class OwnershipSpec extends Specification {
    static final String YAML = """# deliberate renderer comment
apiVersion: v1
kind: ConfigMap
metadata:
  name: literal
  namespace: test
  labels: {foreign: retained}
  annotations: {foreign.example/key: retained}
data:
  quoted: 'true'
  timestamp: 2026-11-25
"""
    static final def ORIGIN = new ContributionLedger.Origin(new io.schelm.renderplan.SourceIdentity(
        new io.schelm.renderplan.InputRoot('literal', java.nio.file.Path.of('/tmp')), 'literal.yaml', URI.create('file:/tmp/literal.yaml')), 'literal', 0, 0, 'Literal', 0)
    static KubernetesOwnership owner(String version = '1') {
        new KubernetesOwnership(new KubernetesOwnership.Context('acme/orders', 'orders', version, 'test'))
    }
    static RenderOutput output(List<String> texts) {
        def contributions = texts.collect { new ContributionLedger.Contribution(new ContributionContent(it, 'application/yaml'), ORIGIN) }
        def ledger = new ContributionLedger(contributions, [])
        def inputs = new KubernetesDuplicateCheck.Inputs([(new KubernetesDuplicateCheck.GroupKind('', 'ConfigMap')): KubernetesDuplicateCheck.Scope.NAMESPACED], null)
        new RenderOutput(ledger, [ArtifactFinalizer.Assignment.bundle('application.yaml', texts.indices.toList(), new YamlBundle())],
            [new ArtifactChecks.Request<>(new KubernetesDuplicateCheck(), inputs)])
    }

    def 'literal and multi-document YAML retain values and foreign metadata with explicit comment loss and idempotence'() {
        given:
        def original = new ContributionContent(YAML + '---\n' + YAML.replace('name: literal', 'name: second'), 'application/yaml')
        def processor = owner()

        when:
        def changed = processor.process(original, ORIGIN)
        def documents = new Yaml().loadAll(changed.content()).toList()

        then:
        !changed.content().contains('deliberate renderer comment')
        documents*.metadata*.name == ['literal', 'second']
        documents.every { it.metadata.labels == [foreign: 'retained'] }
        documents.every { it.metadata.annotations['foreign.example/key'] == 'retained' }
        documents.every { it.metadata.annotations[KubernetesOwnership.DEPLOYMENT] == 'acme/orders' }
        documents.every { it.data.quoted == 'true' && it.data.timestamp == '2026-11-25' }
        processor.process(changed, ORIGIN) == changed
        original.content().contains('# deliberate renderer comment')
        new Yaml().load(owner('2').process(new ContributionContent(YAML, 'application/yaml'), ORIGIN).content()).metadata.annotations[KubernetesOwnership.VERSION] == '2'
    }

    def 'deployment identity has an explicit bounded syntax'() {
        when:
        new KubernetesOwnership.Context(id, 'orders', '1', 'test')

        then:
        thrown(IllegalArgumentException)

        where:
        id << [null, '', ' ', '-prefix', 'contains space', 'a' * 254]
    }

    def 'text is unchanged and reserved conflicts and unsupported YAML fail explicitly'() {
        expect:
        owner().process(new ContributionContent('not yaml # keep', 'text/plain'), ORIGIN).content() == 'not yaml # keep'

        when:
        owner().process(new ContributionContent(text, 'application/yaml'), ORIGIN)

        then:
        def failure = thrown(IllegalArgumentException)
        failureChain(failure).any { it.message?.toLowerCase()?.contains(message.toLowerCase()) }

        where:
        text | message
        YAML.replace('foreign.example/key: retained', 'schelm.io/deployment-id: other') | 'Reserved annotation conflict'
        YAML.replace('foreign.example/key: retained', 'schelm.io/unknown: other') | 'Reserved annotation conflict'
        'hello: world' | 'apiVersion'
        'apiVersion: v1\nkind: List\nitems: []' | 'Core v1/List envelopes'
        YAML + 'metadata: {}\n' | 'duplicate'
        YAML.replace('name: literal', 'name: &anchor literal').replace('quoted:', 'quoted: *anchor #') | 'aliases'
    }

    def 'an unrelated API group may own a resource named List without expansion'() {
        given:
        def source = YAML.replace('apiVersion: v1', 'apiVersion: example.io/v1').replace('kind: ConfigMap', 'kind: List') + 'items: [{arbitrary: value}]\n'
        def changed = owner().process(new ContributionContent(source, 'application/yaml'), ORIGIN)
        def artifact = new Artifact('custom.yaml', 'application/yaml', changed.content(), [ORIGIN])
        def scopes = [(new KubernetesDuplicateCheck.GroupKind('example.io', 'List')): KubernetesDuplicateCheck.Scope.NAMESPACED]

        expect:
        new Yaml().load(changed.content()).metadata.annotations[KubernetesOwnership.DEPLOYMENT] == 'acme/orders'
        new Yaml().load(changed.content()).items == [[arbitrary: 'value']]
        ArtifactChecks.check(new ArtifactSnapshot([artifact], []), [new ArtifactChecks.Request<>(
            new KubernetesDuplicateCheck(), new KubernetesDuplicateCheck.Inputs(scopes, null))]).passed()
    }

    def 'ownership conflict reports its reserved member without dumping annotation values'() {
        given:
        def input = YAML.replace('foreign.example/key: retained', 'schelm.io/deployment-id: SECRET_ANNOTATION_VALUE')

        when:
        owner().process(new ContributionContent(input, 'application/yaml'), ORIGIN)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message == 'Cannot process Kubernetes document 0'
        failure.cause.message == 'Reserved annotation conflict for schelm.io/deployment-id'
        !failureChain(failure).any { it.message?.contains('SECRET_ANNOTATION_VALUE') }
    }

    def 'round-trip failures retain processor and actual origin without a successful snapshot'() {
        when:
        RenderPipeline.finish(output([YAML + 'extra: "a\\0b"\n']), [], [owner().step()])

        then:
        def failure = thrown(RenderPipeline.ProcessingFailure)
        failure.processorId() == KubernetesOwnership.PROCESSOR_ID
        failure.origin() == ORIGIN
        failureChain(failure.cause).any { it.message?.contains('Cannot parse emitted ownership YAML') }
    }

    def 'operations run before Schelm and bundling uses fresh spans with actual unchanged origins'() {
        given:
        def rendered = output([YAML])
        def calls = []
        def ops = new ContributionProcessor.Step('ops.rename', { content, origin ->
            calls << origin
            assert !content.content().contains(KubernetesOwnership.DEPLOYMENT)
            new ContributionContent(content.content().replace('name: literal', 'name: renamed'), content.mediaType())
        })

        when:
        def result = RenderPipeline.finish(rendered, [ops], [owner().step()])
        def artifact = result.artifacts()[0]

        then:
        calls == [ORIGIN]
        result.transformations()*.processorId() == ['ops.rename', KubernetesOwnership.PROCESSOR_ID]
        result.transformations()*.origin() == [ORIGIN, ORIGIN]
        artifact.origins() == [ORIGIN]
        artifact.content().indexOf('name: "renamed"') >= 0
        artifact.originsAt(artifact.content().indexOf('name: "renamed"')) == [ORIGIN]
        artifact.originSpans()[0].end() == artifact.content().length()
        !rendered.ledger().contributions()[0].output().content().contains('name: renamed')
        ArtifactChecks.check(result, rendered.checks()).passed()
    }

    def 'transformation induced #problem is checked after processing and final bundling'() {
        given:
        def rendered = output([YAML, YAML.replace('name: literal', 'name: second')])
        def processor = new ContributionProcessor.Step('ops.bad', { content, origin ->
            new ContributionContent(content.content().replace('name: second', replacement), content.mediaType())
        })
        assert RenderPipeline.finish(rendered, [], []).artifacts().size() == 1

        when:
        RenderPipeline.finish(rendered, [processor], [owner().step()])

        then:
        def failure = thrown(ArtifactChecks.CheckFailure)
        failure.report().findings()*.code().contains(code)

        where:
        problem | replacement | code
        'collision' | 'name: literal' | 'DUPLICATE_RESOURCE'
        'uncheckable' | 'other: missing' | 'MISSING_IDENTITY'
    }

    def 'processor failures expose step and actual origin without returning a snapshot'() {
        when:
        RenderPipeline.finish(output([YAML]), [new ContributionProcessor.Step('ops.fail', { c, o -> throw new IllegalStateException('policy refused') })], [owner().step()])

        then:
        def failure = thrown(RenderPipeline.ProcessingFailure)
        failure.processorId() == 'ops.fail'
        failure.origin() == ORIGIN
        failure.message.contains(ORIGIN.source().toString())
        failure.cause.message.contains('policy refused')
        !failure.message.contains('policy refused')
    }
    private static List<Throwable> failureChain(Throwable failure) {
        def failures = []
        for (Throwable current = failure; current != null && failures.size() < 12; current = current.cause) failures << current
        failures
    }

}
