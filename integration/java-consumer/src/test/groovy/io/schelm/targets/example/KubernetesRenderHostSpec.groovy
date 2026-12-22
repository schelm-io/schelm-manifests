// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import groovy.transform.CompileStatic
import io.schelm.manifests.base.metadata.ObjectMeta
import io.schelm.renderexec.RenderExecutionException
import io.schelm.renderplan.RenderPlanException
import io.schelm.manifests.kubernetes.networking.IngressBackend
import io.schelm.manifests.kubernetes.networking.Ingress
import io.schelm.targets.TargetWire
import io.schelm.targets.PresenceState
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.DeploymentSpec
import io.schelm.manifests.kubernetes.workload.DeploymentSpec_DSL
import io.schelm.manifests.strimzi.topic.KafkaTopic
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper
import org.codehaus.groovy.control.MultipleCompilationErrorsException
import spock.lang.Issue
import spock.lang.See
import spock.lang.Specification
import spock.lang.Tag
import spock.lang.TempDir
import spock.lang.Unroll

import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest

class KubernetesRenderHostSpec extends Specification {
    @TempDir Path checkout
    static final Path ROOT = Path.of(System.getProperty('targets.root'))
    static final Path TARGET_JAR = Path.of(System.getProperty('targets.kubernetes.jar'))
    static final Path BASE_JAR = Path.of(System.getProperty('targets.base.jar'))
    static final Path STRIMZI_JAR = Path.of(System.getProperty('targets.strimzi.jar'))
    static final YAMLMapper YAML = new YAMLMapper()

    @Unroll
    def 'Java host renders Deployment and #count Topics through public factories into YAML contributions'() {
        given:
        Files.copy(ROOT.resolve('integration/examples/10-resources.render.groovy'), checkout.resolve('10-resources.render.groovy'))
        Map source = model(count)
        Map before = model(count)

        when:
        def ledger = KubernetesRenderHost.render(checkout, source)
        List<Map> documents = ledger.contributions().collect { YAML.readValue(it.output().content(), Map) }

        then:
        ledger.contributions().size() == count + 1
        source == before
        ledger.contributions().eachWithIndex { contribution, index ->
            assert contribution.output().mediaType() == 'application/yaml'
            assert contribution.origin().rendererId() == 'kubernetes-groovy'
            assert contribution.origin().source().relativePath() == '10-resources.render.groovy'
            assert contribution.origin().source().uri() == checkout.resolve('10-resources.render.groovy').toRealPath().toUri()
            assert contribution.origin().entryPosition() == 0
            assert contribution.origin().rootPosition() == index
            assert contribution.origin().contributionPosition() == 0
            assert contribution.origin().targetType() == (index == 0 ? Deployment.name : KafkaTopic.name)
        }
        documents[0].apiVersion == 'apps/v1'
        documents[0].kind == 'Deployment'
        documents[0].metadata == [name: 'orders', namespace: 'test',
            labels: ['app.kubernetes.io/name': 'orders'], annotations: [:]]
        documents[0].spec.replicas == 0
        documents[0].spec.replicas instanceof Number
        documents[0].spec.paused.is(false)
        documents[0].spec.selector.matchLabels == [app: 'orders']
        documents[0].spec.template.spec.containers[0].ports == [[name: 'http', containerPort: 8080]]
        documents[0].spec.template.spec.containers[0].env == [
            [name: 'MODE', value: 'safe'], [name: 'FEATURE_ENABLED', value: 'false']]
        documents.drop(1).withIndex().every { topic, index ->
            topic.kind == 'KafkaTopic' && topic.apiVersion == 'kafka.strimzi.io/v1' &&
                topic.metadata.name == "orders-$index" &&
                topic.spec.partitions == (index % 2 == 0 ? 3 : 1) &&
                topic.spec.replicas == 1 &&
                topic.spec.config['retention.ms'] == 0 &&
                topic.spec.config['unclean.leader.election.enable'].is(false) &&
                topic.spec.config['custom/nested'] == [items: [0, false, 'x'], nullable: null,
                                                     emptyMap: [:], emptyList: []] &&
                !topic.spec.containsKey('topicName')
        }

        and: 'the independent original-schema gate consumes finished backend output'
        Path rendered = ROOT.resolve("integration/java-consumer/build/rendered/topics-$count")
        Files.createDirectories(rendered)
        ledger.contributions().eachWithIndex { contribution, index ->
            Files.writeString(rendered.resolve(String.format('%02d.yaml', index)), contribution.output().content())
        }

        where:
        count << [0, 1, 5]
    }

