// SPDX-License-Identifier: Apache-2.0
import io.schelm.manifests.kubernetes.networking.Ingress
import io.schelm.manifests.kubernetes.networking.Service
import io.schelm.manifests.kubernetes.rbac.Role
import io.schelm.manifests.kubernetes.rbac.RoleBinding
import io.schelm.manifests.kubernetes.rbac.ServiceAccount
import io.schelm.manifests.kubernetes.workload.Deployment

String appName = 'inventory'
String namespaceName = 'warehouse'
String hostName = 'inventory.example.test'
String portName = 'http'
String rbacGroup = 'rbac.authorization.k8s.io'

render(Deployment) {
    apiVersion 'apps/v1'
    kind 'Deployment'
    metadata { name appName; namespace namespaceName }
    spec {
        selector { matchLabel 'app', appName }
        template {
            metadata { label 'app', appName }
            spec {
                serviceAccountName appName
                containers { container { name 'app'; image 'example/inventory:1'; ports { port { name portName; containerPort 8080 } } } }
            }
        }
    }
}
render(Service) {
    apiVersion 'v1'
    kind 'Service'
    metadata { name appName; namespace namespaceName }
    spec {
        selectorEntry 'app', appName
        ports { port { name portName; port 80; targetPort portName } }
    }
}
render(Ingress) {
    apiVersion 'networking.k8s.io/v1'
    kind 'Ingress'
    metadata { name appName; namespace namespaceName }
    spec {
        ingressClassName 'internal'
        rules {
            rule {
                host hostName
                http { paths {
                    path {
                        path '/'
                        pathType 'Prefix'
                        backend { service { name appName; port { name portName } } }
                    }
                } }
            }
        }
        tls { entry { hosts { host hostName }; secretName 'inventory-tls' } }
    }
}
render(ServiceAccount) {
    apiVersion 'v1'
    kind 'ServiceAccount'
    metadata { name appName; namespace namespaceName }
    automountServiceAccountToken true
}
render(Role) {
    apiVersion "${rbacGroup}/v1"
    kind 'Role'
    metadata { name appName; namespace namespaceName }
    rules {
        rule {
            apiGroups { apiGroup '' }
            resources { resource 'configmaps' }
            resourceNames { resourceName appName }
            verbs { verb 'get' }
        }
    }
}
render(RoleBinding) {
    apiVersion "${rbacGroup}/v1"
    kind 'RoleBinding'
    metadata { name appName; namespace namespaceName }
    roleRef { apiGroup rbacGroup; kind 'Role'; name appName }
    subjects { subject { kind 'ServiceAccount'; name appName; namespace namespaceName } }
}
