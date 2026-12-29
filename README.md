# ScHelm manifests

The Manifests product publishes three modules from this repository under one
version and release lifecycle. Choose the artifacts that own the target roots
your Application uses. Each artifact owns a disjoint set of JVM packages.

| Module | Maven artifact | JVM package | Maintained roots |
| --- | --- | --- | --- |
| [Base](libraries/base) | `io.schelm:schelm-manifests-base` | `io.schelm.manifests.base.metadata` | None |
| [Kubernetes](libraries/kubernetes) | `io.schelm:schelm-manifests-kubernetes` | `kubernetes.workload`, `kubernetes.configuration`, `kubernetes.networking`, `kubernetes.rbac` under `io.schelm.manifests` | Deployment, ConfigMap, Service, Ingress, ServiceAccount, Role, RoleBinding |
| [Strimzi](libraries/strimzi) | `io.schelm:schelm-manifests-strimzi` | `strimzi.topic`, `strimzi.user` under `io.schelm.manifests` | KafkaTopic, KafkaUser |

The separate [Java consumer](integration/java-consumer) compiles against the
finished Base, Kubernetes and Strimzi JARs and executes original Groovy RenderScripts. The generic
target support and YAML backend are published by the
[ScHelm engine](https://github.com/schelm-io/schelm).

## Contract, provenance and identities

The [Kubernetes pins](libraries/kubernetes/definitions/sources.json) and
[Strimzi pins](libraries/strimzi/definitions/sources.json) record original URLs
and SHA-256 digests for Kubernetes **v1.35.0** Swagger and Strimzi **1.3.0**
KafkaTopic and KafkaUser CRDs. The selected CRD version is
`kafka.strimzi.io/v1`. The unmodified originals and their upstream Apache 2.0
license texts ship in the binaries and sources. Base and Strimzi also embed the same
Kubernetes snapshot and license for ObjectMeta provenance. Kubernetes and
Strimzi both export the same-version Base dependency. The concrete resources
retain their own metadata wrappers and root-specific schema pointers. Base
publishes the shared four-field value and has an empty root selection. Ordinary metadata recording and output
validation check the local original bytes.

The maintained [Base contract](libraries/base/src/main/resources/META-INF/schelm/targets/contract.json),
[Kubernetes contract](libraries/kubernetes/src/main/resources/META-INF/schelm/targets/contract.json)
and [Strimzi contract](libraries/strimzi/src/main/resources/META-INF/schelm/targets/contract.json)
record sources, field selection, selected/excluded scope, schema pointers,
ObjectMeta enrichment, restrictions and bootstrap lineage. It is descriptive
library provenance, not a public schema IR or runtime input converter. Update
this description when a future maintained-source change changes the contract.

Strimzi metadata is an unconstrained object in the original CRD. The library
explicitly enriches it with selected fields from the pinned Kubernetes
ObjectMeta definition. Coverage separates target paths from the original
`source` and `schemaPointer`, including referenced fields. Original CRD validation
continues to use the unmodified CRD. This enrichment and the library's intentional
field subset do not claim full Kubernetes/CRD support.

The target JAR contains `META-INF/schelm/targets/`:

- `contract.json` and exact original definition bytes describe source authority,
  scope and, for the two root modules, historical seed lineage;
- `manifest.json` records the **maintained Groovy and Java source digest**, the
  contract file digest and compiled public ABI digest, plus upstream identities
  and root-module bootstrap identities;
- `abi.json` records sorted actual public compiled signatures, generic parents,
  baseline versions and their SHA-256.

The small Java metadata recorder belongs to the library build. It hashes sorted
source paths relative to `src/main` and their file digests, including
`groovy/` and `java/`. It reads compiled classes to record the ABI. The bootstrap's
generator, selection and generated-source digests identify the historical seed, not the
current maintained source/library contract. GVK, original snapshot, seed lineage,
maintained source and compiled ABI are separate identities. These fingerprints
are not a general compatibility checker, dependency resolver or multi-version
isolation policy. The host uses one explicitly pinned target set.

Each root's required `@TargetResource.scope` declares `NAMESPACED` or `CLUSTER`
alongside GVK and the original snapshot digest. The target library owns this
intrinsic metadata. Type the render call with the selected class and author its
payload. Typed projection writes both root identity keys in lexical wire order.
The ordinary metadata recorder verifies the compiled annotation against the hash-pinned original.
CRDs provide `spec.scope`, qualified by group, kind, version and schema pointer.
For Swagger, the contract selects the original create operation in `scopePath`;
its GVK, body/response references, API route and required path parameters qualify
scope. This does not infer scope from GVK or an object's namespace. Optional
bootstrap uses the same build-only check and emits the mandatory annotation.
Conflicting Group/Kind scopes across selected versions fail registration; final
artifact duplicate checks still run after postprocessing.

## Authoring

The [authoring style guide](docs/authoring-style.md) covers Deployment Pod
identity, serialized ConfigMap data and conventions for Builder APIs.

[`examples/10-resources.render.groovy`](integration/examples/10-resources.render.groovy)
shows a local projection, nested conditions/loops, Deployment and zero/one/five
KafkaTopics. Ordinary Klum blocks use the maintained types:

```groovy
import io.schelm.manifests.kubernetes.workload.Deployment
Map source = model
String resourceName = source.name
render(Deployment) {
    metadata { name resourceName; emptyAnnotations() }
    spec {
        replicas 0
        paused false
        selector { matchLabel 'app', resourceName }
        template {
            metadata { label 'app', resourceName }
            spec { containers { container { name 'app'; image 'example/app:1' } } }
        }
    }
}
```

The [Java host](integration/java-consumer/src/main/java/io/schelm/targets/example/KubernetesRenderHost.java)
registers exact target classes and public factories explicitly:

```java
new TargetCatalog.Registration<>(Deployment.class,
    body -> Deployment.Create.With(body), backend::render)
```

Its overload accepts a caller-supplied library ClassLoader, checks target and
RenderScript identities and passes that context to compilation. Tests supply a
compiled helper through that context and edit local projection/render code
without rebuilding the target JAR, verifying code source and unchanged JAR hash.
This is trusted ordinary compilation, without sandbox or classloader isolation
claims. Capture bound inputs lexically before entering Builders. The example's
source input remains unchanged; arbitrary scripts retain normal mutation powers.

## Presence, scalars and copy

`TargetWire.presence(target, wireName)` reads the public Presence getter for
the bean property named in the field's `@TargetField` descriptor. Logical getters return null for both
ABSENT and NULL. A field derives Presence when its payload represents every
supported state. A null slot means ABSENT and a nonnull slot means VALUE,
including false, zero, an empty string, or an explicitly created empty object
or list group. Fields store a marker when a supported whole-field NULL, a
direct Map's empty storage, or an implicit payload must also be distinguished
from ABSENT.

Use the logical Builder operations and `copyFrom(completedDonor)` for
snapshot copying. Physical slot and marker names are implementation details
outside the ScHelm authoring contract, including keys in `copyFrom(Map)` and
`Create.With(Map)`. The framework can reach some physical keys. The resulting
behavior depends on the storage representation.

| Operation | Retained state / finished output |
| --- | --- |
| Unset optional field / `omit<Field>()` | ABSENT; key omitted |
| Nullable setter null / `null<Field>()` | NULL; key emitted with null |
| `replicas 0`, `paused false` | VALUE; exact zero/false |
| Whole-map setter / `empty<Field>()` | VALUE; replacement Map including `{}` |
| Singular map entry | VALUE; upsert one key |
| List block / re-entered block | VALUE; create / append owned child Builders |
| `empty<Field>()` for a list | VALUE; replace with `[]` |
| `copyFrom(completedDonor)` | Copy the selected snapshot including empty/absent/null; later edits preserve the donor |

Actual selected Deployment/KafkaTopic fields reject null. The separately authored
semantic fixture qualifies real nullable fields and enum/external-name behavior
without modifying upstream schemas. Preserved-unknown JSON subtrees may contain
nested nulls. Copy uses public Klum `ALWAYS_REPLACE` annotations. Immutable scalar
envelopes retain nested JSON collections inside Klum-owned outer Maps; logical
getters and the wire helper expose immutable JSON Maps/Lists. This preserves
copy behavior without private runtime hooks or a KlumAST fork.

Unformatted integers use `BigInteger`; int32/int64 destinations use checked
Integer/Long conversion. Generated typed/Number Builder operations accept Byte,
Short, Integer, Long and BigInteger, and reject out-of-range values and
BigDecimal/Float/Double, including mathematically integral `1.0`. Checks apply
to the number received: direct `replicas 4294967296G` rejects; caller-performed
`intValue()`, `as Integer` or other casts may already have lost precision.
This is no general Map/Struct/YAML coercion contract. Dynamic JSON trees require
acyclic string-keyed Maps/Lists, finite standard numbers, strings, booleans or
null. Arbitrary objects/closures/cycles and null values in typed string Maps fail.
The backend reads annotated selected fields rather than arbitrary Groovy properties.

## Maintained support matrix

The module contracts above list supported fields and original pointers. The
optional [bootstrap selections](bootstrap) are disposable authoring inputs. Their flat seed packages do not describe the maintained package layout.

| Target / area | Maintained fields |
| --- | --- |
| All resource metadata | name, namespace, labels, annotations; Strimzi uses explicit pinned ObjectMeta enrichment |
| Deployment | apiVersion/kind; replicas, revisionHistoryLimit, paused; strategy.type and rollingUpdate.maxSurge/maxUnavailable; selector.matchLabels/matchExpressions; template labels; restartPolicy, serviceAccountName |
| Containers and initContainers | Same maintained Container type: name/image/imagePullPolicy; command/args; ports name/containerPort/protocol; env name/value and valueFrom.secretKeyRef name/key/optional; resources requests/limits quantity maps; volumeMounts name/mountPath/subPath/readOnly |
| Volumes | name; ConfigMap and Secret references with optional/defaultMode and selected key/path/mode items; emptyDir.medium; persistentVolumeClaim claimName/readOnly |
| Probes | readiness/liveness/startup: HTTP path/port/scheme/host/headers, TCP port/host, exec command; initialDelaySeconds, periodSeconds, timeoutSeconds, successThreshold, failureThreshold |
| Container securityContext | runAsUser/runAsGroup/runAsNonRoot, privileged, allowPrivilegeEscalation, readOnlyRootFilesystem, capabilities.add/drop |
| Pod securityContext | runAsUser/runAsGroup/runAsNonRoot, fsGroup, fsGroupChangePolicy |
| Affinity | Node required/preferred terms (matchExpressions/matchFields key/operator/values, weight); Pod affinity/anti-affinity required/preferred terms (labelSelector matchLabels/matchExpressions, namespaces, topologyKey, weight) |
| ConfigMap | apiVersion/kind, metadata, data, binaryData (base64 strings), immutable |
| Service | apiVersion/kind, metadata; spec type, selector, ports name/port/targetPort/protocol/nodePort/appProtocol, clusterIP, externalTrafficPolicy, sessionAffinity, publishNotReadyAddresses |
| KafkaTopic | apiVersion/kind, metadata; topicName/partitions/replicas; dynamic JSON-like config |
| KafkaUser | apiVersion/kind, metadata; authentication type and password.valueFrom.secretKeyRef name/key; simple authorization with ACL resource type/name/patternType, operations and host |
| JVM wire checks | Selected required presence, nullability, scalar/collection types, enum wire names and root GVK |
| Ingress (`networking.k8s.io/v1`) | Metadata; class, optional default Service backend, host and HTTP paths, pathType, Service port name or number, TLS hosts and Secret name |
| ServiceAccount (`v1`) | Metadata; token automount and image pull Secret names |
| Role (`rbac.authorization.k8s.io/v1`) | Metadata; rules with API groups, resources, resource names and verbs |
| RoleBinding (`rbac.authorization.k8s.io/v1`) | Metadata; role reference and subject kind, API group, name and namespace |
| Independent offline checks | Finished YAML against the unchanged pinned original definitions; Draft4 assertions with nullable/IntOrString dialect translation |
| Retained, not locally enforced | CEL, formats/defaults, Kubernetes topology/patch semantics and other server rules; no general admission/defaulting/conversion engine |

Env valueFrom sources other than secretKeyRef, projected/CSI volumes, tolerations, resource
claims, lifecycle hooks, gRPC probes, seccomp/SELinux/Windows security, namespace
selectors and arbitrary extra kinds/fields remain outside this bounded set.
Original schemas can contain constraints on excluded fields; their retention
does not make those fields authorable or their constraints locally executable.

Local validation covers structure and presence only. The Builders keep quantity spellings as given
(`'250m'`, `'1'`), distinguish absent, `false`/`true` and empty values (for example `optional`
and `emptyRequests()`), and the wire check rejects a missing required key such as `secretKeyRef.key`.
Kubernetes still owns the semantic rules, for example that requests cannot exceed limits, quantity
grammar, or that a nonempty `env.value` cannot be combined with `valueFrom`.

### IntOrString and structured input

`IntOrString` in `target-support` is an immutable int32-or-String value, not an
arbitrary Object field. It supports the built-in `format: int-or-string` spelling
and the CRD `x-kubernetes-int-or-string: true` spelling, including the canonical
`anyOf: [{type: integer}, {type: string}]` pair. Ordinary Builders accept
`targetPort 8080`, `targetPort 'http'` and explicit `IntOrString.of(...)`.
Integral JVM Number inputs are checked before narrowing; fractional/floating
values, overflow, Boolean, Map and List inputs reject. A numeric String remains
a String, including `'8080'`; emitted YAML preserves that scalar distinction.

The original public KlumAST 4.2.1 baseline rejected Integer/String overloads
with the same structured external name as a collision. The current 4.3.0-rc.1
milestone offers explicitly marked alternatives, but their adoption for targets
is separate work; this target API retains the exclusions below. No current
in-repository production target consumer requires union `FromStruct` input:
targets are built by ordinary Builders in RenderScripts. Application and
Environment Model `FromStruct` loading is a separate boundary.

Union Struct input is therefore **deferred**. All IntOrString value-setting
Builder overloads explicitly carry `@Struct.Ignore`; `targetPort`, and the removed
`targetPortNumber` / `targetPortString` workaround names, reject in `FromStruct`
and `applyStruct`. Supplying both former arms rejects in either input order.
The ordinary overloaded Builder API and typed wire representation remain intact.
There is no private converter, Object payload or dependency upgrade.

### Curated shared Kubernetes types

Production sources share explicitly chosen upstream semantic types, reducing
131 maintained Groovy files to **85**. `Probe`, `HTTPGetAction`, `ExecAction`,
`TCPSocketAction`, `HTTPHeader`, `NodeSelectorTerm`, `NodeSelectorRequirement`,
`PodAffinityTerm`, `WeightedPodAffinityTerm`, `LabelSelector`,
`LabelSelectorRequirement` and `KeyToPath` each have one maintained implementation.
Other workload types use the natural pinned Kubernetes names such as `PodSpec`,
`Container`, `Volume` and `ServicePort`. List scopes retain their member operations.

This is manual maintained-source curation, not automatic structural deduplication.
`NodeSelectorRequirement` and `LabelSelectorRequirement` remain separate upstream
types, as do `PodAffinity` and `PodAntiAffinity`. The resource/template metadata
subsets retain their separate curation. The shared `LabelSelector` exposes the
already-maintained matchExpressions subset at Deployment.selector as well as
at pod-affinity selectors. Existing authored output remains byte-for-byte fixed
by the five-kind workload fixture; no field is populated implicitly by sharing.

Shared field annotations name the exact original definition pointer rather than
an arbitrary first resource usage. `contract.json` separately retains selected
resource-path coverage and records the maintained semantic-type mappings. Each
owner still carries its own field presence and Klum-owned payload; copy, append,
empty/reset and omission retain their previous contracts. The bootstrap remains
path-derived and optional; no generator redesign or generated-base hierarchy
is involved.

### Names and retained CEL

Bootstrap enum names derive from tokens: split ASCII camel boundaries, replace
non-ASCII-alphanumeric runs with `_`, trim separators and uppercase with
`Locale.ROOT`. Numeric-leading names and `VALUES`, `VALUE_OF`, `META_CLASS` receive
`TOKEN_`. Empty identifiers or normalization collisions reject explicitly;
there are no ordinal or source-order suffixes. `@Struct.Name` retains the exact
external token. Reordering schema tokens cannot change a token's constant name.
The existing curated KafkaUser enums/string methods remain maintained APIs.

List Builder groups use these bounded member overrides: containers→container,
initContainers→initContainer, ports→port, env→entry, volumes→volume,
volumeMounts→volumeMount, httpHeaders→header, items→item, acls→acl,
operations→operation. Other properties use `<property>Item`, for example
`command { commandItem 'sh' }`, `drop { dropItem 'ALL' }`, and
`matchExpressions { matchExpressionsItem { ... } }`. Each list has its own
Builder group. Root/property/slot/accessor/operation collisions reject during
bootstrap. IntOrString scalar-union Struct input remains explicitly excluded.

Selected `x-kubernetes-validations` rules and all rule attributes are retained
verbatim in coverage with source and schema pointer; the exact original schema
bytes are also packaged. In the selected KafkaUser authentication schema this
includes the TLS validity/renewal CEL rules. Neither JVM rendering nor Python
JSON Schema validation evaluates CEL. The bootstrap manifest explicitly marks
that enforcement boundary. Server admission remains authoritative; a passing
local check does not establish server acceptance. No CEL engine is added.

[`examples/workload.render.groovy`](integration/examples/workload.render.groovy) authors all
five target kinds and exercises the new workload fields. It is a technical
projection fixture, not an Application/Supplier domain contract. The packaged
CLI regression uses the existing Order Domain projections for ConfigMap and
Strimzi resources and adds Deployment/Service against the same selected target
JAR. It validates the finished output independently against the original pins.

Compiler negatives qualify actual public contracts, not editor completion or
navigation. The [Order CLI journey](https://github.com/schelm-io/schelm/blob/main/examples/order/RENDER-JOURNEY.md) explicitly selects this
library. The [artifact and check API](https://github.com/schelm-io/schelm/blob/main/modules/runtime/ARTIFACTS.md)
provides explicit paths, bundles and final-YAML duplicate checking.
Native presence support is tracked separately in
[klum-ast#1111](https://github.com/klum-dsl/klum-ast/issues/1111); it is not required
for this library and introduces no KlumAST change here.

## Prepare editor inputs

Run `./gradlew :prepareIde` with the isolated Maven repository from the
build commands below. The root Takt lifecycle runs the
existing compiler tasks for Base, Kubernetes and Strimzi and produces the
compiled models and KlumAST Builders. Run the lifecycle explicitly when
needed for your IDE.

## Normal verification

Select a Java 21 JDK. Put checksum-verified kubeconform v0.7.0 on the PATH
inherited by Gradle, or pass `-PschelmKubeconform=/absolute/path/to/kubeconform`.
Create a Python environment from the engine's
[validator requirements](https://github.com/schelm-io/schelm/blob/main/qualification/yaml-validation-requirements.txt)
and set `SCHELM_TARGETS_PYTHON` to that environment's Python. From this
repository's root, stage the Engine version pinned by `schelm-engine` in
[the version catalog](gradle/libs.versions.toml). Use the Engine checkout
whose Wrapper reports that version with `:printVersion`. For an admitted
detached revision, pass Takt's `-PreferenceBranch` on the corresponding
Wrapper invocation.

```sh
engine=/absolute/schelm-at-pinned-version
repo="$(mktemp -d)"
"$engine/gradlew" -p "$engine" "-Dmaven.repo.local=$repo" publishToMavenLocal
./gradlew "-Dmaven.repo.local=$repo" clean build
```

The normal checks exercise maintained types, provenance, the separate Java
consumer and original-schema positive and negative controls. The engine's
[full qualification](https://github.com/schelm-io/schelm/blob/main/docs/agents/validation.md)
also checks Packages built from these artifacts.

The ordinary Manifests publication uses the catalog's exact Engine version.
Each library records its Engine support dependency in its POM and Gradle
module metadata. A cold remote consumer requires the pinned Engine artifacts
to be published separately. Until then, stage them from source as above.

### Qualify a different Engine

Build the candidate Engine with its own Wrapper and stage its finished
artifacts in a separate repository. Use the same checkout and branch context
to query its version and publish it.

```sh
candidate=/absolute/candidate-schelm
qualification_repo="$(mktemp -d)"
candidate_version="$("$candidate/gradlew" -p "$candidate" -q :printVersion)"
"$candidate/gradlew" -p "$candidate" "-Dmaven.repo.local=$qualification_repo" publishToMavenLocal
./gradlew "-Dmaven.repo.local=$qualification_repo" \
  "-PschelmQualificationEngineVersion=$candidate_version" check publishToMavenLocal
```

Qualification stages keep the actual Engine dependency in both metadata
formats and share the Manifests Git-derived version for that checkout.
Archive the stages and their Engine selections separately. A differing
selection permits native `publishToMavenLocal` only with an explicit
isolated absolute path supplied as `-Dmaven.repo.local=...` on the command line. Native `publish` to a configured
Maven repository requires the committed selection.

With Python 3.11 or newer, run the [publication check](qualification/check-engine-publication.py)
against the two pre-staged repositories. It checks all three libraries'
compile selections, both metadata formats and the native Maven publication
tasks against a loopback receiver.

```sh
python3 qualification/check-engine-publication.py \
  "$repo" "$qualification_repo" "$candidate_version" /absolute/new-publication-results
```

### Dependency policy and lock updates

The version catalog also declares Groovy, KlumAST and Spock. Java 21 is the
toolchain. The root Takt `:printVersion` task reports the common Manifests
publication version from this repository's Git history.
Native Gradle locks preserve third-party versions, including those used by
the separate Java consumer of the finished target JARs.

The private Java consumer, metadata tool and optional bootstrap use the
Jackson BOM over `[2.23.0,2.24)`. The BOM owns the module versions and
their strict locks pin the selected patch. Jackson remains scoped to these
private graphs. KlumAST's compiler and
plugin versions remain a coordinated engine-compatible train.

Use the Java 21 Wrapper and the same isolated Maven repository as the build
above. To refresh existing locks within policy, pass
`--update-locks group:module` to the affected projects' `dependencies` tasks.
Use `--write-locks` when declarations or configurations change. Include
`-Pbootstrap :bootstrap:dependencies` when changing the opt-in tool's graph.
Use `buildEnvironment --write-locks` for changes to plugin requests. The
buildscript lockfile captures the plugin marker and implementation classpath
alongside the explicit plugin version. Review every changed lock and run the
normal checks against the pinned engine publications.

### Hosted Renovate

The [Renovate configuration](renovate.json) groups routine Gradle updates and
SHA-pinned GitHub Actions updates in a Monday 06:00–11:00 Europe/Berlin window.
It caps open bot PRs at two and disables automerge. Approve Gradle Wrapper,
major, Jackson BOM, KlumAST, Groovy and Spock proposals through the Dependency
Dashboard. Check that KlumAST's compiler and convention plugin are both
available at the same version and compatible with the selected Engine. The
Groovy rule also tracks the catalog value used by the convention DSL.

The Gradle manager proposes declaration updates. Use the
[lock update procedure](#dependency-policy-and-lock-updates) to add project and
buildscript lock changes before accepting an update. Include the optional
bootstrap graph when its dependencies change. Scheduled lock maintenance is
disabled. The ordinary Engine pin remains a maintainer decision and ScHelm
development coordinates are excluded from autonomous updates.

The Gradle Wrapper manager handles Wrapper files separately. Verify the
distribution URL and checksum, scripts and Wrapper JAR on each candidate.
Regenerate incomplete Wrapper or lock changes with the staged Engine inputs
before running the normal checks.

## Optional bootstrap tool

```sh
./gradlew "-Dmaven.repo.local=$repo" -Pbootstrap :bootstrap:test :bootstrap:bootstrapTargets
```

The default [Kubernetes selection](bootstrap/kubernetes-selection.json) seeds
candidate native types. Select [Strimzi](bootstrap/strimzi-selection.json) with
`-PbootstrapSelection=strimzi-selection.json` to seed CRD types in their own JVM
package. Each invocation replaces the disposable output. To follow the Ingress workflow from
[issue #3](https://github.com/schelm-io/schelm-manifests/issues/3), use the
[core selection](bootstrap/core-targets.json):

```sh
./gradlew "-Dmaven.repo.local=$repo" -Pbootstrap \
  -PbootstrapSelection=core-targets.json :bootstrap:bootstrapTargets
```

Inspect the candidate Groovy and generated manifest in
`build/bootstrap-targets/`. The selection pins the namespaced create operation,
schema pointer and field subset. Inspect the reference and required-field
records before curating. The maintained Ingress reuses `IngressBackend`,
`IngressServiceBackend` and `ServiceBackendPort` between rules and the default
backend. Its list scopes expose `rule`, `path`, TLS `entry` and `host`. Apply
curation in `libraries/kubernetes/src/main/groovy` and update that module's
contract. A subsequent bootstrap only replaces the disposable output.

```sh
./gradlew "-Dmaven.repo.local=$repo" check publishToMavenLocal
```

The [core RenderScript](integration/examples/core-targets.render.groovy) runs
against the finished target JARs. It connects a Deployment and Service to an
Ingress and uses a ServiceAccount with a Role and RoleBinding in the same
namespace. It exercises structural output against the pinned originals.
Kubernetes admission, routing, effective RBAC and deployment are outside these
checks. Ingress resource backends, legacy ServiceAccount `secrets`, and RBAC
non-resource rules are outside the maintained slice. Service backend ports use
the original object with separate `name` and `number` fields. Kubernetes
admission checks their mutual exclusivity. Token issuance and projected
service-account token volumes are outside this slice.

See the [Engine Package authoring guide](https://github.com/schelm-io/schelm/blob/main/docs/adopter-journey/package-authoring.md)
for selecting central and Supplier-owned target libraries.

## YAML bundles and final-content duplicate checks

`YamlBundle` and `KubernetesDuplicateCheck` are Java format adapters in `backend`
(`schelm-target-yaml`); neither loads maintained target classes. See the
[generic host/check API](https://github.com/schelm-io/schelm/blob/main/modules/runtime/ARTIFACTS.md) and compiled Java host's
`finalizeArtifacts` method. Normal `check` runs these tests along with the
unchanged original-schema regressions; no generator opt-in is involved.

YAML bundling accepts the bare media type `application/yaml` case-insensitively,
consistent with the generic artifact contract accepting mixed-case type/subtype.
Standalone metadata retains its spelling; bundles emit `application/yaml`. A
member may contain one or many documents, including explicit `---` starts, `...` ends and their comments.
A member with an implicit first document receives a `---` prefix. An explicit
first marker is retained without inserting an extra empty document. Every
member's full original text/comments is retained in declared order. If missing,
a final LF is added before the next member or stream end; existing CRLF is
retained. A safe parse of members and the final stream verifies equal document
counts and values. Boundary-sensitive values such as an unterminated clipped
block scalar fail if adding a newline would change them; supply suitable explicit
endings instead. This is concatenation with verification, never parse/reserialize.
Standalone content is untouched even when this bundle policy would reject it.

Empty/comment-only bundle members, malformed YAML, duplicate mapping keys,
aliases, directives, explicit timestamp/binary/pairs tags and unknown/custom tags
fail with member position and parser cause. Other standard safe YAML scalar/collection tags are
accepted. Binary/pairs representations are excluded rather than compared using
JVM array identity.

Both bundle equivalence and duplicate checking use the same scalar interpretation:
SnakeYAML's safe YAML 1.1 booleans/nulls/numbers, with implicit date/timestamp
scalars retained as their original strings rather than Java dates. Quoted
scalars remain strings. Thus `metadata.name: 2026-11-25` and the quoted spelling
identify the same resource, and nested date-shaped values retain their text.
Explicit `!!timestamp` is outside this small supported subset; quote such values
instead. No general dialect switch or schema-dependent scalar coercion is added.

The reference is Kubernetes' [YAML-to-JSON path](https://github.com/kubernetes/apimachinery/blob/v0.35.0/pkg/util/yaml/decoder.go),
which [uses sigs.k8s.io/yaml v1.6.0](https://github.com/kubernetes/apimachinery/blob/v0.35.0/go.mod).
Its [YAML 1.1 conversion](https://github.com/kubernetes-sigs/yaml/blob/v1.6.0/yaml.go)
uses go-yaml v2, whose [untyped timestamp decoding retains lexical strings](https://github.com/yaml/go-yaml/blob/v2.4.3/decode.go).
The small [scalar corpus](integration/java-consumer/src/test/resources/yaml-scalars/input.yaml)
and [expected JSON](integration/java-consumer/src/test/resources/yaml-scalars/expected.json) were
also checked locally with `sigs.k8s.io/yaml` v1.4.0 `YAMLToJSONStrict`, whose
vendored v2 decoder has the same timestamp behavior. This external comparison
adds no Go dependency to normal builds. The regression covers dates (including
an invalid calendar date used as a name), timestamp text, quoted scalars,
booleans, ordinary decimal/hex/octal numbers, fractions/exponents, null and
nested collections. This is not full go-yaml dialect emulation: exotic numeric
forms, non-string mapping keys and tag coercions are not compatibility guarantees;
quote ambiguous values and keep Kubernetes schema validation separate.

The [ownership postprocessor](https://github.com/schelm-io/schelm/blob/main/modules/runtime/POSTPROCESSING.md) deliberately
parse/reserializes resource contributions before artifact formation. It reparses
its emitted stream with this same infrastructure and rejects any unsupported
emission or unequal transformed document values. The shared `ManifestYaml` emitter
uses double-quoted String values with the qualified literal-block exception below.
Its mapping-representation hook requests
plain style only for String keys matching `[A-Za-z_][A-Za-z0-9_./-]*` that the
library Resolver also identifies as String, excluding Kubernetes' additional
`y`/`n` Boolean spellings. Other keys retain double quotation. This produces
conventional field/annotation/label keys without trusting default key emission
or implementing a full scalar resolver; digit-leading and unusual keys remain
conservatively quoted. SnakeYAML can consider plain `0o10` a string while
Kubernetes decodes it as integer 8. The focused
[string ConfigMap](integration/java-consumer/src/test/resources/yaml-scalars/strings-configmap.yaml)
and [oracle JSON](integration/java-consumer/src/test/resources/yaml-scalars/strings-configmap.json)
cover octal/binary/hex, boolean/null/numeric/scientific and date/timestamp-like
strings and ambiguous keys. Normal tests validate emitted YAML with kubeconform
v0.7.0's bundled `sigs.k8s.io/yaml v1.4.0` decoder and exact string enums/required
key sets, including octal-key collision and scalar-type negative controls.
Actual number/Boolean/null types, readable keys, deterministic fresh emission and
byte-idempotence also have focused controls. NEL is now correctly escaped rather than normalized to LF;
NUL strings emitted as unsupported `!!binary` remain rejected. Ordinary multiline
strings and Unicode line/paragraph separators have passing controls. This guard preserves the bounded value contract while comments and
presentation are intentionally discarded. Both ownership and duplicate checking
exclude exactly the core `v1/List` envelope, not unrelated groups' kind `List`.

### Readable multiline String output

`TargetYamlBackend`, the generic `KubernetesYamlRenderer` used by class renderers,
and ownership use the same existing SnakeYAML emitter. Strings containing real
LF characters automatically request literal block style when they contain no
other line separators, tabs or controls. SnakeYAML chooses indentation and
chomping from the value: no final LF uses `|-`, one final LF normally uses `|`,
and multiple final LF use `|+`. Leading whitespace or LF-only values can require
an explicit indentation indicator such as `|2+`. Whitespace layout unsuitable
for a block (including trailing spaces) falls back to double quotation. Empty
and single-line Strings remain quoted. Mapping keys never use block style.
Each emitted document has explicit `---` and `...` boundaries. The end marker
protects trailing block LF from document readers that trim surrounding whitespace,
including kubeconform's reader. It is a deliberate presentation-only change in
the fixed workload outputs.

For example, ConfigMap data stays ordinary String data:

```yaml
data:
  application.yaml: |-
    server:
      port: 8080
    logging:
      level: INFO
  notes.txt: |
    First line
    Second line
```

The embedded `application.yaml` is not parsed or merged. Literal backslash+n is
not a line break. CR/CRLF, NEL, Unicode line/paragraph separators and tabs stay
quoted/escaped so YAML line-break normalization cannot change them. No folded
style, renderer hints, annotations, wrapper Models, text substitution or new
parser dependency is needed. A bounded explicit hint was considered but would
need propagation through ownership while providing no benefit for this qualified
content-based policy. Comments and original author layout are still discarded.

Standalone serializers escape nonprintable Strings rather than converting them
to binary; ownership retains its existing failure for values it would emit as
unsupported `!!binary` (including NUL). Shared acyclic Map/List objects expand
as values, without generated aliases; cyclic output data fails explicitly.
Groovy GStrings remain text. The class renderer emits complete document streams
without trimming trailing value LF. Ownership's exact-value guard, identity and
duplicate checks and publication atomicity remain in place.

`YamlScalarSpec` checks the zero/one/multiple-final-LF, indentation, whitespace,
separator, Unicode, unusual-key and escaped-text corpus with the real Kubernetes
decoder and exact String enums before and after ownership/bundling. Class-renderer
controls retain stream order and trailing LF. `ExecutableJarSpec` qualifies a
neutral Spring-like ConfigMap and another multiline text through ordinary Script
inputs, ownership, bundling, executable stdout and file publication. Changing
`level: INFO` to `level: DEBUG` changes exactly one emitted line and the intended
String value; exact decoder enums qualify both versions offline. No hash algorithm
or inner configuration semantics are changed.

Any future optional KlumYaml output adapter must preserve these exact String and
mapping-key guarantees through final re-emission, including value-dependent
chomping, explicit indentation when needed, safe quoted fallback for non-LF
separators, and decoder-qualified final artifacts. This is a consumer requirement,
not adoption or qualification of an upstream KlumYaml artifact.

Parser limits use SnakeYAML's bounded default limits. These restrictions apply
to the duplicate checker too. Comments remain literal output text; this adds no
target field/item-comment authoring API.

The duplicate checker examines **every document in every final artifact**,
including literal YAML and multi-document bundles. Each document must be one
resource mapping with nonblank string apiVersion, kind and metadata.name.
The core `apiVersion: v1`, `kind: List` envelope is always UNCHECKABLE/UNSUPPORTED_LIST,
even with a metadata.name and caller-supplied scope; its items are not inspected.
There is no List expansion or kind-name suffix heuristic. `generateName`, missing
identities and unknown scope are also UNCHECKABLE, never guessed successes. It is an identity check, not Kubernetes
schema/name/format validation. Existing original-schema checks remain separate.

The supported identity is `(API group, kind, effective namespace, metadata.name)`;
API version is deliberately ignored, so the same kind/name in two served
versions collides. `Inputs.maintainedTargets(defaultNamespace)` explicitly declares
apps/Deployment and kafka.strimzi.io/KafkaTopic namespaced, independent of the
registered target classes. A caller can instead supply a complete `Map<GroupKind,
Scope>` for its known kinds, including core-group (`""`) cluster-scoped kinds.
This is a bounded group/kind identity approximation, not a REST resource mapper,
CRD alias resolver, schema catalog or cluster discovery.

An explicit nonblank namespace wins for namespaced objects; otherwise a caller
must supply defaultNamespace. An explicit empty string (`namespace: ""`) is
unspecified and also uses that supplied default for namespaced resources; it
never guesses `default`. Missing default/scope is UNCHECKABLE. Null, non-string
and nonempty whitespace-only namespace values remain UNCHECKABLE. A
cluster-scoped resource accepts an omitted or empty namespace; an actual
nonempty namespace is a VIOLATION. This follows the [ObjectMeta namespace contract](https://kubernetes.io/docs/reference/kubernetes-api/definitions/object-meta-v1-meta/),
with deployment-specific defaulting supplied explicitly by the caller.
Unknown media types, non-resource/empty documents and an empty YAML stream are UNCHECKABLE. A completely
empty artifact snapshot is valid. Malformed YAML is a VIOLATION with the actual
parser cause; valid YAML using unsupported aliases/directives/tags is
UNCHECKABLE/UNSUPPORTED_YAML when our policy detects it. SnakeYAML can reject
input before those policy events are available (for example an undefined tag
handle or a YAML 2.0 directive), and its parser/constructor limits can also fail.
Such exceptions remain VIOLATION/INVALID_YAML with their original cause; the
code is not a universal claim that the input is invalid in every YAML parser.
No elaborate parser-exception classifier is provided. Any violation or
uncheckable finding blocks requireValid.

Duplicate findings retain all occurrences, final artifact/document positions
and known original member origins. Unicode before a bundled document does not
shift its member provenance. Caller-rewritten content without valid precise
spans conservatively retains all declared origins. No source lines are invented.
Operations can call the same checker after independent postprocessing.

## Bounded Order additions

The Order projection uses ConfigMap (selected ObjectMeta and
string data) and KafkaUser (selected ObjectMeta, SCRAM authentication/password
Secret reference, simple authorization, ACL resource type/name/pattern, operation
tokens and host). Scalar enum setters and the finite `KafkaUserAclOperation`
enum preserve the selected CRD token sets. They retain the same Presence contract,
public Builder/copy and backend contracts. This paragraph describes the Order
projection subset; the maintained workload superset is listed above. Neither
claims a full Kubernetes/Strimzi API.

The Strimzi module records and embeds the exact KafkaUser 1.3.0 original. `contract.json.orderJourney.coverage` records original field
pointers; unconstrained Strimzi metadata is explicitly enriched with pinned
ObjectMeta fields. Those original Order additions were maintained directly;
`orderJourney` records that slice. The `bootstrap` record still identifies the
original Deployment/KafkaTopic seed. The maintained sources include later curation.

Normal `check` adds real-JAR ConfigMap/KafkaUser factory/copy/backend cases and
four original-schema negative controls. The engine’s
`:schelm-cli:checkPublishedPackages` task validates ten rendered Order documents
against these same original definitions. The artifact runner publishes the engine
and manifest JARs into its isolated Maven repository before building the independent Order
Package. The CLI carries support/backend, while the descriptor selects the
concrete target-library JAR explicitly.

For complete current Package/executable qualification use the single
[qualification path](https://github.com/schelm-io/schelm/blob/main/docs/agents/validation.md).
The YAML backend/checks depend on API/support; the separate Script consumer and
PackageScripts adapter explicitly depend on runtime execution.

## Source license headers

`./gradlew spotlessCheck` checks the Apache-2.0 SPDX header on maintained Java,
Groovy and Gradle sources. Use `./gradlew spotlessApply` to add it. Spotless
applies only the header step. Build outputs, the Gradle Wrapper, original
definitions, data and documentation are outside this check. The published
binary and sources JARs both carry the original definitions, upstream license
texts and provenance.

## Analysis and coverage

CI collects JaCoCo coverage from the existing maintained-library tests, the
independent consumer tests that use the finished target JAR, and the Java
process that records library metadata. The report covers the maintained
Groovy Schemas and handwritten Java metadata tooling. Separate fixtures,
pinned upstream definitions, generated output, and the opt-in bootstrap
build are outside the production source scope. Generated AST bodies can
affect the JaCoCo counters attributed to their owning Groovy source files.

The report step reads the completed executions and publishes a
`manifests-coverage` artifact with the exact Manifests and Engine revisions.
Original-schema validation and the published consumer assertions remain
separate evidence of product behavior.

The SonarQube Cloud project uses CI-based analysis and the bound project's
GitHub OIDC identity. The authentication step runs after qualification with
its short-lived token scoped to the scanner step. Analysis is advisory. On
main the scanner uses the qualified revision. A same-repository PR targeting
main is eligible when its head tree matches the qualified merge tree and the
fetched target matches the PR event. Fork and Dependabot PRs use the
same reusable qualification job with `contents: read` and without OIDC
permission. They still publish coverage artifacts. The artifact includes the scan revision and
scanner task receipt when available.