    def 'checkout-local projection and render edits use the same finished target JAR'() {
        given:
        byte[] jarBefore = digest(TARGET_JAR)
        Path entry = checkout.resolve('10-resources.render.groovy')
        String original = Files.readString(ROOT.resolve('integration/examples/10-resources.render.groovy'))
        Files.writeString(entry, original)
        def first = KubernetesRenderHost.render(checkout, model(1))

        when:
        // Change both a checkout-local projection class and the authored target body.
        Files.writeString(entry, original.replace('String resourceName', 'String resourceName; String suffix = "-edited"')
            .replace('replicas 0', 'replicas 2')
            .replace('name view.resourceName', 'name view.resourceName + view.suffix'))
        def edited = KubernetesRenderHost.render(checkout, model(1))

        then:
        YAML.readValue(first.contributions()[0].output().content(), Map).spec.replicas == 0
        YAML.readValue(edited.contributions()[0].output().content(), Map).spec.replicas == 2
        YAML.readValue(edited.contributions()[0].output().content(), Map).metadata.name == 'orders-edited'
        Arrays.equals(jarBefore, digest(TARGET_JAR))
        Path.of(Deployment.protectionDomain.codeSource.location.toURI()).toRealPath() == TARGET_JAR.toRealPath()
        Path.of(KafkaTopic.protectionDomain.codeSource.location.toURI()).toRealPath() == STRIMZI_JAR.toRealPath()
        Deployment.classLoader.is(KubernetesRenderHost.classLoader)
    }

    def 'caller supplies the library context used to compile local scripts'() {
        given:
        def context = new GroovyClassLoader(KubernetesRenderHost.classLoader)
        context.parseClass('package caller; class Naming { static String prefix() { "ctx-" } }')
        String original = Files.readString(ROOT.resolve('integration/examples/10-resources.render.groovy'))
        Files.writeString(checkout.resolve('10-resources.render.groovy'),
            original.replace('name view.resourceName', 'name caller.Naming.prefix() + view.resourceName'))
        when:
        def ledger = KubernetesRenderHost.render(checkout, model(0), context)
        then:
        YAML.readValue(ledger.contributions()[0].output().content(), Map).metadata.name == 'ctx-orders'
        context.loadClass(Deployment.name).is(Deployment)
        cleanup:
        context.close()
    }

