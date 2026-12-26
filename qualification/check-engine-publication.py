# SPDX-License-Identifier: Apache-2.0
"""Exercise the Manifests build against two separately staged Engine publications."""

import argparse
import hashlib
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
from pathlib import Path
import subprocess
from threading import Thread
import tomllib
from urllib.parse import unquote
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
MODULES = ('base', 'kubernetes', 'strimzi')
ARTIFACTS = tuple(f'schelm-manifests-{module}' for module in MODULES)
SUPPORT = 'schelm-target-support'
OVERRIDE = 'schelmQualificationEngineVersion'
REMOTE_TASK = 'publishMavenJavaPublicationToQualificationControlRepository'


class MavenReceiver(BaseHTTPRequestHandler):
    def record(self, payload):
        path = unquote(self.path)
        self.server.requests.append((self.command, path, hashlib.sha256(payload).hexdigest()))
        return path

    def do_GET(self):
        self.record(b'')
        self.send_response(404)
        self.end_headers()

    def do_PUT(self):
        payload = self.rfile.read(int(self.headers['Content-Length']))
        self.server.uploads[self.record(payload)] = payload
        self.send_response(201)
        self.end_headers()

    def log_message(self, _format, *_args):
        pass


def check_metadata(pom, module, artifact, version, engine):
    expected = {SUPPORT: engine}
    if artifact != ARTIFACTS[0]:
        expected[ARTIFACTS[0]] = version
    model = ElementTree.fromstring(pom)
    assert model.findtext('{*}version') == version, artifact
    assert {node.findtext('{*}artifactId'): node.findtext('{*}version')
            for node in model.findall('{*}dependencies/{*}dependency')
            if node.findtext('{*}groupId') == 'io.schelm'} == expected, artifact
    metadata = json.loads(module)
    assert metadata['component']['version'] == version, artifact
    variants = {variant['name']: variant for variant in metadata['variants']}
    for name in ('apiElements', 'runtimeElements'):
        assert {dependency['module']: dependency['version']['requires']
                for dependency in variants[name]['dependencies']
                if dependency['group'] == 'io.schelm'} == expected, (artifact, name)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('ordinary_repository', type=Path)
    parser.add_argument('qualification_repository', type=Path)
    parser.add_argument('qualification_engine_version')
    parser.add_argument('new_evidence_directory', type=Path)
    parser.add_argument('--reference-branch')
    parser.add_argument('--offline', action='store_true')
    args = parser.parse_args()
    ordinary = args.ordinary_repository.resolve()
    qualification = args.qualification_repository.resolve()
    evidence = args.new_evidence_directory.resolve()
    pin = tomllib.loads((ROOT / 'gradle/libs.versions.toml').read_text())['versions']['schelm-engine']
    candidate = args.qualification_engine_version
    if ordinary == qualification or pin == candidate:
        parser.error('Supply separate stages and an Engine version different from the pin.')
    for repository, engine in ((ordinary, pin), (qualification, candidate)):
        if not (repository / 'io/schelm' / SUPPORT / engine / f'{SUPPORT}-{engine}.jar').is_file():
            parser.error(f'Stage Engine {engine} in {repository} first.')
    evidence.mkdir()
    wrapper = [str(ROOT / 'gradlew'), '--console=plain', '--max-workers=2']
    if args.reference_branch:
        wrapper.append(f'-PreferenceBranch={args.reference_branch}')

    def run(label, *options, succeeds=True, uses_http=False):
        offline = ['--offline'] if args.offline and not uses_http else []
        result = subprocess.run(wrapper + offline + list(options), cwd=ROOT, text=True,
                                stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        (evidence / f'{label}.log').write_text(result.stdout)
        assert (result.returncode == 0) == succeeds, label
        return result.stdout

    version = run('manifests-version', '-q', ':printVersion').strip()
    ordinary_options = (f'-Dmaven.repo.local={ordinary}', f'-PschelmEngineVersion={candidate}')
    candidate_options = (f'-Dmaven.repo.local={qualification}', f'-P{OVERRIDE}={candidate}')
    for label, repository, engine, options in (
            ('ordinary', ordinary, pin, ordinary_options),
            ('qualification', qualification, candidate, candidate_options)):
        run(f'{label}-stage', *options, 'publishToMavenLocal')
        for artifact in ARTIFACTS:
            base = repository / 'io/schelm' / artifact / version / f'{artifact}-{version}'
            check_metadata(Path(f'{base}.pom').read_bytes(), Path(f'{base}.module').read_bytes(),
                           artifact, version, engine)
            insight = run(f'{label}-{artifact}-compile', *options, f':{artifact}:dependencyInsight',
                          '--configuration', 'compileClasspath', '--dependency', SUPPORT)
            assert f'io.schelm:{SUPPORT}:{engine}\n' in insight and 'FAILED' not in insight, artifact

    ambient = evidence / 'ambient-maven-local.gradle'
    ambient.write_text("System.setProperty('maven.repo.local', System.getProperty('qualification.ambientRepository'))\n")
    output = run('implicit-local-rejected', '-I', str(ambient),
                 f'-Dqualification.ambientRepository={qualification}', f'-P{OVERRIDE}={candidate}',
                 '--continue', 'publishToMavenLocal', succeeds=False)
    assert output.count('Stage a differing Manifests Engine in an isolated Maven repository') == len(ARTIFACTS)

    init = evidence / 'loopback-maven.gradle'
    init.write_text('''gradle.beforeProject { project ->
    project.pluginManager.withPlugin('maven-publish') {
        project.publishing.repositories.maven {
            name = 'QualificationControl'
            url = project.providers.systemProperty('qualification.receiver').get()
            allowInsecureProtocol = true
        }
    }
}
''')
    tasks = [f':{artifact}:{REMOTE_TASK}' for artifact in ARTIFACTS]
    with ThreadingHTTPServer(('127.0.0.1', 0), MavenReceiver) as receiver:
        Thread(target=receiver.serve_forever, daemon=True).start()
        options = ('-I', str(init), f'-Dqualification.receiver=http://127.0.0.1:{receiver.server_port}/')
        try:
            for label, selection in (
                    ('ordinary', ordinary_options),
                    ('identical', (*ordinary_options, f'-P{OVERRIDE}={pin}')),
                    ('differing', candidate_options)):
                receiver.requests, receiver.uploads = [], {}
                output = run(f'{label}-http', *options, *selection, '--continue', *tasks,
                             succeeds=label != 'differing', uses_http=True)
                (evidence / f'{label}-requests.json').write_text(json.dumps(receiver.requests, indent=2))
                if label == 'differing':
                    assert not receiver.requests, receiver.requests
                    assert output.count('Maven repository publication requires the committed Manifests Engine pin.') == len(tasks)
                    continue
                for artifact in ARTIFACTS:
                    base = f'/io/schelm/{artifact}/{version}/{artifact}-{version}'
                    check_metadata(receiver.uploads[f'{base}.pom'], receiver.uploads[f'{base}.module'],
                                   artifact, version, pin)
                    assert receiver.uploads[f'{base}.jar'][:2] == b'PK', base
        finally:
            receiver.shutdown()
    print(f'{version}: all three publications passed default, override and loopback checks')


if __name__ == '__main__':
    main()
