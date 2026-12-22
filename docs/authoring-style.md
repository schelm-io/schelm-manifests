# Authoring style

Use the smallest operation that expresses the author's intent. Keep the
wire-level setters available for explicit control over selection, presence and
replacement. Use a typed Builder method for a local operation owned by one
resource or child. Keep naming, organization policy and resource composition
in the Application renderer or Supplier.

## Typed resource identity

A typed render call selects a concrete Schema. Its directly declared
`@TargetResource` supplies the emitted root `apiVersion` and `kind`.
Builders expose payload such as `metadata`, `data` and `spec`. Nested fields
such as `roleRef.kind` and `subjects[*].kind` are ordinary payload. Generic
Tree resources supply their own `apiVersion`, `kind` and scope.

| Identity | Authority |
| --- | --- |
| JVM Target | Exact concrete class, its public factory and defining JAR |
| Kubernetes resource type and representation | Group, version, kind and scope |
| Physical Kubernetes resource | Group, kind, effective namespace and name. The API version is deliberately ignored. |

An annotated Supplier specialization declares the same GVK, scope and
original-file digest as each annotated ancestor. This Stage 1 restriction
supports the current same-definition specializations. The digest covers the
whole pinned original file. The selected definition pointer and emitted
schema are qualified separately. A base Deployment and a Supplier Deployment
with the same physical identity fail the final bundle's duplicate check.