    @Unroll
    def '#module target JAR retains source provenance contract and actual compiled public ABI'() {
        given:
        def jar = new java.util.jar.JarFile(artifact.toFile())
        def embedded = { String file ->
            def entry = jar.getJarEntry('META-INF/schelm/targets/' + file)
            assert entry != null
            jar.getInputStream(entry).withCloseable { it.readAllBytes() }
        }
        def sha256 = { byte[] bytes ->
            HexFormat.of().formatHex(MessageDigest.getInstance('SHA-256').digest(bytes))
        }
        def json = new com.fasterxml.jackson.databind.ObjectMapper()
        byte[] contractBytes = embedded('contract.json')
        Map contract = json.readValue(contractBytes, Map)
        Map manifest = json.readValue(embedded('manifest.json'), Map)
        Map abi = json.readValue(embedded('abi.json'), Map)

        when:
        String signatureText = abi.signatures.join('\n')
        String computedAbi = sha256(signatureText.getBytes(java.nio.charset.StandardCharsets.UTF_8))
        Path sourceRoot = ROOT.resolve("libraries/${module}/src/main")
        List<String> sourceEntries = Files.walk(sourceRoot).withCloseable { paths ->
            paths.filter { Files.isRegularFile(it) }.map { file ->
                sourceRoot.relativize(file).toString().replace(File.separatorChar, '/' as char)
            }.filter { relative ->
                (relative.startsWith('groovy/') && relative.endsWith('.groovy')) ||
                    (relative.startsWith('java/') && relative.endsWith('.java'))
            }.sorted().map { relative ->
                relative + ':' + sha256(Files.readAllBytes(sourceRoot.resolve(relative))) + '\n'
            }.toList()
        }
        String computedSource = sha256(sourceEntries.join('').getBytes(java.nio.charset.StandardCharsets.UTF_8))

        then:
        manifest.kind == 'maintained-target-library-v1'
        manifest.maintainedSourceSha256 == computedSource
        manifest.contractSha256 == sha256(contractBytes)
        manifest.compiledPublicAbiSha256 == computedAbi
        abi.sha256 == computedAbi
        abi.signatures == abi.signatures.sort(false)
        signatures.every { expected -> abi.signatures.any { it.contains(expected) } }
        jar.entries().findAll { it.name.endsWith('.class') }.collect {
            it.name.substring(0, it.name.lastIndexOf('/')).replace('/', '.')
        }.toSet() == contract.packages.toSet()
        contract.selection.resources*.name.toSet() == roots.toSet()
        contract.selection.resources.every { resource ->
            Class<?> rootType = Class.forName(resource.className, false, getClass().classLoader)
            assert jar.getJarEntry(rootType.name.replace('.', '/') + '.class') != null
            assert Path.of(rootType.protectionDomain.codeSource.location.toURI()) == artifact
            assert resource.metadataClassName == ObjectMeta.name
            assert rootType.getMethod('getMetadata').returnType.is(ObjectMeta)
            assert rootType.declaredFields*.name.disjoint(['apiVersionSlot', 'kindSlot', 'apiVersionPresence', 'kindPresence'])
            assert rootType.methods*.name.disjoint(['getApiVersion', 'getKind', 'getApiVersionPresence', 'getKindPresence'])
            def builder = Class.forName(rootType.name + '$Builder', false, rootType.classLoader)
            def delegate = Class.forName(rootType.name + '_DSL$Builder', false, rootType.classLoader)
            def operations = ['apiVersion', 'nullApiVersion', 'omitApiVersion', 'kind', 'nullKind', 'omitKind']
            [builder, delegate].every { it.methods*.name.disjoint(operations) }
        }
        contract.maintainedSemanticTypes.every { semanticType ->
            jar.getJarEntry(semanticType.className.replace('.', '/') + '.class') != null
        }
        contract.referencedTypes*.className == (module == 'base' ? [] : [ObjectMeta.name])
        contract.referencedTypes.every { type -> jar.getJarEntry(type.className.replace('.', '/') + '.class') == null }
        !contract.coverage.empty
        manifest.bootstrap == contract.bootstrap
        if (module == 'base') {
            assert !manifest.containsKey('bootstrap')
            assert !contract.containsKey('bootstrap')
        } else {
            assert contract.bootstrap.revision ==~ /[0-9a-f]{40}/
            assert contract.bootstrap.revision.startsWith('865b178')
            assert contract.bootstrap.generator == 'schelm-selected-targets-java-v1'
            ['generatorSourceSha256', 'selectionSha256', 'generatedContractSha256'].each { field ->
                assert contract.bootstrap[field] ==~ /[0-9a-f]{64}/
            }
        }
        manifest.sources == contract.sources
        manifest.packages == contract.packages
        manifest.referencedTypes == contract.referencedTypes
        contract.sources*.file.toSet() == originals.toSet()
        contract.sources.every { pin -> sha256(embedded(pin.file)) == pin.sha256 }

        cleanup:
        jar.close()

        where:
        module       | artifact    | roots                                                                  | originals                                                                                         | signatures
        'base'       | BASE_JAR    | []                                                                     | ['kubernetes-v1.35.0-swagger.json'] | ['ObjectMeta_DSL$Builder.name(java.lang.String)', 'ObjectMeta_DSL$Builder.emptyAnnotations()']
        'kubernetes' | TARGET_JAR  | ['Deployment', 'ConfigMap', 'Service', 'Ingress', 'ServiceAccount', 'Role', 'RoleBinding'] | ['kubernetes-v1.35.0-swagger.json'] | ['DeploymentSpec_DSL$Builder.replicas(java.lang.Integer)', 'DeploymentSpec_DSL$Builder.replicas(java.lang.Number)', 'DeploymentSpec_DSL$Builder.matchPodLabels(java.util.Map<java.lang.String, java.lang.String>)', 'Deployment.Create', 'Ingress.Create']
        'strimzi'    | STRIMZI_JAR | ['KafkaTopic', 'KafkaUser']                                             | ['kubernetes-v1.35.0-swagger.json', 'kafkatopic-strimzi-1.3.0.yml', 'kafkauser-strimzi-1.3.0.yml']   | ['KafkaTopic.Create', 'KafkaUser.Create']
    }

