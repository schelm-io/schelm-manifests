// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.tooling;

import io.schelm.targets.TargetResource.Scope;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

/** Build-time authority check for the existing pinned CRD/Swagger inputs; not a runtime metadata service. */
public final class OriginalResourceScope {
    private OriginalResourceScope() {}

    public static Scope read(JsonNode original, JsonNode selected) {
        if ("CustomResourceDefinition".equals(original.path("kind").asText())) {
            String api = selected.path("apiVersion").asText();
            boolean identity = false;
            JsonNode versions = original.at("/spec/versions");
            for (int index = 0; index < versions.size(); index++) {
                JsonNode version = versions.get(index);
                if ((original.at("/spec/group").asText() + "/" + version.path("name").asText()).equals(api)
                        && ("/spec/versions/" + index + "/schema/openAPIV3Schema").equals(selected.path("pointer").asText())
                        && version.at("/schema/openAPIV3Schema").isObject()) identity = true;
            }
            if (!identity || !original.at("/spec/names/kind").asText().equals(selected.path("kind").asText()))
                throw invalid("CRD identity/version/schema pointer does not match the selected GVK");
            if (selected.has("scopePath")) throw invalid("CRD scope comes only from spec.scope");
            return switch (original.at("/spec/scope").asText()) {
                case "Namespaced" -> Scope.NAMESPACED;
                case "Cluster" -> Scope.CLUSTER;
                default -> throw invalid("missing or unsupported CRD spec.scope");
            };
        }
        // An explicitly selected create endpoint binds scope evidence to this exact original Schema.
        // A cross-namespace list endpoint, GVK spelling, class name or object metadata is not scope evidence.
        String path = selected.path("scopePath").asText();
        JsonNode endpoint = original.path("paths").path(path);
        JsonNode create = endpoint.path("post");
        String reference = "#" + selected.path("pointer").asText();
        if (path.isBlank() || !create.isObject()
                || !reference.equals(create.at("/responses/201/schema/$ref").asText()))
            throw invalid("scopePath must select this original resource's create endpoint");
        JsonNode gvk = create.path("x-kubernetes-group-version-kind");
        String version = gvk.path("group").asText().isEmpty() ? gvk.path("version").asText()
                : gvk.path("group").asText() + "/" + gvk.path("version").asText();
        if (!version.equals(selected.path("apiVersion").asText())
                || !gvk.path("kind").asText().equals(selected.path("kind").asText()))
            throw invalid("scopePath create endpoint does not match the selected GVK");
        List<JsonNode> parameters = new ArrayList<>();
        endpoint.path("parameters").forEach(parameters::add);
        create.path("parameters").forEach(parameters::add);
        List<String> pathParameters = new ArrayList<>();
        boolean body = false;
        for (JsonNode parameter : parameters) {
            if (parameter.has("$ref")) {
                String ref = parameter.path("$ref").asText();
                if (!ref.startsWith("#/parameters/")) throw invalid("unsupported scope endpoint parameter reference");
                parameter = original.at(ref.substring(1));
                if (!parameter.isObject() || parameter.has("$ref")) throw invalid("unresolved scope endpoint parameter");
            }
            if ("body".equals(parameter.path("in").asText()) && reference.equals(parameter.at("/schema/$ref").asText())) body = true;
            if ("path".equals(parameter.path("in").asText())) {
                if (!parameter.path("required").asBoolean()) throw invalid("scope path parameters must be required");
                pathParameters.add(parameter.path("name").asText());
            }
        }
        if (!body) throw invalid("scopePath create endpoint needs this original resource body");
        String api = selected.path("apiVersion").asText();
        String prefix = (api.contains("/") ? "/apis/" : "/api/") + api + "/";
        if (!path.startsWith(prefix)) throw invalid("unsupported scope endpoint API route");
        String route = path.substring(prefix.length());
        if (route.matches("namespaces/\\{namespace\\}/[a-z][a-z0-9]*") && pathParameters.equals(List.of("namespace")))
            return Scope.NAMESPACED;
        if (route.matches("[a-z][a-z0-9]*") && pathParameters.isEmpty()) return Scope.CLUSTER;
        throw invalid("scopePath is not a qualified namespaced or cluster create route");
    }
    private static IllegalArgumentException invalid(String detail) {
        return new IllegalArgumentException("Original resource scope: " + detail);
    }
}
