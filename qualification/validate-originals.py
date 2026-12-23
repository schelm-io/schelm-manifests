#!/usr/bin/env python3
"""Offline output checks against ORIGINAL snapshots; never consume generator coverage/IR."""
import copy
import hashlib
import json
from pathlib import Path
import sys

import yaml
from jsonschema import Draft4Validator

ROOT = Path(__file__).resolve().parents[1]
KUBERNETES = ROOT / 'libraries/kubernetes/definitions'
STRIMZI = ROOT / 'libraries/strimzi/definitions'
for directory in [KUBERNETES, STRIMZI]:
    for pin in json.loads((directory / 'sources.json').read_text()):
        assert hashlib.sha256((directory / pin['file']).read_bytes()).hexdigest() == pin['sha256'], pin['file']
swagger = json.loads((KUBERNETES / 'kubernetes-v1.35.0-swagger.json').read_text())
crd = yaml.safe_load((STRIMZI / 'kafkatopic-strimzi-1.3.0.yml').read_text())
version = next(v for v in crd['spec']['versions'] if v['name'] == 'v1')


def dialect(node):
    """Only OpenAPI nullable/IntOrString translation; retain all ordinary assertions.

    Kubernetes-specific extensions (including CEL/topology) are not evaluated by
    JSON Schema. No generated selection participates in this independent check.
    """
    if isinstance(node, list):
        return [dialect(value) for value in node]
    if not isinstance(node, dict):
        return node
    result = {key: dialect(value) for key, value in node.items()}
    if node.get('nullable') and isinstance(node.get('type'), str):
        result['type'] = [node['type'], 'null']
    if node.get('x-kubernetes-int-or-string') or node.get('format') == 'int-or-string':
        result.pop('type', None)
        result['anyOf'] = [{'type': 'integer'}, {'type': 'string'}]
    return result


user_crd = yaml.safe_load((STRIMZI / 'kafkauser-strimzi-1.3.0.yml').read_text())
user_version = next(v for v in user_crd['spec']['versions'] if v['name'] == 'v1')

schemas = {
    'Service': dialect({'$ref': '#/definitions/io.k8s.api.core.v1.Service', 'definitions': swagger['definitions']}),
    'Deployment': dialect({'$ref': '#/definitions/io.k8s.api.apps.v1.Deployment',
                           'definitions': swagger['definitions']}),
    'KafkaTopic': dialect(version['schema']['openAPIV3Schema']),
    'ConfigMap': dialect({'$ref': '#/definitions/io.k8s.api.core.v1.ConfigMap', 'definitions': swagger['definitions']}),
    'KafkaUser': dialect(user_version['schema']['openAPIV3Schema']),
}
for kind, group in {'Ingress': 'networking.v1', 'ServiceAccount': 'core.v1',
                    'Role': 'rbac.v1', 'RoleBinding': 'rbac.v1'}.items():
    schemas[kind] = dialect({'$ref': f'#/definitions/io.k8s.api.{group}.{kind}', 'definitions': swagger['definitions']})
validators = {kind: Draft4Validator(schema) for kind, schema in schemas.items()}
if len(sys.argv) == 3 and sys.argv[1] == '--order-journey':
    count = 0
    for environment in ['test', 'prod']:
        documents = list(yaml.safe_load_all((Path(sys.argv[2]) / (environment + '.yaml')).read_text()))
        assert [d['kind'] for d in documents] == ['ConfigMap', 'KafkaTopic', 'KafkaTopic', 'KafkaTopic', 'KafkaUser']
        for document in documents:
            validators[document['kind']].validate(document)
            count += 1
    print(f'Packaged CLI original-schema validation passed: {count} Order documents (test/prod)')
    sys.exit(0)

if len(sys.argv) == 3 and sys.argv[1] == '--kafka-access-journey':
    count = 0
    output = Path(sys.argv[2])
    files = [output / 'test.yaml', output / 'prod.yaml'] + sorted(output.glob('sharing-*.yaml'))
    assert len(files) == 8, files
    for file in files:
        documents = list(yaml.safe_load_all(file.read_text()))
        assert [d['kind'] for d in documents] == ['ConfigMap', 'KafkaTopic', 'KafkaTopic', 'KafkaUser']
        for document in documents:
            validators[document['kind']].validate(document)
            count += 1
    print(f'Neutral Kafka CLI original-schema validation passed: {count} documents; CEL not evaluated')
    sys.exit(0)