    def 'finished binary and sources JARs retain canonical metadata provenance and disjoint ownership'() {
        given:
        String swaggerName = 'kubernetes-v1.35.0-swagger.json'
        Path definitions = ROOT.resolve('libraries/kubernetes/definitions')
        byte[] swaggerBytes = Files.readAllBytes(definitions.resolve(swaggerName))
        byte[] licenseBytes = Files.readAllBytes(definitions.resolve('licenses/kubernetes-1.35.0.txt'))
        String origin = '/definitions/io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta'
        String metadataClass = ObjectMeta.name.replace('.', '/') + '.class'
        def mapper = new com.fasterxml.jackson.databind.ObjectMapper()
        def swagger = mapper.readTree(swaggerBytes)
        Set<String> allPackages = []
        int definitionsOfMetadata = 0

        expect:
        [BASE_JAR, TARGET_JAR, STRIMZI_JAR].each { artifact ->
            new java.util.jar.JarFile(artifact.toFile()).withCloseable { jar ->
                Set<String> packages = jar.entries().findAll { it.name.endsWith('.class') }.collect {
                    it.name.substring(0, it.name.lastIndexOf('/'))
                }.toSet()
                assert allPackages.intersect(packages).empty
                allPackages.addAll(packages)
                if (jar.getJarEntry(metadataClass)) definitionsOfMetadata++
                assert !jar.entries().any { it.name.contains('MetadataExample') }
                assert Arrays.equals(jarBytes(jar, "META-INF/schelm/targets/$swaggerName"), swaggerBytes)
                assert Arrays.equals(jarBytes(jar, 'META-INF/licenses/kubernetes-1.35.0.txt'), licenseBytes)

                Map contract = mapper.readValue(jarBytes(jar, 'META-INF/schelm/targets/contract.json'), Map)
                def metadata = artifact == BASE_JAR ? contract.maintainedSemanticTypes : contract.referencedTypes
                assert metadata*.className == [ObjectMeta.name]
                assert metadata*.schemaPointers == [[origin]]
                List fields = contract.coverage.findAll { it.schemaPointer.startsWith("$origin/properties/") }
                assert fields*.schemaPointer.toSet().containsAll(
                    ['name', 'namespace', 'labels', 'annotations'].collect { "$origin/properties/$it".toString() })
                assert fields.every { it.source == swaggerName && !swagger.at(it.schemaPointer).missingNode }
            }
        }
        definitionsOfMetadata == 1

        and:
        Path baseSources = Path.of(System.getProperty('targets.base.sourcesJar'))
        new java.util.jar.JarFile(baseSources.toFile()).withCloseable { jar ->
            assert jar.getJarEntry(ObjectMeta.name.replace('.', '/') + '.groovy')
            assert !jar.entries().any { it.name.contains('MetadataExample') || it.name.contains('ObjectMetaSpec') }
            assert Arrays.equals(jarBytes(jar, "META-INF/schelm/targets/$swaggerName"), swaggerBytes)
            assert Arrays.equals(jarBytes(jar, 'META-INF/licenses/kubernetes-1.35.0.txt'), licenseBytes)
            true
        }
    }

