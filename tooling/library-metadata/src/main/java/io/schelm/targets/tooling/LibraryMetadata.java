// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets.tooling;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.schelm.targets.TargetResource;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Records the actual compiled public surface, separately from GVK and schema/source identities. */
public final class LibraryMetadata {
    public static void main(String[] args) throws Exception {
        Path classes = Path.of(args[0]), sources = Path.of(args[1]), contractFile = Path.of(args[2]);
        Path definitions = Path.of(args[3]), output = Path.of(args[4]);
        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        var contract = json.readTree(contractFile.toFile());
        // Match the declared source identities to the pin files that own the original bytes.
        Set<JsonNode> pins = new LinkedHashSet<>();
        for (int i = 5; i < args.length; i++) {
            json.readTree(Path.of(args[i]).toFile()).forEach(pins::add);
        }
        var declaredSources = contract.required("sources");
        Set<JsonNode> declaredPins = new LinkedHashSet<>();
        declaredSources.forEach(declaredPins::add);
        if (!declaredPins.equals(pins) || declaredSources.size() != pins.size())
            throw new IllegalArgumentException("Declared source identities differ from original pins: " + contractFile);

        // Verify the originals used by the maintained contract, independently of optional bootstrap tooling.
        for (var pin : declaredSources)
            if (!sha(Files.readAllBytes(definitions.resolve(pin.path("file").asText()))).equals(pin.path("sha256").asText()))
                throw new IllegalArgumentException("Definition digest mismatch: " + pin.path("file").asText());
        // Scope is authoritative on each compiled target, qualified against its pinned original definition.
        ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
        Set<String> qualifiedResources = new LinkedHashSet<>();
        for (var selected : contract.path("selection").path("resources")) {
            String source = selected.path("source").asText();
            boolean pinned = false;
            for (var pin : declaredSources) if (source.equals(pin.path("file").asText())) pinned = true;
            if (!pinned) throw new IllegalArgumentException("Scope source is not pinned: " + source);
            var original = (source.endsWith(".json") ? json : yaml).readTree(definitions.resolve(source).toFile());
            String name = selected.required("className").asText();
            if (!qualifiedResources.add(name)) throw new IllegalArgumentException("Duplicate target contract resource: " + name);
            var target = Class.forName(name, false, LibraryMetadata.class.getClassLoader()).getAnnotation(TargetResource.class);
            if (target == null || !target.apiVersion().equals(selected.path("apiVersion").asText())
                    || !target.kind().equals(selected.path("kind").asText())
                    || !target.schemaSha256().equals(sha(Files.readAllBytes(definitions.resolve(source))))
                    || target.scope() != OriginalResourceScope.read(original, selected))
                throw new IllegalArgumentException("Compiled TargetResource metadata differs from original definition: " + name);
        }
        List<String> signatures = new ArrayList<>();
        Set<String> compiledTypes = new HashSet<>();
        Set<String> compiledResources = new LinkedHashSet<>();
        try (var paths = Files.walk(classes)) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".class")).sorted().toList()) {
                String name = classes.relativize(path).toString().replace(java.io.File.separatorChar, '.').replaceAll("\\.class$", "");
                compiledTypes.add(name);
                Class<?> type = Class.forName(name, false, LibraryMetadata.class.getClassLoader());
                if (type.getAnnotation(TargetResource.class) != null) compiledResources.add(name);
                if (!Modifier.isPublic(type.getModifiers())) continue;
                signatures.add(type.toGenericString());
                if (type.getGenericSuperclass() != null) signatures.add(name + " extends " + type.getGenericSuperclass().getTypeName());
                for (var parent : type.getGenericInterfaces()) signatures.add(name + " implements " + parent.getTypeName());
                for (var field : type.getDeclaredFields()) if (Modifier.isPublic(field.getModifiers())) signatures.add(field.toGenericString());
                for (var method : type.getDeclaredMethods()) if (Modifier.isPublic(method.getModifiers()) && !method.isSynthetic()) signatures.add(method.toGenericString());
                for (var ctor : type.getDeclaredConstructors()) if (Modifier.isPublic(ctor.getModifiers())) signatures.add(ctor.toGenericString());
            }
        }
        if (!compiledResources.equals(qualifiedResources))
            throw new IllegalArgumentException("Compiled TargetResource roots differ from qualified original selection: compiled="
                    + compiledResources + ", qualified=" + qualifiedResources);
        for (var owned : contract.required("maintainedSemanticTypes")) {
            String name = owned.required("className").asText();
            if (!compiledTypes.contains(name))
                throw new IllegalArgumentException("Declared library type is not compiled in this module: " + name);
        }
        for (var reference : contract.required("referencedTypes")) {
            String name = reference.required("className").asText();
            if (compiledTypes.contains(name))
                throw new IllegalArgumentException("Referenced type is defined locally: " + name);
            Class.forName(name, false, LibraryMetadata.class.getClassLoader());
        }
        Collections.sort(signatures);
        String hash = sha(String.join("\n", signatures).getBytes(StandardCharsets.UTF_8));
        Map<String,Object> manifest = new LinkedHashMap<>();
        manifest.put("identity", "compiled-public-signatures-v1"); manifest.put("sha256", hash);
        manifest.put("java", 21); manifest.put("groovy", "5.1.3"); manifest.put("klumAST", "4.3.0-rc.2");
        manifest.put("signatures", signatures);
        Files.createDirectories(output);
        json.writeValue(output.resolve("abi.json").toFile(), manifest);
        Map<String,Object> library = new LinkedHashMap<>();
        library.put("kind", "maintained-target-library-v1");
        library.put("maintainedSourceSha256", sourceDigest(sources));
        library.put("contractSha256", sha(Files.readAllBytes(contractFile)));
        library.put("compiledPublicAbiSha256", hash);
        library.put("sources", declaredSources);
        library.put("packages", contract.required("packages"));
        library.put("referencedTypes", contract.required("referencedTypes"));
        if (contract.has("bootstrap")) library.put("bootstrap", contract.get("bootstrap"));
        json.writeValue(output.resolve("manifest.json").toFile(), library);
    }
    private static String sha(byte[] value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));
    }
    private static String sourceDigest(Path directory) throws Exception {
        Map<String, String> digests = new TreeMap<>();
        Path groovySources = directory.resolve("groovy");
        Path javaSources = directory.resolve("java");
        try (var paths = Files.walk(directory)) {
            var maintainedSources = paths.filter(Files::isRegularFile)
                    .filter(path -> (path.startsWith(groovySources) && path.toString().endsWith(".groovy"))
                            || (path.startsWith(javaSources) && path.toString().endsWith(".java")))
                    .toList();
            for (Path source : maintainedSources) {
                String relative = directory.relativize(source).toString().replace(java.io.File.separatorChar, '/');
                digests.put(relative, sha(Files.readAllBytes(source)));
            }
        }
        StringBuilder entries = new StringBuilder();
        digests.forEach((path, digest) -> entries.append(path).append(':').append(digest).append('\n'));
        return sha(entries.toString().getBytes(StandardCharsets.UTF_8));
    }
}