if len(sys.argv) == 3 and sys.argv[1] == '--workload-journey':
    documents = list(yaml.safe_load_all(Path(sys.argv[2]).read_text()))
    assert [d['kind'] for d in documents] == ['ConfigMap', 'KafkaTopic', 'KafkaTopic', 'KafkaTopic', 'KafkaUser', 'Deployment', 'Service']
    for document in documents:
        validators[document['kind']].validate(document)
    print('Packaged CLI expanded-workload original-schema validation passed: 7 documents; CEL not evaluated')
    sys.exit(0)


seen = {}
positive = 0
for file in sorted((ROOT / 'integration/java-consumer/build/rendered').glob('topics-*/*.yaml')):
    document = yaml.safe_load(file.read_text())
    validators[document['kind']].validate(document)
    seen.setdefault(document['kind'], document)
    positive += 1
assert positive == 9 and set(seen) == {'Deployment', 'KafkaTopic'}, f'Expected nine real host outputs, got {positive}'

for file in sorted((ROOT / 'integration/java-consumer/build/rendered/order-targets').glob('*.yaml')):
    document = yaml.safe_load(file.read_text())
    validators[document['kind']].validate(document)
    seen[document['kind']] = document
assert {'ConfigMap', 'KafkaUser'} <= set(seen)

workload = {}
for file in sorted((ROOT / 'integration/java-consumer/build/rendered/workload').glob('*.yaml')):
    document = yaml.safe_load(file.read_text())
    validators[document['kind']].validate(document)
    workload[document['kind']] = document
assert set(workload) == {'Deployment', 'Service', 'ConfigMap', 'KafkaTopic', 'KafkaUser'}

for style in ('explicit', 'external', 'native'):
    file = ROOT / f'integration/java-consumer/build/rendered/pod-identity/{style}.yaml'
    validators['Deployment'].validate(yaml.safe_load(file.read_text()))

for style in ('explicit', 'typed'):
    file = ROOT / f'integration/java-consumer/build/rendered/volume-provider/{style}.yaml'
    validators['Deployment'].validate(yaml.safe_load(file.read_text()))

core = {}
for file in sorted((ROOT / 'integration/java-consumer/build/rendered/core-targets').glob('*.yaml')):
    document = yaml.safe_load(file.read_text())
    validators[document['kind']].validate(document)
    core[document['kind']] = document
assert list(core) == ['Deployment', 'Service', 'Ingress', 'ServiceAccount', 'Role', 'RoleBinding']
for kind in ['Ingress', 'ServiceAccount', 'Role', 'RoleBinding']:
    seen[kind] = core[kind]

negative = 0

def rejects(kind, document, keyword, path):
    global negative
    errors = list(validators[kind].iter_errors(document))
    assert any(e.validator == keyword and list(e.absolute_path) == path for e in errors), (
        kind, keyword, path, [(e.validator, list(e.absolute_path), e.message) for e in errors])
    negative += 1


def changed(kind, mutate, keyword, path):
    document = copy.deepcopy(seen[kind])
    mutate(document)
    rejects(kind, document, keyword, path)


changed('Deployment', lambda d: d['spec'].pop('selector'), 'required', ['spec'])
changed('Deployment', lambda d: d['spec'].__setitem__('replicas', '0'), 'type', ['spec', 'replicas'])
changed('Deployment', lambda d: d['spec'].__setitem__('replicas', None), 'type', ['spec', 'replicas'])
changed('Deployment', lambda d: d['spec']['template']['spec']['containers'][0]['ports'][0].__setitem__('containerPort', '8080'),
        'type', ['spec', 'template', 'spec', 'containers', 0, 'ports', 0, 'containerPort'])
changed('KafkaTopic', lambda d: d['spec'].__setitem__('partitions', 0), 'minimum', ['spec', 'partitions'])
changed('KafkaTopic', lambda d: d['spec'].__setitem__('replicas', 32768), 'maximum', ['spec', 'replicas'])
changed('KafkaTopic', lambda d: d['spec'].__setitem__('config', []), 'type', ['spec', 'config'])