    private static byte[] jarBytes(java.util.jar.JarFile jar, String name) {
        jar.getInputStream(jar.getJarEntry(name)).withCloseable { it.readAllBytes() }
    }

    def 'finished target JARs use the same ObjectMeta class and ordinary metadata authoring'() {
        given:
        List targets = sharedMetadataTargets()

        expect:
        targets.every { it.metadata.class.is(ObjectMeta) }
        targets.every { TargetWire.document(it).metadata == [name: 'inventory', labels: [app: 'inventory'], annotations: [:]] }
        Path.of(ObjectMeta.protectionDomain.codeSource.location.toURI()) == BASE_JAR
        Deployment.getMethod('getMetadata').returnType.is(ObjectMeta)
        KafkaTopic.getMethod('getMetadata').returnType.is(ObjectMeta)
    }

    @CompileStatic
    private static List sharedMetadataTargets() {
        [Deployment.Create.With {
            metadata { name 'inventory'; label 'app', 'inventory'; emptyAnnotations() }
            spec {
                matchPodLabels([app: 'inventory'])
                template { spec { containers { container { name 'app'; image 'example/inventory:1' } } } }
            }
        }, KafkaTopic.Create.With {
            metadata { name 'inventory'; label 'app', 'inventory'; emptyAnnotations() }
            spec { partitions 1 }
        }]
    }

    def 'statically compiled Ingress operations share the backend type and preserve both port representations'() {
        when:
        def target = ingress()
        def document = TargetWire.document(target)

        then:
        target.spec.defaultBackend.class == IngressBackend
        target.spec.rules[0].http.paths[0].backend.class == IngressBackend
        document.spec.defaultBackend.service.port == [number: 80]
        document.spec.rules[0].http.paths*.backend*.service*.port == [[name: 'http'], [number: 81]]
        document.spec.tls == [[hosts: ['api.example.test', 'www.example.test'], secretName: 'example-tls']]
    }

    @CompileStatic
    private static Ingress ingress() {
        Ingress.Create.With {
            spec {
                defaultBackend { service { name 'fallback'; port { number 80 } } }
                rules { rule {
                    host 'api.example.test'
                    http { paths {
                        path { path '/'; pathType 'Prefix'; backend { service { name 'web'; port { name 'http' } } } }
                        path { path '/api'; pathType 'Prefix'; backend { service { name 'api'; port { number 81 } } } }
                    } }
                } }
                tls { entry { hosts { host 'api.example.test'; host 'www.example.test' }; secretName 'example-tls' } }
            }
        }
    }

    def 'the original core-target script connects a workload with its route and namespaced identity'() {
        given:
        Files.copy(ROOT.resolve('integration/examples/core-targets.render.groovy'), checkout.resolve('core-targets.render.groovy'))

        when:
        def ledger = KubernetesRenderHost.render(checkout, [:])
        Path rendered = Path.of('build/rendered/core-targets')
        Files.createDirectories(rendered)
        def docs = ledger.contributions().withIndex().collect { contribution, index ->
            String text = contribution.output().content()
            Files.writeString(rendered.resolve("${index}.yaml"), text)
            YAML.readValue(text, Map)
        }

        then:
        docs*.kind == ['Deployment', 'Service', 'Ingress', 'ServiceAccount', 'Role', 'RoleBinding']
        docs.every { it.metadata.namespace == 'warehouse' }
        docs[0].spec.template.spec.serviceAccountName == docs[3].metadata.name
        docs[2].spec.rules[0].http.paths[0].backend.service == [name: docs[1].metadata.name, port: [name: docs[1].spec.ports[0].name]]
        docs[2].spec.tls[0].hosts == [docs[2].spec.rules[0].host]
        docs[5].roleRef.name == docs[4].metadata.name
        docs[5].subjects == [[kind: 'ServiceAccount', name: docs[3].metadata.name, namespace: docs[3].metadata.namespace]]
    }

