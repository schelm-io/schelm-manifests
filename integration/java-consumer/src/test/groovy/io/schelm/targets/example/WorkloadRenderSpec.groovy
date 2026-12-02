// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper
import spock.lang.Specification
import spock.lang.TempDir
import java.nio.file.Files
import java.nio.file.Path

class WorkloadRenderSpec extends Specification {
    @TempDir Path checkout

    def 'separate Java host consumes maintained JAR through RenderScript and backend for the bounded workload set'() {
        given:
        Path root = Path.of(System.getProperty('targets.root'))
        Files.copy(root.resolve('integration/examples/workload.render.groovy'), checkout.resolve('workload.render.groovy'))
        when:
        def ledger = KubernetesRenderHost.render(checkout, [name:'sample'])
        def documents = ledger.contributions().collect { new YAMLMapper().readValue(it.output().content(), Map) }
        then:
        documents*.kind == ['Deployment','Service','ConfigMap','KafkaTopic','KafkaUser']
        ledger.contributions().eachWithIndex { contribution, index ->
            assert contribution.output().content() == getClass().getResource("/workload-expected/${index}.yaml").getText('UTF-8')
        }
        def pod = documents[0].spec.template.spec
        pod.volumes*.name == ['config','scratch','credentials','data']
        pod.initContainers[0].command == ['sh','-c']
        pod.containers[0].readinessProbe.httpGet.port == 'http'
        pod.containers[0].livenessProbe.tcpSocket.port == 8080
        pod.containers[0].livenessProbe.tcpSocket.port instanceof Integer
        documents[0].spec.strategy.rollingUpdate == [maxSurge:'25%', maxUnavailable:0]
        documents[1].spec.ports[0].targetPort == 'http'
        documents[2].data.APP_MODE == 'production'
        documents[4].spec.authorization.acls[0].operations == ['Read','Write']
        and:
        Path output = Files.createDirectories(root.resolve('integration/java-consumer/build/rendered/workload'))
        ledger.contributions().eachWithIndex { contribution, index ->
            Files.writeString(output.resolve("${index}.yaml"), contribution.output().content())
        }
    }
}