changed('ConfigMap', lambda d: d['data'].__setitem__('COUNT', 0), 'type', ['data', 'COUNT'])
changed('KafkaUser', lambda d: d['spec']['authentication'].__setitem__('type', 'none'), 'enum', ['spec', 'authentication', 'type'])
changed('KafkaUser', lambda d: d['spec']['authorization']['acls'][0].__setitem__('operations', ['Unknown']), 'enum', ['spec', 'authorization', 'acls', 0, 'operations', 0])
changed('KafkaUser', lambda d: d['spec']['authentication']['password']['valueFrom']['secretKeyRef'].__setitem__('name', 3), 'type', ['spec', 'authentication', 'password', 'valueFrom', 'secretKeyRef', 'name'])

# Validate the actual new fields independently of maintained annotations and generator metadata.
for kind in ['Deployment', 'Service']:
    seen[kind] = workload[kind]
for invalid in [True, {}, []]:
    changed('Service', lambda d: d['spec']['ports'][0].__setitem__('targetPort', invalid), 'anyOf', ['spec', 'ports', 0, 'targetPort'])
    changed('Deployment', lambda d: d['spec']['template']['spec']['containers'][0]['readinessProbe']['httpGet'].__setitem__('port', invalid),
            'anyOf', ['spec', 'template', 'spec', 'containers', 0, 'readinessProbe', 'httpGet', 'port'])
# Both integer and string arms remain positive after parsing YAML.
for value in [8080, 'http', '8080']:
    document = copy.deepcopy(workload['Service'])
    document['spec']['ports'][0]['targetPort'] = value
    validators['Service'].validate(document)
changed('Deployment', lambda d: d['spec']['template']['spec']['volumes'][0].pop('name'), 'required', ['spec','template','spec','volumes',0])
changed('Deployment', lambda d: d['spec']['template']['spec']['containers'][0]['volumeMounts'][0].pop('mountPath'), 'required', ['spec','template','spec','containers',0,'volumeMounts',0])
changed('Deployment', lambda d: d['spec']['template']['spec']['securityContext'].__setitem__('runAsNonRoot','true'), 'type', ['spec','template','spec','securityContext','runAsNonRoot'])
changed('Deployment', lambda d: d['spec']['template']['spec']['initContainers'][0].pop('name'), 'required', ['spec','template','spec','initContainers',0])
changed('Deployment', lambda d: d['spec']['template']['spec']['affinity']['nodeAffinity']['requiredDuringSchedulingIgnoredDuringExecution'].pop('nodeSelectorTerms'), 'required', ['spec','template','spec','affinity','nodeAffinity','requiredDuringSchedulingIgnoredDuringExecution'])

changed('Ingress', lambda d: d['spec']['rules'][0]['http']['paths'][0].pop('pathType'),
        'required', ['spec', 'rules', 0, 'http', 'paths', 0])
changed('ServiceAccount', lambda d: d.__setitem__('automountServiceAccountToken', 'false'),
        'type', ['automountServiceAccountToken'])
changed('Role', lambda d: d['rules'][0].pop('verbs'), 'required', ['rules', 0])
changed('RoleBinding', lambda d: d.pop('roleRef'), 'required', [])

# A clearly separate authored fixture proves genuine nullable/enum semantics.
fixture = yaml.safe_load((ROOT / 'libraries/kubernetes/src/testDefinitions/semantic-probe.yml').read_text())
validators['SemanticProbe'] = Draft4Validator(dialect(fixture['spec']['versions'][0]['schema']['openAPIV3Schema']))
semantic_path = ROOT / 'libraries/kubernetes/build/rendered/semantic.json'
semantic = json.loads(semantic_path.read_text())
validators['SemanticProbe'].validate(semantic)
assert semantic['spec']['nullable'] is None and semantic['spec']['count'] > 2**63
bad = copy.deepcopy(semantic); bad['spec']['mode'] = 'V0'
rejects('SemanticProbe', bad, 'enum', ['spec', 'mode'])
bad = copy.deepcopy(semantic); bad['spec'].pop('enabled')
rejects('SemanticProbe', bad, 'required', ['spec'])
bad = copy.deepcopy(semantic); bad['spec']['count'] = -1
rejects('SemanticProbe', bad, 'minimum', ['spec', 'count'])
print(f'Original-schema validation passed: {positive} existing host YAML documents + ConfigMap/KafkaUser + three Pod-identity variants + two volume-provider variants + six core resources + nullable fixture; {negative} negative controls')