    def 'javac resolves generated public Builder methods after the library JAR is compiled'() {
        when:
        def target = KubernetesRenderHost.publicBuilderProbe()

        then:
        target.replicas == 0
        target.paused.is(false)
        target.selector.matchLabels == [app: 'inventory']
        target.template.metadata.labels == [app: 'inventory']
        TargetWire.presence(target, 'replicas') == PresenceState.VALUE
        TargetWire.presence(target, 'paused') == PresenceState.VALUE
        TargetWire.document(KubernetesRenderHost.serviceAccountProbe()).automountServiceAccountToken == false
    }

    @Tag("documentary")
    @See("https://github.com/schelm-io/schelm-manifests/blob/main/docs/authoring-style.md#inspect-pod-identity-before-writing")
    @Issue("https://github.com/schelm-io/schelm-manifests/issues/4")
    def 'statically checked Groovy inspects Pod identity and retains label snapshots'() {
        expect:
        TargetWire.document(typedPodIdentity()) == [
            selector: [matchLabels: [app: 'inventory'], matchExpressions: []],
            template: [metadata: [labels: [app: 'inventory', track: 'stable']]]
        ]
    }

    @CompileStatic
    private static DeploymentSpec typedPodIdentity() {
        Map<String, String> identity = [app: 'inventory']
        DeploymentSpec.Create.With {
            DeploymentSpec_DSL.Builder<DeploymentSpec> builder =
                (DeploymentSpec_DSL.Builder<DeploymentSpec>) delegate
            Map<String, String> initialSelection = builder.podSelectorLabels()
            Map<String, String> initialPodLabels = builder.podTemplateLabels()
            boolean initialExpressions = builder.hasPodSelectorExpressions()
            assert initialSelection == null
            assert initialPodLabels == null
            assert !initialExpressions

            selector {
                emptyMatchLabels()
                matchExpressions { matchExpressionsItem { key 'track'; operator 'Exists' } }
            }
            template { metadata { emptyLabels() } }
            Map<String, String> emptySelection = builder.podSelectorLabels()
            Map<String, String> emptyPodLabels = builder.podTemplateLabels()
            boolean configuredExpressions = builder.hasPodSelectorExpressions()
            assert emptySelection == [:]
            assert emptyPodLabels == [:]
            assert configuredExpressions

            selector { emptyMatchExpressions() }
            matchPodLabels(identity)
            Map<String, String> selection = builder.podSelectorLabels()
            Map<String, String> podLabels = builder.podTemplateLabels()
            assert selection == identity
            assert podLabels == identity
            boolean remainingExpressions = builder.hasPodSelectorExpressions()
            assert !remainingExpressions
            try {
                podLabels.put('track', 'invalid')
                throw new AssertionError('Expected an unmodifiable snapshot')
            } catch (UnsupportedOperationException expected) {
                Map<String, String> retainedLabels = builder.podTemplateLabels()
                assert retainedLabels == identity
            }
            template { metadata { label 'track', 'stable' } }
            Map<String, String> decoratedLabels = builder.podTemplateLabels()
            assert podLabels == identity
            assert decoratedLabels == [app: 'inventory', track: 'stable']
        }
    }

    def 'structured input cannot invoke the matchPodLabels convenience'() {
        given:
        Map input = [matchPodLabels: [app: 'inventory']]

        when:
        DeploymentSpec.Create.FromStruct(input)

        then:
        def fromStructFailure = thrown(Exception)
        fromStructFailure.message.contains('matchPodLabels')

        when:
        DeploymentSpec.Create.With { applyStruct input }

        then:
        def overlayFailure = thrown(Exception)
        overlayFailure.message.contains('matchPodLabels')
    }

