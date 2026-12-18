// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import io.schelm.manifests.kubernetes.*
import groovy.transform.CompileStatic
import spock.lang.Specification
import spock.lang.Unroll

class WorkloadSpec extends Specification {
    @Unroll
    def 'IntOrString accepts #supplied with exact scalar wire meaning through the approved Builder API'() {
        given:
        def target = ServicePort.Create.With { port 80; targetPort supplied }
        expect:
        TargetWire.document(target) == [port:80, targetPort:supplied]
        target.targetPort instanceof IntOrString
        TargetWire.document(target).targetPort.class == supplied.class
        where:
        supplied << [8080, 'http', '8080']
    }

    @CompileStatic
    private static ServicePort typed(Number value) {
        ServicePort.Create.With { port 80; targetPort value }
    }

    def 'IntOrString integer conversion and copy omit reset preserve immutable donor and presence'() {
        given:
        def donor = typed(8080G)
        def copied = ServicePort.Create.With { copyFrom donor; targetPort 'http' }
        def omitted = ServicePort.Create.With { copyFrom donor; omitTargetPort() }
        expect:
        TargetWire.document(donor) == [port:80, targetPort:8080]
        TargetWire.document(copied) == [port:80, targetPort:'http']
        TargetWire.document(omitted) == [port:80]
        TargetWire.presence(omitted, 'targetPort') == PresenceState.ABSENT
        when:
        ServicePort.Create.With { nullTargetPort() }
        then:
        thrown(IllegalArgumentException)
    }

    @Unroll
    def 'IntOrString rejects unsupported Builder input #supplied'() {
        when:
        ServicePort.Create.With { targetPort supplied }
        then:
        thrown(Exception)
        where:
        supplied << [true, [:], [], new Object(), 1.5G, 1.0d, 2147483648G]
    }

    @Unroll
    def 'deferred scalar-union FromStruct rejects #input without selecting a last writer'() {
        when:
        ServicePort.Create.FromStruct([port:80] + input)
        then:
        def fromStructFailure = thrown(Exception)
        fromStructFailure.message.contains(input.keySet().first())
        when:
        ServicePort.Create.With { port 80; targetPort 'existing'; applyStruct input }
        then:
        def overlayFailure = thrown(Exception)
        overlayFailure.message.contains(input.keySet().first())
        where:
        input << [[targetPort:8080], [targetPort:'http'], [targetPort:true], [targetPort:[:]], [targetPort:[]],
                  [targetPortNumber:8080], [targetPortString:'http'],
                  [targetPortNumber:8080, targetPortString:'http'],
                  [targetPortString:'http', targetPortNumber:8080]]
    }

    def 'new lists append copy reset and omit without changing donor'() {
        given:
        def donor = PodSpec.Create.With {
            containers { container { name 'app'; image 'example/app:1'; volumeMounts { volumeMount { name 'config'; mountPath '/etc/app' } } } }
            initContainers { initContainer { name 'init'; image 'example/init:1'; command { commandItem 'prepare' } } }
            volumes { volume { name 'config'; configMap { name 'runtime' } } }
        }
        Map original = TargetWire.document(donor)
        def appended = PodSpec.Create.With {
            copyFrom donor
            volumes { volume { name 'scratch'; emptyDir {} } }
        }
        def empty = PodSpec.Create.With { copyFrom donor; emptyVolumes(); emptyInitContainers() }
        def absent = PodSpec.Create.With { copyFrom empty; omitVolumes(); omitInitContainers() }
        expect:
        TargetWire.document(appended).volumes*.name == ['config','scratch']
        TargetWire.document(empty).volumes == []
        TargetWire.document(empty).initContainers == []
        !TargetWire.document(absent).containsKey('volumes')
        !TargetWire.document(absent).containsKey('initContainers')
        TargetWire.document(donor) == original
    }
}
