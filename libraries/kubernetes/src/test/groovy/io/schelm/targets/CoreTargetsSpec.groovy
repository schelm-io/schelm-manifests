// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets

import io.schelm.manifests.kubernetes.networking.IngressBackend
import io.schelm.manifests.kubernetes.rbac.PolicyRule
import io.schelm.manifests.kubernetes.rbac.Role
import io.schelm.manifests.kubernetes.rbac.RoleBinding
import io.schelm.manifests.kubernetes.rbac.ServiceAccount
import org.codehaus.groovy.control.MultipleCompilationErrorsException
import spock.lang.Specification

class CoreTargetsSpec extends Specification {
    def 'ServiceAccount distinguishes omitted, false and empty inputs after copying'() {
        given:
        ServiceAccount explicit = ServiceAccount.Create.With {
            apiVersion 'v1'; kind 'ServiceAccount'
            metadata { name 'reader'; emptyAnnotations() }
            automountServiceAccountToken false
            emptyImagePullSecrets()
        }
        def omitted = ServiceAccount.Create.With {
            copyFrom explicit
            omitAutomountServiceAccountToken()
            omitImagePullSecrets()
        }

        expect:
        TargetWire.document(explicit).subMap(['automountServiceAccountToken', 'imagePullSecrets']) ==
            [automountServiceAccountToken: false, imagePullSecrets: []]
        TargetWire.document(explicit).metadata.annotations == [:]
        !TargetWire.document(omitted).containsKey('automountServiceAccountToken')
        !TargetWire.document(omitted).containsKey('imagePullSecrets')

        when:
        ServiceAccount.Create.With { nullAutomountServiceAccountToken() }

        then:
        def invalid = thrown(Exception)
        invalid.message.contains('not nullable')
    }

    def 'required RBAC members report their own wire paths'() {
        when:
        TargetWire.document(RoleBinding.Create.With { apiVersion 'rbac.authorization.k8s.io/v1'; kind 'RoleBinding' })

        then:
        def bindingFailure = thrown(IllegalArgumentException)
        bindingFailure.message.contains('/RoleBinding/roleRef')

        when:
        TargetWire.document(Role.Create.With {
            apiVersion 'rbac.authorization.k8s.io/v1'; kind 'Role'
            rules { rule { resources { resource 'configmaps' } } }
        })

        then:
        def roleFailure = thrown(IllegalArgumentException)
        roleFailure.message.contains('/Role/rules/*/verbs')
    }

    def 'the typed Builder rejects excluded operation #operation'() {
        given:
        def loader = new GroovyClassLoader(getClass().classLoader)

        when:
        loader.parseClass("""
            import groovy.transform.CompileStatic
            import io.schelm.manifests.kubernetes.networking.IngressBackend
            import io.schelm.manifests.kubernetes.rbac.PolicyRule
            import io.schelm.manifests.kubernetes.rbac.Role
            import io.schelm.manifests.kubernetes.rbac.RoleBinding
            import io.schelm.manifests.kubernetes.rbac.ServiceAccount
            @CompileStatic
            class InvalidCoreTarget {
                static Object build() { $authoring }
            }
        """)

        then:
        def invalid = thrown(MultipleCompilationErrorsException)
        invalid.message.contains(operation)

        cleanup:
        loader.close()

        where:
        operation         | authoring
        'resource'        | 'IngressBackend.Create.With { resource {} }'
        'secrets'         | 'ServiceAccount.Create.With { secrets {} }'
        'nonResourceURLs' | 'PolicyRule.Create.With { nonResourceURLs {} }'
        'uid'             | 'RoleBinding.Create.With { metadata { uid "server-assigned" } }'
    }
}