    @Tag("documentary")
    @See("https://github.com/schelm-io/schelm-manifests/blob/main/docs/authoring-style.md#match-a-deployments-pod-labels")
    @Issue("https://github.com/schelm-io/schelm-manifests/issues/4")
    def 'explicit external and native render bodies produce the same Deployment'() {
        given:
        List<String> styles = ['explicit', 'external', 'native']
        Path rendered = Files.createDirectories(ROOT.resolve('integration/java-consumer/build/rendered/pod-identity'))

        when:
        List<Map> documents = styles.collect { style ->
            Path source = ROOT.resolve("integration/examples/pod-identity-${style}.render.groovy")
            Path isolated = Files.createDirectory(checkout.resolve(style))
            Files.copy(source, isolated.resolve(source.fileName))
            def ledger = KubernetesRenderHost.render(isolated, [:])
            assert ledger.contributions().size() == 1
            String content = ledger.contributions().first().output().content()
            Files.writeString(rendered.resolve("${style}.yaml"), content)
            YAML.readValue(content, Map)
        }

        then:
        documents.every { it == [
            apiVersion: 'apps/v1', kind: 'Deployment', metadata: [name: 'inventory'],
            spec: [
                selector: [matchLabels: [app: 'inventory', component: 'web']],
                template: [
                    metadata: [labels: [track: 'stable', app: 'inventory', component: 'web', version: '1.2.0']],
                    spec: [containers: [[name: 'app', image: 'example/inventory:1']]]
                ]
            ]
        ] }
        Path.of(Deployment.protectionDomain.codeSource.location.toURI()).toRealPath() == TARGET_JAR.toRealPath()
    }

    @Unroll
    def 'the #boundary boundary rejects #label and returns no ledger'() {
        given:
        Files.writeString(checkout.resolve('10-invalid.render.groovy'), '''
            import io.schelm.manifests.kubernetes.workload.Deployment
        ''' + authored)
        def released = null

        when:
        released = KubernetesRenderHost.render(checkout, model(0))

        then:
        def failure = thrown(RenderExecutionException)
        released == null
        failure.phase() == boundary
        failure.source().relativePath() == '10-invalid.render.groovy'
        failure.rootPosition() == 0
        failure.targetType() == Deployment.name
        chain(failure).any { it.message?.contains(diagnostic) }

        where:
        label                         | authored                                                                                                      | boundary                             | diagnostic
        'missing selected required'   | "render(Deployment) { spec {} }"                                     | RenderExecutionException.Phase.BACKEND | 'selector'
        'non-nullable null'           | "render(Deployment) { spec { nullReplicas() } }"                     | RenderExecutionException.Phase.FACTORY | 'not nullable'
        'former kind operation'      | "render(Deployment) { kind 'Deployment' }"                                 | RenderExecutionException.Phase.FACTORY | 'kind'
    }

    @Unroll
    def 'compiler rejects selected #label through a generated public Builder contract'() {
        given:
        Files.writeString(checkout.resolve('10-invalid.render.groovy'), '''
            import groovy.transform.CompileStatic
            import io.schelm.manifests.kubernetes.workload.DeploymentSpec_DSL
            @CompileStatic
            class InvalidProjection {
                static void project(DeploymentSpec_DSL.Builder target) {
        ''' + invalidOperation + '''
                }
            }
        ''')

        when:
        KubernetesRenderHost.render(checkout, model(0))

        then:
        def failure = thrown(RenderPlanException)
        failure.phase() == RenderPlanException.Phase.PREPARATION
        chain(failure).any { it instanceof MultipleCompilationErrorsException }
        chain(failure).any { it.message?.contains(diagnostic) }

        where:
        label   | invalidOperation          | diagnostic
        'field' | 'target.replicaz(0)'       | 'replicaz'
        'type'  | "target.replicas('many')" | 'replicas'
    }

    static Map<String, Object> model(int count) {
        [name: 'orders', namespace: 'test', image: 'example/orders:1',
         topics: (0..<count).collect { "orders-$it".toString() }]
    }

    static byte[] digest(Path path) {
        MessageDigest.getInstance('SHA-256').digest(Files.readAllBytes(path))
    }

    static List<Throwable> chain(Throwable failure) {
        List<Throwable> result = []
        for (Throwable current = failure; current != null; current = current.cause) result << current
        result
    }
}
