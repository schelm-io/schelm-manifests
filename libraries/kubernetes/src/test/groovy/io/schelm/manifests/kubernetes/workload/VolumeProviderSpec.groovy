// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload

import com.blackbuild.klum.ast.runtime.KlumBuilder
import example.supplier.Truststore
import io.schelm.targets.TargetWire
import spock.lang.Specification

class VolumeProviderSpec extends Specification {
    def 'completed factories read the provider name once and configure only the volume'() {
        given:
        def provider = new CountingProvider('cache', { it.emptyDir {} })

        when:
        Volume volume = Volume.fromProvider(provider)

        then:
        provider.nameCalls == 1
        provider.volumeCalls == 1
        provider.nameDuringCallback == 'cache'
        TargetWire.document(volume) == [name: 'cache', emptyDir: [:]]

        when:
        VolumeMount mount = VolumeMount.fromProvider(provider, '/cache')

        then:
        provider.nameCalls == 2
        provider.volumeCalls == 1
        TargetWire.document(mount) == [name: 'cache', mountPath: '/cache']
    }

    def 'both factories validate required provider and DNS label before invoking the callback'() {
        given:
        def provider = supplied ? new CountingProvider(name) : null

        when:
        Volume.fromProvider(provider)

        then:
        def volumeFailure = thrown(IllegalArgumentException)
        volumeFailure.message.contains(message)
        if (provider != null) {
            assert provider.nameCalls == 1
            assert provider.volumeCalls == 0
        }

        when:
        VolumeMount.fromProvider(provider, '/cache')

        then:
        def mountFailure = thrown(IllegalArgumentException)
        mountFailure.message.contains(message)
        if (provider != null) {
            assert provider.nameCalls == 2
            assert provider.volumeCalls == 0
        }

        where:
        supplied | name          | message
        false    | null          | 'Volume provider is required'
        true     | null          | 'Invalid volume DNS label'
        true     | ''            | 'Invalid volume DNS label'
        true     | 'Bad'         | 'Invalid volume DNS label'
        true     | 'bad.name'    | 'Invalid volume DNS label'
        true     | '-cache'      | 'Invalid volume DNS label'
        true     | 'cache-'      | 'Invalid volume DNS label'
        true     | 'a' * 64      | 'Invalid volume DNS label'
    }

    def 'mount factory rejects an invalid path without configuring a volume'() {
        given:
        def provider = new CountingProvider('cache')

        when:
        VolumeMount.fromProvider(provider, path)

        then:
        def failure = thrown(IllegalArgumentException)
        failure.message.contains('Invalid container mount path')
        provider.nameCalls == 1
        provider.volumeCalls == 0

        where:
        path << [null, '', ' \t', '/cache:path']
    }

    def 'both direct and owned conversions reject a callback that leaves a different name'() {
        given:
        def renamedSnapshot = Volume.Create.With { name 'renamed' }
        def omittedSnapshot = Volume.Create.With {}
        def provider = new CountingProvider('cache', { edit.call(it, renamedSnapshot, omittedSnapshot) })

        when:
        Volume.fromProvider(provider)

        then:
        def directFailure = thrown(IllegalArgumentException)
        directFailure.message.contains("Volume provider changed the physical name 'cache'")
        provider.nameCalls == 1
        provider.volumeCalls == 1

        when:
        PodSpec.Create.With { volumes { volume(provider) } }

        then:
        def adderFailure = thrown(IllegalArgumentException)
        adderFailure.message.contains("Volume provider changed the physical name 'cache'")
        provider.nameCalls == 2
        provider.volumeCalls == 2

        where:
        edit << [
            { builder, renamed, omitted -> builder.name('renamed') },
            { builder, renamed, omitted -> builder.omitName() },
            { builder, renamed, omitted -> builder.copyFrom(renamed) },
            { builder, renamed, omitted -> builder.copyFrom(omitted) }
        ]
    }

    def 'generated adders use the active Builder and respect ordinary templates'() {
        given:
        String physical = 'a' * 63
        def provider = new Truststore(physical, 'ca')
        def volumeTemplate = Volume.Create.Template.With { name 'template' }
        def mountTemplate = VolumeMount.Create.Template.With {
            name 'template'
            mountPath '/default'
            readOnly true
        }

        when:
        PodSpec pod = Volume.Template.With(volumeTemplate) {
            VolumeMount.Template.With(mountTemplate) {
                PodSpec.Create.With {
                    volumes {
                        def added = volume(provider)
                        assert added.authoredName() == physical
                        added.configMap { optional false }
                    }
                    containers {
                        container {
                            name 'runner'
                            volumeMounts { volumeMount(provider, '/original').mountPath('/edited') }
                        }
                    }
                }
            }
        }

        then:
        TargetWire.document(pod).volumes == [[name: physical, configMap: [name: 'ca', optional: false]]]
        TargetWire.document(pod).containers[0].volumeMounts == [
            [name: physical, mountPath: '/edited', readOnly: true]
        ]
        volumeTemplate.name == 'template'
        mountTemplate.name == 'template'
        mountTemplate.mountPath == '/default'
    }

    private static class CountingProvider implements VolumeProvider {
        final String physicalName
        final Closure edit
        int nameCalls
        int volumeCalls
        String nameDuringCallback

        CountingProvider(String physicalName, Closure edit = {}) {
            this.physicalName = physicalName
            this.edit = edit
        }

        @Override
        String volumeName() {
            nameCalls++
            physicalName
        }

        @Override
        void configureVolume(KlumBuilder<Volume> builder) {
            volumeCalls++
            def volume = Volume.Create.narrowBuilder(builder)
            nameDuringCallback = volume.authoredName()
            edit.call(volume)
        }
    }
}
