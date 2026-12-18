// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.example;

import io.schelm.artifact.ArtifactChecks;
import io.schelm.artifact.ArtifactFinalizer;
import io.schelm.artifact.ArtifactSnapshot;
import io.schelm.targets.yaml.KubernetesDuplicateCheck;
import io.schelm.renderexec.ContributionLedger;
import io.schelm.renderexec.RenderExecutor;
import io.schelm.renderplan.InputRoot;
import io.schelm.renderplan.RenderPlanner;
import io.schelm.renderplan.RendererCatalog;
import io.schelm.renderscript.GroovyScriptRenderer;
import io.schelm.renderscript.TargetCatalog;
import io.schelm.manifests.kubernetes.workload.Deployment;
import io.schelm.manifests.kubernetes.workload.DeploymentSpec;
import io.schelm.manifests.kubernetes.workload.DeploymentSpec_DSL;
import io.schelm.manifests.strimzi.topic.KafkaTopic;
import io.schelm.manifests.kubernetes.configuration.ConfigMap;
import io.schelm.manifests.kubernetes.networking.Service;
import io.schelm.manifests.strimzi.user.KafkaUser;
import io.schelm.manifests.kubernetes.networking.Ingress;
import io.schelm.manifests.kubernetes.rbac.ServiceAccount;
import io.schelm.manifests.kubernetes.rbac.Role;
import io.schelm.manifests.kubernetes.rbac.RoleBinding;
import io.schelm.manifests.kubernetes.rbac.ServiceAccount_DSL;
import io.schelm.targets.yaml.TargetYamlBackend;
import groovy.lang.Closure;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Java host compiled after the target JAR, with explicit public factory/backend adapters. */
public final class KubernetesRenderHost {
    private KubernetesRenderHost() {}

    public static ContributionLedger render(Path checkout, Map<String, Object> model) {
        return render(checkout, model, KubernetesRenderHost.class.getClassLoader());
    }

    public static ContributionLedger render(Path checkout, Map<String, Object> model, ClassLoader libraryContext) {
        for (Class<?> type : List.of(Deployment.class, KafkaTopic.class, ConfigMap.class, Service.class, KafkaUser.class,
                Ingress.class, ServiceAccount.class, Role.class, RoleBinding.class, io.schelm.renderscript.RenderScript.class)) {
            try {
                if (Class.forName(type.getName(), false, libraryContext) != type)
                    throw new IllegalArgumentException("Library context has different class identity: " + type.getName());
            } catch (ClassNotFoundException ex) {
                throw new IllegalArgumentException("Library context cannot see " + type.getName(), ex);
            }
        }
        var backend = new TargetYamlBackend();
        var targets = new TargetCatalog(List.of(
            new TargetCatalog.Registration<>(Deployment.class,
                body -> Deployment.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(KafkaTopic.class,
                body -> KafkaTopic.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(ConfigMap.class, body -> ConfigMap.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(Service.class, body -> Service.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(KafkaUser.class, body -> KafkaUser.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(Ingress.class, body -> Ingress.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(ServiceAccount.class, body -> ServiceAccount.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(Role.class, body -> Role.Create.With(body), backend::render),
            new TargetCatalog.Registration<>(RoleBinding.class, body -> RoleBinding.Create.With(body), backend::render)));
        // Registration and script compilation share the caller's compiled library context.
        var frontend = new GroovyScriptRenderer(libraryContext, targets, List.of());
        var catalog = new RendererCatalog(List.of(new RendererCatalog.Registration(
            "kubernetes-groovy", List.of(".render.groovy"), frontend)));
        var prepared = new RenderPlanner(catalog)
            .discover(List.of(new InputRoot("checkout", checkout))).prepare();
        return new RenderExecutor().execute(prepared, Map.of("model", model));
    }

    /** In-memory finalization and independently callable checks, after a successful render. */
    public static ArtifactSnapshot finalizeArtifacts(ContributionLedger ledger,
            List<ArtifactFinalizer.Assignment> assignments, KubernetesDuplicateCheck.Inputs checkInputs) {
        var artifacts = new ArtifactFinalizer().finish(ledger, assignments);
        ArtifactChecks.check(artifacts, List.of(new ArtifactChecks.Request<>(
                new KubernetesDuplicateCheck(), checkInputs))).requireValid();
        return artifacts;
    }

    /** javac must resolve the generated Factory and Builder methods from the completed JAR. */
    public static DeploymentSpec publicBuilderProbe() {
        return DeploymentSpec.Create.With(new Closure<Void>(null) {
            public Void doCall() {
                @SuppressWarnings("unchecked")
                var builder = (DeploymentSpec_DSL.Builder<DeploymentSpec>) getDelegate();
                builder.replicas(0);
                builder.paused(false);
                var identity = Map.of("app", "inventory");
                builder.matchPodLabels(identity);
                Map<String, String> equalityLabels = builder.podSelectorLabels();
                Map<String, String> templateLabels = builder.podTemplateLabels();
                if (!identity.equals(equalityLabels) || !identity.equals(templateLabels)
                        || builder.hasPodSelectorExpressions()) {
                    throw new AssertionError("Unexpected Deployment Pod identity");
                }
                return null;
            }
        });
    }

    public static ServiceAccount serviceAccountProbe() {
        return ServiceAccount.Create.With(new Closure<Void>(null) {
            public Void doCall() {
                @SuppressWarnings("unchecked")
                var builder = (ServiceAccount_DSL.Builder<ServiceAccount>) getDelegate();
                builder.apiVersion("v1");
                builder.kind("ServiceAccount");
                builder.automountServiceAccountToken(false);
                return null;
            }
        });
    }
}
