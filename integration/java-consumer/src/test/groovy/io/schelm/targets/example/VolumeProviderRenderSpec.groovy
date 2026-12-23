// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper
import example.supplier.Truststore
import io.schelm.manifests.kubernetes.workload.Volume
import io.schelm.manifests.kubernetes.workload.VolumeMount
import io.schelm.targets.TargetWire
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class VolumeProviderRenderSpec extends Specification {
    @TempDir Path checkout

    def 'Java compiles the Supplier contract and active adder signatures against the target JAR'() {
        given:
        def provider = new JavaVolumeProvider('cache')

        expect:
        TargetWire.document(Volume.fromProvider(provider)) == [name: 'cache', emptyDir: [:]]
        TargetWire.document(VolumeMount.fromProvider(provider, '/cache')) == [name: 'cache', mountPath: '/cache']
        TargetWire.document(JavaVolumeProvider.volumeAdder(provider).elements[0]) ==
            [name: 'edited', emptyDir: [:]]
        TargetWire.document(JavaVolumeProvider.mountAdder(provider).elements[0]) ==
            [name: 'cache', mountPath: '/edited', readOnly: true]
    }

    def 'original #style RenderScript emits the complete shared-volume Deployment from finished JARs'() {
        given:
        Path root = Path.of(System.getProperty('targets.root'))
        Path example = root.resolve('integration/examples/volume-provider')
        Path original = example.resolve("${style}.render.groovy")
        Files.copy(original, checkout.resolve(original.fileName))
        def mapper = new YAMLMapper()

        when:
        def contributions = KubernetesRenderHost.render(checkout, [:], Truststore.classLoader).contributions()

        then:
        contributions.size() == 1
        String rendered = contributions[0].output().content()
        mapper.readValue(rendered, Map) == mapper.readValue(example.resolve('expected.yaml').toFile(), Map)

        and:
        Path output = Files.createDirectories(root.resolve('integration/java-consumer/build/rendered/volume-provider'))
        Files.writeString(output.resolve("${style}.yaml"), rendered)

        where:
        style << ['typed', 'explicit']
    }
}
