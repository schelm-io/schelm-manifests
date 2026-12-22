// SPDX-License-Identifier: Apache-2.0
package io.schelm.targetgen

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import spock.lang.Specification
import spock.lang.TempDir
import spock.lang.Unroll

import java.nio.file.Files
import java.nio.file.Path

/** Mutates pinned originals, then repins only deliberate schema changes to exercise the generator boundary. */
class GeneratorSpec extends Specification {
    static final ObjectMapper JSON = new ObjectMapper()
    static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory())
    static final String BUILTIN = 'kubernetes-v1.35.0-swagger.json'
    static final String CRD = 'kafkatopic-strimzi-1.3.0.yml'
    static final String DEPLOYMENT = 'io.k8s.api.apps.v1.Deployment'
    static final String SPEC = 'io.k8s.api.apps.v1.DeploymentSpec'
    static final String META = 'io.k8s.apimachinery.pkg.apis.meta.v1.ObjectMeta'

    @TempDir Path working
    Path root
    Path definitions
    Path selectionFile
    Map selection

    def setup() {
        root = Path.of(System.getProperty('targets.root'))
        definitions = Files.createDirectories(working.resolve('definitions'))
        for (String filename : [BUILTIN, CRD, 'kafkauser-strimzi-1.3.0.yml', 'sources.json']) {
            Files.copy(Path.of(System.getProperty('targets.definitions')).resolve(filename), definitions.resolve(filename))
        }
        selectionFile = working.resolve('selection.json')
        List kubernetes = JSON.readValue(root.resolve('bootstrap/kubernetes-selection.json').toFile(), Map).resources
        List strimzi = JSON.readValue(root.resolve('bootstrap/strimzi-selection.json').toFile(), Map).resources
        selection = [package: 'io.schelm.targetgen.probe', resources: kubernetes + strimzi]
    }

    def 'real pinned definitions produce reproducible nested contracts and distinct source selection generator identities'() {
        when:
        Path first = generate('first')
        Path second = generate('second')
        Map manifest = JSON.readValue(first.resolve('resources/META-INF/schelm/targets/manifest.json').toFile(), Map)
        Map<String, String> firstFiles = snapshot(first)

        then:
        firstFiles == snapshot(second)
        manifest.generator == 'schelm-selected-targets-java-v1'
        [manifest.generatorSourceSha256, manifest.selectionSha256, manifest.generatedContractSha256].every {
            it ==~ /[a-f0-9]{64}/
        }
        [manifest.generatorSourceSha256, manifest.selectionSha256, manifest.generatedContractSha256].toSet().size() == 3
        manifest.sources.collectEntries { [(it.file): it.sha256] } ==
            [(BUILTIN): TargetGenerator.sha(Files.readAllBytes(definitions.resolve(BUILTIN))),
             (CRD): TargetGenerator.sha(Files.readAllBytes(definitions.resolve(CRD))),
             ('kafkauser-strimzi-1.3.0.yml'): TargetGenerator.sha(Files.readAllBytes(definitions.resolve('kafkauser-strimzi-1.3.0.yml')))]
        manifest.selection.resources*.kind == ['Deployment', 'ConfigMap', 'Service', 'KafkaTopic', 'KafkaUser']
        manifest.coverage.any { it.path == '/Deployment/spec/template/spec/containers/*/ports/*/containerPort' }
        manifest.coverage.any { it.path == '/Deployment/spec' && it.excludedFields?.contains('progressDeadlineSeconds') }
        manifest.coverage.any { it.path == '/KafkaTopic/metadata' && it.explicitOverlaySource == BUILTIN }
        source(first, 'DeploymentSpecTemplateSpecContainersItemPortsItem').contains('Integer containerPortSlot')
        source(first, 'KafkaTopicSpec').contains('BigInteger partitionsSlot')
        source(first, 'Deployment').contains('apiVersion="apps/v1"')
        source(first, 'KafkaTopic').contains('kind="KafkaTopic"')
        source(first, 'DeploymentSpec').contains('Integer revisionHistoryLimitSlot')
        !source(first, 'DeploymentSpec').contains('progressDeadlineSecondsSlot')
        Files.readAllBytes(first.resolve('resources/META-INF/schelm/targets/' + BUILTIN)) == Files.readAllBytes(definitions.resolve(BUILTIN))
    }

    def 'resource identity has no authoring slots while same-named child properties are emitted'() {
        given:
        mutateBuiltin { doc ->
            doc.definitions[META].get('properties').put('kind', [type: 'string'])
            doc.definitions[META].get('properties').put('apiVersion', [type: 'string'])
        }
        def deployment = selection.resources.find { it.name == 'Deployment' }
        deployment.fields.metadata.putAll([kind: true, apiVersion: true])

        when:
        Path output = generate()

        then:
        !source(output, 'Deployment').contains('apiVersionSlot')
        !source(output, 'Deployment').contains('kindSlot')
        source(output, 'DeploymentMetadata').contains('apiVersionSlot')
        source(output, 'DeploymentMetadata').contains('kindSlot')
    }

    def 'scope comes from original CRD and qualified create operations including cluster resources'() {
        given:
        mutateCrd { it.spec.scope = 'Cluster' }
        selection.resources += [name: 'Namespace', source: BUILTIN,
            pointer: '/definitions/io.k8s.api.core.v1.Namespace', kind: 'Namespace', apiVersion: 'v1',
            scopePath: '/api/v1/namespaces', fields: [apiVersion: true, kind: true, metadata: [name: true]]]

        when:
        Path output = generate()

        then:
        source(output, 'Namespace').contains('scope=TargetResource.Scope.CLUSTER')
        source(output, 'KafkaTopic').contains('scope=TargetResource.Scope.CLUSTER')
        ['Deployment', 'ConfigMap', 'Service', 'KafkaUser'].every {
            source(output, it).contains('scope=TargetResource.Scope.NAMESPACED')
        }
    }

    @Unroll
    def 'CRD scope must be explicitly authoritative: #scope'() {
        given:
        mutateCrd { it.spec.scope = scope }

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('CRD spec.scope')
        !Files.exists(working.resolve('output'))

        where:
        scope << [null, '', 'Unknown', 'namespaced']
    }

    @Unroll
    def 'Swagger scope evidence must identify the selected create operation: #path'() {
        given:
        selection.resources[0].scopePath = path

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('scopePath')
        !Files.exists(working.resolve('output'))

        where:
        path << [null, '', '/apis/apps/v1/deployments',
            '/apis/apps/v1/namespaces/{namespace}/statefulsets',
            '/apis/apps/v1/namespaces/{namespace}/deployments/{name}']
    }

    def 'scope qualification requires the original namespace path parameter to be required'() {
        given:
        mutateBuiltin { doc ->
            def reference = doc.paths[selection.resources[0].scopePath].parameters.find { it.'$ref'?.startsWith('#/parameters/namespace-') }
            def parameter = doc.parameters[reference.'$ref'.substring('#/parameters/'.length())]
            assert parameter != null
            parameter.required = false
        }

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('scope path parameters must be required')
    }

    @Unroll
    def 'shared scope qualifier binds CRD scope to its selected identity: #field'() {
        given:
        Map selected = new LinkedHashMap(selection.resources.find { it.source == CRD })
        selected[field] = value
        def original = YAML.readTree(definitions.resolve(CRD).toFile())

        when:
        io.schelm.targets.tooling.OriginalResourceScope.read(original, JSON.valueToTree(selected))

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('CRD identity/version/schema pointer')

        where:
        field        | value
        'kind'       | 'Other'
        'apiVersion' | 'other.example/v1'
        'apiVersion' | 'kafka.strimzi.io/v999'
        'pointer'    | '/spec/versions/1/schema/openAPIV3Schema'
    }

    def 'an input digest mismatch fails before deriving contracts'() {
        given:
        Files.writeString(definitions.resolve(BUILTIN), Files.readString(definitions.resolve(BUILTIN)) + '\n')

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('Definition digest mismatch')
        failure.message.contains(BUILTIN)
        !Files.exists(working.resolve('output'))
    }

    def 'selection GVK must match the original resource identity'() {
        given:
        selection.resources[0].kind = 'StatefulSet'

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/definitions/' + DEPLOYMENT, 'GVK')
    }

    @Unroll
    def 'unsupported selected schema keyword #keyword fails at the original source and selected path'() {
        given:
        mutateBuiltin { it.definitions[SPEC][keyword] = value }

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec', keyword)

        where:
        keyword                           | value
        'allOf'                           | [[type: 'object']]
        'oneOf'                           | [[type: 'object']]
        'anyOf'                           | [[type: 'object']]
        'x-kubernetes-embedded-resource'  | true
        'unknown-selected-keyword'       | true
    }

    @Unroll
    def 'invalid selected reference #reference is rejected with the field path'() {
        given:
        mutateBuiltin {
            it.definitions[SPEC].get('properties').replicas = ['$ref': reference]
            if (reference == '#/definitions/Loop') it.definitions.Loop = ['$ref': reference]
        }

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec/replicas', fragment)

        where:
        reference                        | fragment
        '#/definitions/DoesNotExist'      | 'unresolved reference'
        '#/definitions/Loop'              | 'cyclic reference'
        'https://invalid/schema.json'     | 'unsupported/cyclic reference'
    }

    @Unroll
    def 'unqualified collection shape #label fails closed'() {
        given:
        mutateBuiltin { it.definitions[SPEC].get('properties').replicas = schema }
        when:
        generate()
        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec/replicas', fragment)
        where:
        label             | schema                                                                                    | fragment
        'numeric list'    | [type:'array', items:[type:'integer',format:'int32']]                                        | 'collection items unsupported'
        'union map'       | [type:'object', additionalProperties:['x-kubernetes-int-or-string':true]]                    | 'Map values supported'
        'numeric map'     | [type:'object', additionalProperties:[type:'integer',format:'int32']]                        | 'Map values supported'
        'nullable list'   | [type:'array', items:[type:'string',nullable:true]]                                          | 'collection items unsupported'
        'nullable map'    | [type:'object', additionalProperties:[type:'string',nullable:true]]                          | 'Map values supported'
    }

    def 'unknown selected field is not silently ignored'() {
        given:
        selection.resources[0].fields.spec.surprise = true

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec/surprise', 'selected field does not exist')
    }

    @Unroll
    def 'scalar selection #chosen fails instead of silently selecting the field'() {
        given:
        selection.resources[0].fields.spec.replicas = chosen

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec/replicas', fragment)

        where:
        chosen | fragment
        false  | 'selection must be true or an object'
        null   | 'selection must be true or an object'
        []     | 'selection must be true or an object'
        [:]    | 'scalar selection must be true'
    }

    @Unroll
    def 'unsupported integer format #format fails rather than inventing a JVM meaning'() {
        given:
        mutateBuiltin { it.definitions[SPEC].get('properties').replicas.format = format }

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec/replicas', fragment)

        where:
        format          | fragment
        'uint64'        | 'unsupported format'
        'date-time'     | 'unsupported integer format'
    }

    def 'a hybrid named and dynamic map is rejected instead of losing named-property rules'() {
        given:
        mutateBuiltin { it.definitions[META].get('properties').labels.put('properties', [special: [type: 'integer']]) }

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/metadata/labels', 'hybrid named properties')
    }

    def 'required original fields cannot be excluded from an owned object selection'() {
        given:
        selection.resources[0].fields.spec.remove('selector')

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec', 'required field excluded from selection: selector')
    }

    @Unroll
    def 'invalid generated root name #name is rejected before source emission'() {
        given:
        selection.resources[0].name = name

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/', fragment)

        where:
        name             | fragment
        '9Deployment'    | 'unsupported JVM identifier'
        'Deployment-Bad' | 'root name must be a JVM identifier'
        'class'          | 'unsupported JVM identifier'
    }

    def 'an explicit metadata overlay does not hide unsupported original CRD metadata'() {
        given:
        mutateCrd { it.spec.versions[0].schema.openAPIV3Schema.get('properties').metadata['x-kubernetes-embedded-resource'] = true }

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, CRD, '/KafkaTopic/metadata', 'x-kubernetes-embedded-resource')
    }

    def 'string enum wire tokens derive from the selected original definition'() {
        given:
        mutateBuiltin { it.definitions['io.k8s.api.apps.v1.DeploymentStrategy'].get('properties').type.enum = ['Recreate', 'RollingUpdate'] }

        when:
        Path output = generate()

        then:
        source(output, 'DeploymentSpecStrategyType').contains('@Struct.Name("Recreate") RECREATE')
        source(output, 'DeploymentSpecStrategyType').contains('@Struct.Name("RollingUpdate") ROLLING_UPDATE')
        source(output, 'DeploymentSpecStrategy').contains('DeploymentSpecStrategyType typeSlot')
    }

    @Unroll
    def 'type collision between #leftKind and #rightKind fails before changing existing generated output'() {
        given:
        Map left = collisionField(leftKind)
        Map right = collisionField(rightKind)
        mutateBuiltin { doc ->
            doc.definitions[SPEC].get('properties').put(leftName, left.schema)
            doc.definitions[SPEC].get('properties').put(rightName, right.schema)
        }
        selection.resources[0].fields.spec.put(leftName, left.selection)
        selection.resources[0].fields.spec.put(rightName, right.selection)
        Path output = Files.createDirectory(working.resolve('output'))
        Files.writeString(output.resolve('retained.txt'), 'previous successful generation')
        Map before = snapshot(output)

        when:
        generate()

        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec/' + rightName, 'generated type collision ' + collision)
        snapshot(output) == before

        where:
        leftKind | leftName   | rightKind | rightName  | collision
        'model'  | 'foo'      | 'model'   | 'Foo'      | 'DeploymentSpecFoo'
        'model'  | 'foo'      | 'enum'    | 'Foo'      | 'DeploymentSpecFoo'
        'enum'   | 'foo'      | 'model'   | 'Foo'      | 'DeploymentSpecFoo'
        'enum'   | 'foo'      | 'enum'    | 'Foo'      | 'DeploymentSpecFoo'
        'list'   | 'foo'      | 'model'   | 'fooItems' | 'DeploymentSpecFooItems'
        'model'  | 'fooItems' | 'list'    | 'foo'      | 'DeploymentSpecFooItems'
        'list'   | 'foo'      | 'enum'    | 'fooItems' | 'DeploymentSpecFooItems'
        'list'   | 'foo'      | 'list'    | 'Foo'      | 'DeploymentSpecFooItems'
    }

    @Unroll
    def 'root type #name cannot reuse a nested type wrapper companion or portable filename'() {
        given:
        Map duplicate = JSON.readValue(JSON.writeValueAsString(selection.resources[0]), Map)
        duplicate.name = name
        selection.resources.add(duplicate)
        when:
        generate()
        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/' + name, 'generated type collision ' + name)
        !Files.exists(working.resolve('output'))
        where:
        name << ['Deployment', 'DeploymentMetadata', 'DeploymentSpecTemplateSpecContainersItems', 'Deployment_DSL', 'deployment']
    }

    @Unroll
    def 'actual Builder operation #operation cannot belong to two selected fields'() {
        given:
        mutateBuiltin { it.definitions[SPEC].get('properties').put(field, [type:'string']) }
        selection.resources[0].fields.spec.put(field, true)
        if (mapName) {
            mutateBuiltin { it.definitions[SPEC].get('properties').put(mapName, [type:'object', additionalProperties:[type:'string']]) }
            selection.resources[0].fields.spec.put(mapName, true)
        }
        when:
        generate()
        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains(BUILTIN + '#/definitions/' + SPEC + '/properties/')
        failure.message.contains('generated operation collision ' + operation)
        !Files.exists(working.resolve('output'))
        where:
        field           | mapName        | operation
        'label'         | 'labels'       | 'label'
        'annotation'    | 'annotations'  | 'annotation'
        'matchLabel'    | 'matchLabels'  | 'matchLabel'
        'settingsEntry' | 'settings'     | 'settingsEntry'
        'nullReplicas'  | null           | 'nullReplicas'
        'omitReplicas'  | null           | 'omitReplicas'
        'replicasSlot'  | null           | 'replicasSlot'
        'emptyLabels'   | 'labels'       | 'emptyLabels'
    }

    def 'scalar and object fields do not reserve empty operations that are never emitted'() {
        given:
        mutateBuiltin { doc ->
            doc.definitions[SPEC].get('properties').put('emptyReplicas', [type:'string'])
            doc.definitions[SPEC].get('properties').put('emptyStrategy', [type:'string'])
        }
        selection.resources[0].fields.spec.put('emptyReplicas', true)
        selection.resources[0].fields.spec.put('emptyStrategy', true)
        when:
        Path output = generate()
        then:
        source(output, 'DeploymentSpec').contains('void emptyReplicas(String supplied)')
        source(output, 'DeploymentSpec').contains('void emptyStrategy(String supplied)')
        !source(output, 'DeploymentSpec').contains('void emptyReplicas()')
        !source(output, 'DeploymentSpec').contains('void emptyStrategy()')
        // The deliberate config(Map) / config(key,value) overload remains legal.
        source(output, 'KafkaTopicSpec').contains('void config(String key, Object supplied)')
    }

    def 'a finite field selection bounds traversal through a recursive original object definition'() {
        given:
        mutateBuiltin { doc ->
            doc.definitions.Node = [type:'object', properties:[value:[type:'string'], next:['$ref':'#/definitions/Node']]]
            doc.definitions[SPEC].get('properties').put('node', ['$ref':'#/definitions/Node'])
        }
        selection.resources[0].fields.spec.put('node', [value:true, next:[value:true]])
        when:
        Path output = generate()
        then:
        source(output, 'DeploymentSpecNode').contains('DeploymentSpecNodeNext nextSlot')
        source(output, 'DeploymentSpecNodeNext').contains('String valueSlot')
        !source(output, 'DeploymentSpecNodeNext').contains('nextSlot')
        !Files.exists(output.resolve('groovy/io/schelm/targetgen/probe/DeploymentSpecNodeNextNext.groovy'))
    }

    @Unroll
    def 'metadata overlay reference uses its actual original source and pointer: unsupported=#unsupported'() {
        given:
        selection.resources = [selection.resources.find { it.kind == 'KafkaTopic' }]
        mutateBuiltin { doc ->
            doc.definitions[META].get('properties').put('name', ['$ref':'#/definitions/OverlayName'])
            doc.definitions.OverlayName = unsupported ? [type:'string', unexpected:true] : [type:'string']
        }
        when:
        Path output
        Exception failure
        try { output = generate() } catch (IllegalArgumentException ex) { failure = ex }
        then:
        if (unsupported) {
            assert diagnostic(failure, BUILTIN, '/KafkaTopic/metadata/name', 'unexpected')
            assert failure.message.contains('schema ' + BUILTIN + '#/definitions/OverlayName')
            assert !failure.message.contains(CRD + '#')
        } else {
            assert failure == null
            Map manifest = JSON.readValue(output.resolve('resources/META-INF/schelm/targets/manifest.json').toFile(), Map)
            List fields = manifest.coverage.findAll { it.path.startsWith('/KafkaTopic/metadata/') }
            assert fields.every { it.source == BUILTIN && it.schemaPointer.startsWith('/definitions/') }
            assert fields.any { it.path == '/KafkaTopic/metadata/name' && it.schemaPointer == '/definitions/OverlayName' && it.schema }
            assert fields.any { it.path == '/KafkaTopic/metadata/name' && it.schemaPointer == '/definitions/' + META + '/properties/name' && it.reference }
            assert manifest.coverage.any { it.path == '/KafkaTopic/metadata' && it.source == CRD &&
                it.schemaPointer == '/spec/versions/0/schema/openAPIV3Schema/properties/metadata' && it.explicitOverlaySource == BUILTIN }
            assert source(output, 'KafkaTopicMetadata').contains(BUILTIN + '#/definitions/OverlayName')
        }
        where:
        unsupported << [false, true]
    }

    def 'metadata overlay cannot discard an original nullable constraint'() {
        given:
        selection.resources = [selection.resources.find { it.kind == 'KafkaTopic' }]
        mutateCrd { it.spec.versions[0].schema.openAPIV3Schema.get('properties').metadata.nullable = true }
        when:
        generate()
        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, CRD, '/KafkaTopic/metadata', 'metadata overlay requires an unconstrained object')
        failure.message.contains('schema ' + CRD + '#/spec/versions/0/schema/openAPIV3Schema/properties/metadata')
    }

    def 'scalar fields with the same capitalized getter are rejected before emission'() {
        given:
        mutateBuiltin { doc ->
            doc.definitions[SPEC].get('properties').put('foo', [type:'string'])
            doc.definitions[SPEC].get('properties').put('Foo', [type:'string'])
        }
        selection.resources[0].fields.spec.put('foo', true)
        selection.resources[0].fields.spec.put('Foo', true)
        when:
        generate()
        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/Deployment/spec/Foo', 'generated accessor collision getFoo')
        !Files.exists(working.resolve('output'))
    }

    def 'metadata overlay source must be hash-pinned even for a CRD-only selection'() {
        given:
        selection.resources = [selection.resources.find { it.kind == 'KafkaTopic' }]
        List pins = JSON.readValue(definitions.resolve('sources.json').toFile(), List)
        pins.removeAll { it.file == BUILTIN }
        JSON.writeValue(definitions.resolve('sources.json').toFile(), pins)
        assert Files.isRegularFile(definitions.resolve(BUILTIN))
        when:
        generate()
        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, CRD, '/KafkaTopic/metadata', 'metadata overlay source not pinned: ' + BUILTIN + '#/definitions/' + META)
        !Files.exists(working.resolve('output'))
    }

    private static Map collisionField(String kind) {
        switch (kind) {
            case 'model': return [schema:[type:'object', properties:[value:[type:'string']]], selection:[value:true]]
            case 'enum': return [schema:[type:'string', enum:['a','b']], selection:true]
            case 'list': return [schema:[type:'array', items:[type:'string']], selection:true]
            default: throw new IllegalArgumentException(kind)
        }
    }

    def 'core GVK and grouped GVK retain exact API versions and core mismatch diagnoses'() {
        when:
        Path output = generate()
        then:
        source(output, 'ConfigMap').contains('apiVersion="v1"')
        source(output, 'Service').contains('apiVersion="v1"')
        source(output, 'Deployment').contains('apiVersion="apps/v1"')
        when:
        selection.resources.find { it.kind == 'Service' }.apiVersion = '/v1'
        generate('bad')
        then:
        def failure = thrown(IllegalArgumentException)
        diagnostic(failure, BUILTIN, '/definitions/io.k8s.api.core.v1.Service', 'GVK')
    }

    @Unroll
    def 'IntOrString spelling #schema preserves typed Builder operations and explicitly defers Struct input'() {
        given:
        mutateBuiltin { it.definitions[SPEC].get('properties').replicas = schema }
        when:
        Path output = generate()
        then:
        source(output, 'DeploymentSpec').contains('IntOrString replicasSlot')
        source(output, 'DeploymentSpec').contains('@Builder.Method @Struct.Ignore void replicas(Integer supplied)')
        source(output, 'DeploymentSpec').contains('@Builder.Method @Struct.Ignore void replicas(String supplied)')
        where:
        schema << [[type:'string', format:'int-or-string'],
                   ['x-kubernetes-int-or-string':true],
                   ['x-kubernetes-int-or-string':true, anyOf:[[type:'integer'],[type:'string']]]]
    }

    def 'CEL rules and all their metadata are retained with original provenance and explicit enforcement limit'() {
        given:
        def rules = [[rule:'self.partitions > 0', message:'positive', reason:'FieldValueInvalid', optionalOldSelf:true]]
        mutateCrd { it.spec.versions[0].schema.openAPIV3Schema.get('properties').spec['x-kubernetes-validations'] = rules }
        when:
        Path output = generate()
        Map manifest = JSON.readValue(output.resolve('resources/META-INF/schelm/targets/manifest.json').toFile(), Map)
        then:
        def entry = manifest.coverage.find { it.path == '/KafkaTopic/spec' && it.retainedCelRules }
        entry.retainedCelRules == rules
        entry.source == CRD
        entry.schemaPointer == '/spec/versions/0/schema/openAPIV3Schema/properties/spec'
        entry.celEnforcement.contains('not evaluated')
        entry.offlineOnlyOrUnimplemented.contains('x-kubernetes-validations')
    }

    def 'token-derived enum names survive ordering and reject normalization collisions'() {
        given:
        mutateBuiltin { it.definitions[SPEC].get('properties').paused = [type:'string',enum:['fast-mode','slowMode','class','123','values']] }
        when:
        Path first = generate('enum-first')
        then:
        ['FAST_MODE','SLOW_MODE','CLASS','TOKEN_123','TOKEN_VALUES'].every { source(first, 'DeploymentSpecPaused').contains(it) }
        !source(first, 'DeploymentSpecPaused').contains(' V0')
        when:
        mutateBuiltin { it.definitions[SPEC].get('properties').paused.enum = ['values','123','class','slowMode','fast-mode'] }
        Path reordered = generate('enum-reordered')
        then:
        source(reordered, 'DeploymentSpecPaused').contains('@Struct.Name("fast-mode") FAST_MODE')
        when:
        mutateBuiltin { it.definitions[SPEC].get('properties').paused.enum = ['fast-mode','fast_mode'] }
        generate('collision')
        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('enum token identifier collision')
    }

    def 'list members describe their owning property with bounded workload overrides'() {
        when:
        Path output = generate()
        then:
        source(output, 'DeploymentSpecTemplateSpecVolumesItems').contains("members = 'volume'")
        source(output, 'DeploymentSpecTemplateSpecInitContainersItems').contains("members = 'initContainer'")
        source(output, 'DeploymentSpecTemplateSpecContainersItemVolumeMountsItems').contains("members = 'volumeMount'")
        source(output, 'DeploymentSpecTemplateSpecContainersItemCommandItems').contains("members = 'commandItem'")
        source(output, 'KafkaUserSpecAuthorizationAclsItems').contains("members = 'acl'")
    }

    private Path generate(String name = 'output') {
        JSON.writeValue(selectionFile.toFile(), selection)
        Path output = working.resolve(name)
        TargetGenerator.main([definitions.toString(), selectionFile.toString(), output.toString(),
                              [root.resolve('bootstrap/src/main/java'), root.resolve('tooling/library-metadata/src/main/java')]*.toString().join(File.pathSeparator)] as String[])
        output
    }

    private void mutateBuiltin(Closure change) {
        Map doc = JSON.readValue(definitions.resolve(BUILTIN).toFile(), Map)
        change(doc)
        JSON.writeValue(definitions.resolve(BUILTIN).toFile(), doc)
        repin(BUILTIN)
    }

    private void mutateCrd(Closure change) {
        Map doc = YAML.readValue(definitions.resolve(CRD).toFile(), Map)
        change(doc)
        YAML.writeValue(definitions.resolve(CRD).toFile(), doc)
        repin(CRD)
    }

    private void repin(String filename) {
        List pins = JSON.readValue(definitions.resolve('sources.json').toFile(), List)
        pins.find { it.file == filename }.sha256 = TargetGenerator.sha(Files.readAllBytes(definitions.resolve(filename)))
        JSON.writeValue(definitions.resolve('sources.json').toFile(), pins)
    }

    private static boolean diagnostic(Throwable failure, String source, String path, String fragment) {
        assert failure.message.contains('schema ' + source + '#')
        assert failure.message.contains('(selected ' + path + ')')
        assert failure.message.contains(fragment)
        true
    }

    private static String source(Path output, String name) {
        Files.readString(output.resolve('groovy/io/schelm/targetgen/probe/' + name + '.groovy'))
    }

    private static Map<String, String> snapshot(Path directory) {
        Map<String, String> result = new TreeMap<>()
        Files.walk(directory).withCloseable { paths ->
            paths.filter { Files.isRegularFile(it) }.forEach {
                result[directory.relativize(it).toString()] = TargetGenerator.sha(Files.readAllBytes(it))
            }
        }
        result
    }
}