A [finished Supplier and Application Package example](https://github.com/schelm-io/schelm/blob/main/integration/external-producers/README.md#supplier-target-inheritance)
renders a Supplier Deployment and a maintained ConfigMap through their typed
entry points.

## Match a Deployment's Pod labels

Call `matchPodLabels` inside the Deployment's `spec` block when the same
identity should select the Pods and label the Pod template. Use individual
`label` calls for decoration before or after the helper. The native method is
available on the typed Spec Builder and can be called directly in its
`DELEGATE_ONLY` closure.

### Native Builder method

```groovy
import io.schelm.manifests.kubernetes.workload.Deployment

Map<String, String> identity = [app: 'inventory', component: 'web']
render(Deployment) {
    metadata { name 'inventory' }
    spec {
        template { metadata { label 'track', 'stable' } }
        matchPodLabels(identity)
        template {
            metadata { label 'version', '1.2.0' }
            spec { containers { container { name 'app'; image 'example/inventory:1' } } }
        }
    }
}
```

All three callers on this page render this same Deployment. The comparison
checks parsed values, so YAML key order and quoting can vary.

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: inventory
spec:
  selector:
    matchLabels: {app: inventory, component: web}
  template:
    metadata:
      labels: {track: stable, app: inventory, component: web, version: '1.2.0'}
    spec:
      containers:
        - name: app
          image: example/inventory:1
```

Pass a nonempty map with String keys and non-null String values. An absent
or empty `matchLabels` is filled. A nonempty one must already equal the
identity exactly, including its set of keys. Nonempty `matchExpressions`
cause an error and explicitly empty expressions remain empty. An existing
Pod label for an identity key may have the same value. A different value
causes an error, such as `matchPodLabels conflicts with existing Pod label 'app'`
if the Pod template already labels `app` as `other`.

These input and conflict checks run before either write. Repeating the same
identity is idempotent and any unrelated Pod labels are retained. Subsequent
Builder calls follow their usual rules. For example, `labels(Map)` replaces the
entire Pod label map, so supply the identity labels again if you use it.
Kubernetes label formatting remains governed by Kubernetes.

The [WorkloadSpec scenario **match Deployment Pod identity and keep decorative labels**](../libraries/kubernetes/src/test/groovy/io/schelm/targets/WorkloadSpec.groovy)
executes the native calls and checks the complete wire document.

### Explicit Builder calls

```groovy
import io.schelm.manifests.kubernetes.workload.Deployment

Map<String, String> identity = [app: 'inventory', component: 'web']
render(Deployment) {
    metadata { name 'inventory' }
    spec {
        template { metadata { label 'track', 'stable' } }
        selector { matchLabels identity }
        template {
            metadata {
                label 'app', identity.get('app')
                label 'component', identity.get('component')
            }
        }
        template {
            metadata { label 'version', '1.2.0' }
            spec { containers { container { name 'app'; image 'example/inventory:1' } } }
        }
    }
}
```

### External consumer helper

This example starts with an unset selector and compatible Pod labels. The
consumer helper handles that controlled case by replacing the equality selector
and upserting the identity entries. Its caller casts the delegate to the
generated Spec Builder type.

```groovy
package io.schelm.targets.example

import groovy.transform.CompileStatic
import io.schelm.manifests.kubernetes.workload.DeploymentSpec
import io.schelm.manifests.kubernetes.workload.DeploymentSpec_DSL

@CompileStatic
class InventoryLabels {
    static void apply(DeploymentSpec_DSL.Builder<DeploymentSpec> builder,
                      Map<String, String> identity) {
        builder.selector { matchLabels identity }
        builder.template {
            metadata {
                for (Map.Entry<String, String> entry : identity.entrySet()) {
                    label(entry.key, entry.value)
                }
            }
        }
    }
}
```

```groovy
import io.schelm.manifests.kubernetes.workload.Deployment
import io.schelm.manifests.kubernetes.workload.DeploymentSpec
import io.schelm.manifests.kubernetes.workload.DeploymentSpec_DSL
import io.schelm.targets.example.InventoryLabels

Map<String, String> identity = [app: 'inventory', component: 'web']
render(Deployment) {
    metadata { name 'inventory' }
    spec {
        template { metadata { label 'track', 'stable' } }
        InventoryLabels.apply((DeploymentSpec_DSL.Builder<DeploymentSpec>) delegate, identity)
        template {
            metadata { label 'version', '1.2.0' }
            spec { containers { container { name 'app'; image 'example/inventory:1' } } }
        }
    }
}
```

The [KubernetesRenderHostSpec scenario **explicit external and native render bodies produce the same Deployment**](../integration/java-consumer/src/test/groovy/io/schelm/targets/example/KubernetesRenderHostSpec.groovy)
runs the three complete RenderScripts. The schema check validates each output
against the pinned Kubernetes original.

### Inspect Pod identity before writing

Within the Spec Builder, `podSelectorLabels()` and `podTemplateLabels()`
return read-only snapshots, with null for absent labels and an empty map for
an explicitly empty map. `hasPodSelectorExpressions()` reports whether there
are any expressions. The queries leave the selector and template as authored.

An authoring helper can inspect the labels from a typed Spec Builder before
applying a local policy. For example, after `matchPodLabels(identity)` has set
`app: inventory`, a later decoration leaves the earlier snapshot alone.

```groovy
Map<String, String> podLabels = builder.podTemplateLabels()
template { metadata { label 'track', 'stable' } }
Map<String, String> decoratedLabels = builder.podTemplateLabels()
assert podLabels == [app: 'inventory']
assert decoratedLabels == [app: 'inventory', track: 'stable']
```

The [KubernetesRenderHostSpec scenario **statically checked Groovy inspects Pod identity and retains label snapshots**](../integration/java-consumer/src/test/groovy/io/schelm/targets/example/KubernetesRenderHostSpec.groovy)
covers absent and explicitly empty labels, expression presence, and the
unmodifiable snapshot.

## Share a volume between two containers

The gateway and worker each use the same truststore and contribute its ConfigMap
volume. Author their mounts with explicit volume names and container-local paths.
The mounts can appear before the volume declarations.

```groovy
import io.schelm.manifests.kubernetes.workload.Deployment

String truststoreName = 'shared-truststore'
String credentialsName = 'worker-credentials'
render(Deployment) {
    metadata { name 'inventory' }
    spec {
        matchPodLabels([app: 'inventory'])
        template {
            spec {
                containers {
                    container {
                        name 'gateway'
                        image 'example/inventory-gateway:1'
                        volumeMounts {
                            volumeMount {
                                name truststoreName
                                mountPath '/etc/ssl/certs'
                            }
                        }
                    }
                    container {
                        name 'worker'
                        image 'example/inventory-worker:1'
                        volumeMounts {
                            volumeMount {
                                name truststoreName
                                mountPath '/opt/app/truststore'
                            }
                            volumeMount {
                                name credentialsName
                                mountPath '/opt/app/credentials'
                                readOnly true
                            }
                        }
                    }
                }
                volumes {
                    volume { name truststoreName; configMap { name 'platform-ca' } }
                    volume { name credentialsName; secret { secretName 'inventory-worker' } }
                    volume { name truststoreName; configMap { name 'platform-ca' } }
                }
            }
        }
    }
}
```

The Pod exports one truststore volume at the position of its first declaration,
followed by the credentials volume. Each mount retains its own path.

```yaml
volumes:
  - name: shared-truststore
    configMap:
      name: platform-ca
  - name: worker-credentials
    secret:
      secretName: inventory-worker
```

The Model still has all three authored volumes for readback and copying. The
complete rendered entries for a repeated volume name must agree. For example, adding
`optional false` to just one truststore ConfigMap causes a render failure.
Volume names must be DNS labels. Each volume can select one source or omit the
source. Mounts in `containers` and `initContainers` must name a volume in the
same Pod. A mount path must be nonblank, contain no colon and be unique within
its container.

See [VolumeCompositionSpec — share a volume between two containers](../libraries/kubernetes/src/test/groovy/io/schelm/targets/VolumeCompositionSpec.groovy)
for the complete output and authored-model assertions.

## Omit fields or write explicit values

Leave `replicas` unassigned to let the Kubernetes API server default it to
one. Set `replicas 0` to request zero replicas. An empty `metadata {}`
block explicitly supplies a Pod metadata object. The selector in this example
matches Pods without the `inventory-disabled` label, including the unlabeled
Pod template.

```groovy
def deployment = Deployment.Create.With {
    metadata { name 'inventory' }
    spec {
        replicas 0
        paused false
        selector {
            matchExpressions {
                matchExpressionsItem {
                    key 'inventory-disabled'
                    operator 'DoesNotExist'
                }
            }
        }
        template {
            metadata {}
            spec { containers { container { name 'app'; image 'example/inventory:1' } } }
        }
    }
}
```

The emitted values include `spec.replicas: 0`, `spec.paused: false`, and
`spec.template.metadata: {}`. Build the same Deployment without those three
calls and all three keys are absent. The
[PresenceSpec scenario **Deployment distinguishes unassigned fields from zero and an empty Pod metadata block**](../libraries/kubernetes/src/test/groovy/io/schelm/targets/PresenceSpec.groovy)
builds both Deployments and checks their wire documents.

`emptyLabels()` and `emptyMatchExpressions()` explicitly write an empty
map on metadata and an empty list on a selector, respectively. `dataEntry('empty.txt', '')` writes an empty
file value on a ConfigMap. An `omit…()` operation removes the corresponding
key until the Builder supplies another value. An allowed explicit null writes
a key with a null value. The [presence and copy contract](../README.md#presence-scalars-and-copy)
describes the public getters and snapshot behavior.

For example, copying a completed Container with explicitly empty args replaces
the destination's args with `[]`. Copying one with absent args removes the key.
You can then author a fresh list without changing either donor.

```groovy
def empty = Container.Create.With { name 'app'; args {} }
def absent = Container.Create.With { name 'app' }
def copied = Container.Create.With {
    name 'app'
    args { argsItem 'old' }
    copyFrom empty
}
def cleared = Container.Create.With { copyFrom copied; copyFrom absent }
def reauthored = Container.Create.With {
    copyFrom cleared
    args { argsItem '--ready' }
}
```

The wire documents for `copied`, `cleared`, and `reauthored` contain
`args: []`, no `args` key, and `args: ['--ready']`, respectively. The
[PresenceSpec scenario **Container args snapshots preserve empty and absent before re-authoring**](../libraries/kubernetes/src/test/groovy/io/schelm/targets/PresenceSpec.groovy)
also checks that the donors stay unchanged.

### Keep Presence independent of render success

Use logical Builder operations, or copy a completed Model, to author a field.
When a nullable payload slot represents every supported state, use an explicit
null check to derive Presence. An intentionally initialized payload that stays
logically absent, a direct Map with identical empty storage, or a supported
whole-field NULL needs an explicit marker.

A Builder callback or composite helper can fail after earlier writes took
effect. Let ordinary render failures propagate. The CLI reports the failure
with source context and exits nonzero without publishing a successful result.
If you deliberately catch and suppress a failure, you are responsible for
the resulting field values and for completing a valid Model before export.

### Choose a numeric or named Service port

The `targetPort` overload preserves the supplied scalar type.

```groovy
def canonical = ServicePort.Create.With { port 80; targetPort IntOrString.of(8080) }
def converted = ServicePort.Create.With { port 80; targetPort 8080 }
def named = ServicePort.Create.With { port 80; targetPort '8080' }
```

The first two produce `{port: 80, targetPort: 8080}` with an integer
`targetPort`. The third produces `{port: 80, targetPort: "8080"}` with a
string `targetPort`. The numeric overload rejects decimals and values outside
the signed 32-bit range before updating the field.

The [ScalarUnionTriageSpec scenario **ServicePort preserves the selected arm through its public overloads**](../libraries/kubernetes/src/test/groovy/io/schelm/targets/ScalarUnionTriageSpec.groovy)
asserts all three wire results.

## Store serialized application YAML

Give ConfigMap the serialized String from the Application or Supplier,
including its final newline. The Application or Supplier owns inner YAML,
validation, omission rules and any configuration hash. With an initially
empty ConfigMap, these two calls produce the same data and YAML output.

```groovy
String applicationYaml = 'server:\n  port: 8080\n'
def entry = ConfigMap.Create.With {
    metadata { name 'inventory-settings' }
    dataEntry('application.yaml', applicationYaml)
}
def wholeMap = ConfigMap.Create.With {
    metadata { name 'inventory-settings' }
    data(['application.yaml': applicationYaml])
}
```

The parsed data map contains exactly one key, `application.yaml`, with
value `"server:\n  port: 8080\n"`. With existing data, `dataEntry` adds or
updates the specified key and keeps the others. `data(Map)` replaces the whole
map.

The [OrderTargetsSpec scenario **store serialized application YAML with its final newline**](../integration/java-consumer/src/test/groovy/io/schelm/targets/example/OrderTargetsSpec.groovy)
compares both calls and checks the exact String after parsing the outer YAML.

## Document the public Builder API

Explain the authoring task and affected fields in method Javadoc. Document
meaningful parameters, defaults and units, presence behavior, replacement or
addition, and conflict conditions. Link wire fields to their original schema
authority and describe local conveniences in terms of the operations they
compose. Pair a user-facing example and its expected result with an
[executable documentary test](agents/testing.md).

## Author shared resource metadata

Kubernetes and Strimzi resource Builders use the same
[`ObjectMeta`](../libraries/base/src/main/groovy/io/schelm/manifests/base/metadata/ObjectMeta.groovy)
from `io.schelm:schelm-manifests-base`. The maintained roots provide it
through their ordinary dependencies. A local model can also declare a typed
`ObjectMeta metadata` child and use the same Builder block.

```groovy
@DSL
class MetadataExample {
    ObjectMeta metadata
}

MetadataExample.Create.With {
    metadata {
        name 'inventory'
        label 'app', 'inventory'
        emptyAnnotations()
    }
}
```

The metadata document contains `name: inventory`, `labels: {app: inventory}`
and `annotations: {}`. Namespace is omitted. `label` upserts one entry,
`labels` replaces the map, and `omitLabels()` removes the wire key.
The four selected fields reject null. Pod templates retain their labels-only
Builder. The [ObjectMetaSpec scenario **a local model authors shared metadata without inventing a resource root**](../libraries/base/src/test/groovy/io/schelm/manifests/base/metadata/ObjectMetaSpec.groovy)
uses a test-local DSL model with no GVK or resource registration.

In a Gradle Package, name the artifacts whose roots the render scripts use.
For example, select the Kubernetes artifact for
`io.schelm.manifests.kubernetes.networking.Ingress`, the Strimzi artifact for
`io.schelm.manifests.strimzi.topic.KafkaTopic`, and the Supplier artifact
for its derived `SupplierDeployment`. A project-owned `ProjectDeployment`
comes from `targetLibraries project(':custom-targets')`; a fully owned root
declares its own target identity and has the same defining-artifact boundary.
The [Package authoring example](https://github.com/schelm-io/schelm/blob/main/docs/adopter-journey/package-authoring.md#select-manifest-target-libraries)
shows how the maintained, derived and project targets reach the same Package.
The shared JAR supplies metadata to those roots and contributes zero roots.
