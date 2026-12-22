// SPDX-License-Identifier: Apache-2.0
package io.schelm.targetgen;

import com.fasterxml.jackson.databind.*;
import io.schelm.targets.tooling.OriginalResourceScope;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;

/** Offline, explicitly selected OpenAPI subset. Its internal descriptors are not a public IR. */
public final class TargetGenerator {
    private static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());
    private static final Set<String> KNOWN = Set.of("type", "description", "$ref", "properties", "items",
        "additionalProperties", "enum", "required", "nullable", "format", "default", "example", "title",
        "minimum", "maximum", "exclusiveMinimum", "exclusiveMaximum", "minLength", "maxLength", "pattern",
        "minItems", "maxItems", "uniqueItems", "minProperties", "maxProperties", "readOnly",
        "x-kubernetes-validations", "x-kubernetes-int-or-string", "anyOf", "x-kubernetes-group-version-kind", "x-kubernetes-preserve-unknown-fields", "x-kubernetes-list-type",
        "x-kubernetes-list-map-keys", "x-kubernetes-map-type", "x-kubernetes-patch-strategy", "x-kubernetes-patch-merge-key");
    private final Path definitions;
    private final String packageName;
    private final Map<String, JsonNode> documents = new LinkedHashMap<>();
    private final Map<String, Model> models = new LinkedHashMap<>();
    private final Map<String, List<String>> enums = new LinkedHashMap<>();
    private final List<Map<String, Object>> coverage = new ArrayList<>();
    private final Set<String> typeNames = new HashSet<>();
    private final Set<String> pinnedSources = new HashSet<>();
    private JsonNode resource;
    private record Property(String name, String external, String type, String shape, String slotType,
                            String valueType, String path, boolean nullable, boolean required, String description, Schema schema) {}
    private record Model(String name, List<Property> fields, JsonNode resource) {}
    /** Original document location, also when a local reference or metadata overlay changes it. */
    private record Schema(JsonNode node, String source, String pointer) {
        Schema child(String key) {
            return new Schema(node.path(key), source, pointer + "/" + key.replace("~", "~0").replace("/", "~1"));
        }
    }

    public TargetGenerator(Path definitions, String packageName) {
        this.definitions = definitions;
        this.packageName = packageName;
        if (!packageName.matches("[a-zA-Z_][\\w]*(\\.[a-zA-Z_][\\w]*)+")) throw new IllegalArgumentException("Invalid package");
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 4) throw new IllegalArgumentException("Usage: definitions selection output generator-sources");
        JsonNode selection = JSON.readTree(Path.of(args[1]).toFile());
        new TargetGenerator(Path.of(args[0]), selection.path("package").asText()).generate(selection, Path.of(args[2]), args[3]);
    }
    private JsonNode document(String name) throws IOException {
        if (documents.containsKey(name)) return documents.get(name);
        if (!Path.of(name).getFileName().toString().equals(name)) throw new IllegalArgumentException("Only local definition filenames: " + name);
        Path file = definitions.resolve(name);
        JsonNode node = (name.endsWith("json") ? JSON : YAML).readTree(file.toFile());
        documents.put(name, node);
        return node;
    }
    private IllegalArgumentException error(Schema schema, String path, String message) {
        return new IllegalArgumentException("schema " + schema.source + "#" + schema.pointer
            + " (selected " + path + "): " + message);
    }
    private Schema resolve(Schema input, String path) throws IOException {
        Schema schema = input;
        Set<String> visited = new HashSet<>();
        while (schema.node.has("$ref")) {
            JsonNode siblings = schema.node;
            if (siblings.properties().stream().anyMatch(e -> !Set.of("$ref", "description", "x-kubernetes-patch-strategy", "x-kubernetes-patch-merge-key", "x-kubernetes-map-type").contains(e.getKey())))
                throw error(schema, path, "semantic $ref siblings are unsupported");
            String ref = siblings.path("$ref").asText();
            if (!ref.startsWith("#/definitions/") || !visited.add(ref))
                throw error(schema, path, "unsupported/cyclic reference " + ref);
            Schema target = new Schema(document(schema.source).at(ref.substring(1)), schema.source, ref.substring(1));
            if (target.node.isMissingNode()) throw error(schema, path, "unresolved reference " + ref);
            if (!target.node.isObject()) throw error(target, path, "expected schema object");
            coverage.add(Map.of("source", schema.source, "schemaPointer", schema.pointer,
                "path", path, "reference", ref));
            var merged = ((com.fasterxml.jackson.databind.node.ObjectNode) target.node).deepCopy();
            siblings.properties().stream().filter(e -> !e.getKey().equals("$ref")).forEach(e -> merged.set(e.getKey(), e.getValue()));
            schema = new Schema(merged, target.source, target.pointer);
        }
        return schema;
    }
    private void check(Schema schema, String path) {
        JsonNode node = schema.node;
        if (!node.isObject()) throw error(schema, path, "expected schema object");
        node.fieldNames().forEachRemaining(k -> { if (!KNOWN.contains(k)) throw error(schema, path, "unsupported selected keyword " + k); });
        boolean union = intOrString(node);
        if (node.has("anyOf") && (!union || !node.path("anyOf").equals(JSON.valueToTree(List.of(Map.of("type", "integer"), Map.of("type", "string"))))))
            throw error(schema, path, "unsupported selected keyword anyOf (only the Kubernetes IntOrString pair is supported)");
        if (node.has("x-kubernetes-int-or-string") && !node.path("x-kubernetes-int-or-string").isBoolean())
            throw error(schema, path, "x-kubernetes-int-or-string must be boolean");
        if (union && (node.has("type") && !node.path("type").asText().equals("string") || node.has("enum") || node.has("properties") || node.has("items")))
            throw error(schema, path, "invalid IntOrString shape");
        if (node.has("x-kubernetes-validations")) {
            JsonNode rules = node.path("x-kubernetes-validations");
            if (!rules.isArray() || rules.isEmpty())
                throw error(schema, path, "x-kubernetes-validations must be a nonempty rule array");
            for (JsonNode rule : rules) if (!rule.isObject() || !rule.path("rule").isTextual() || rule.path("rule").asText().isBlank())
                throw error(schema, path, "x-kubernetes-validations requires nonblank rule text");
        }
        if (node.has("format") && !Set.of("int32", "int64", "double", "float", "date-time", "byte", "int-or-string").contains(node.path("format").asText()))
            throw error(schema, path, "unsupported format " + node.path("format"));
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("source", schema.source); item.put("schemaPointer", schema.pointer);
        item.put("path", path);
        // Keep local assertions/provenance once per selected location; originals retain full subtrees.
        var assertions = ((com.fasterxml.jackson.databind.node.ObjectNode) node).deepCopy();
        assertions.remove(List.of("properties", "items", "additionalProperties"));
        item.put("schema", assertions);
        item.put("jvmEnforced", List.of("type", "enum", "required", "nullable"));
        item.put("offlineOnlyOrUnimplemented", node.properties().stream().map(Map.Entry::getKey)
            .filter(k -> !Set.of("type", "enum", "required", "nullable", "description", "properties", "items", "additionalProperties").contains(k)).sorted().toList());
        if (node.has("x-kubernetes-validations")) {
            item.put("retainedCelRules", node.path("x-kubernetes-validations"));
            item.put("celEnforcement", "not evaluated by JVM or offline JSON Schema; requires Kubernetes admission");
        }
        coverage.add(item);
    }
    private static boolean intOrString(JsonNode node) {
        return node.path("format").asText().equals("int-or-string") || node.path("x-kubernetes-int-or-string").asBoolean();
    }
    private static String cap(String s) { return Character.toUpperCase(s.charAt(0)) + s.substring(1); }
    private String identifier(String s, Schema schema, String path) {
        StringBuilder b = new StringBuilder(); boolean upper = false;
        for (char c : s.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '_') { b.append(upper ? Character.toUpperCase(c) : c); upper = false; }
            else upper = true;
        }
        String result = b.toString();
        if (!result.matches("[a-zA-Z_][a-zA-Z0-9_]*") || Set.of("class", "import", "package", "default", "metaClass").contains(result))
            throw error(schema, path, "unsupported JVM identifier " + s);
        return result;
    }
    private void reserveType(String name, Schema schema, String path) {
        if (!typeNames.add(name.toLowerCase(Locale.ROOT))) throw error(schema, path, "generated type collision " + name);
    }
    private void reserveDslType(String name, Schema schema, String path) {
        reserveType(name, schema, path);
        reserveType(name + "_DSL", schema, path); // Klum also emits this public companion type.
    }
    private static String mapEntryOperation(String name) {
        return switch(name) { case "labels" -> "label"; case "annotations" -> "annotation";
            case "matchLabels" -> "matchLabel"; case "config", "opaque" -> name; default -> name + "Entry"; };
    }
    private static String listItemOperation(String name) {
        return switch(name) { case "containers" -> "container"; case "initContainers" -> "initContainer";
            case "ports" -> "port"; case "env" -> "entry"; case "volumes" -> "volume";
            case "volumeMounts" -> "volumeMount"; case "httpHeaders" -> "header";
            case "items" -> "item"; case "acls" -> "acl"; case "operations" -> "operation";
            default -> name + "Item"; };
    }
    private void validateOperations(List<Property> fields) {
        Map<String, String> owners = new HashMap<>();
        Set<String> getters = new HashSet<>();
        for (Property f : fields) {
            if (!getters.add("get" + cap(f.name)))
                throw error(f.schema, f.path, "generated accessor collision get" + cap(f.name));
            // Include the actual protected slot/marker operations as well as the public surface.
            List<String> operations = new ArrayList<>(List.of(f.name, f.name + "Slot", f.name + "Presence",
                "null" + cap(f.name), "omit" + cap(f.name)));
            if (f.shape.equals("MAP")) operations.add(mapEntryOperation(f.name));
            if (f.shape.equals("MAP") || f.shape.endsWith("_LIST")) operations.add("empty" + cap(f.name));
            for (String operation : operations) {
                String owner = owners.putIfAbsent(operation, f.name);
                // The same field may intentionally overload its operation (e.g. config(Map) / config(key,value)).
                if (owner != null && !owner.equals(f.name))
                    throw error(f.schema, f.path, "generated operation collision " + operation + " with field " + owner);
            }
        }
    }
    private String type(String name, Schema original, JsonNode selection, String path) throws IOException {
        if (!(selection.isObject() || (selection.isBoolean() && selection.asBoolean()))) throw error(original, path, "selection must be true or an object");
        Schema schema = resolve(original, path); check(schema, path);
        JsonNode node = schema.node;
        if (selection.isObject() && !Set.of("object", "array").contains(node.path("type").asText())) throw error(schema, path, "scalar selection must be true");
        if (intOrString(node)) return "IntOrString";
        if (node.has("enum")) {
            reserveType(name, schema, path);
            if (!node.path("type").asText().equals("string") || !node.path("enum").isArray() || node.path("enum").isEmpty())
                throw error(schema, path, "only nonempty string enums supported");
            List<String> tokens = new ArrayList<>();
            for (JsonNode token : node.path("enum")) { if (!token.isTextual() || tokens.contains(token.asText())) throw error(schema, path, "invalid enum"); tokens.add(token.asText()); }
            enums.put(name, tokens); return name;
        }
        return switch (node.path("type").asText()) {
            case "object" -> {
                if (selection.isObject()) yield object(name, schema, selection, path);
                if (node.path("x-kubernetes-preserve-unknown-fields").asBoolean() && !node.has("properties")) yield "Map<String, Object>";
                if (node.path("additionalProperties").isObject()) {
                    if (node.has("properties") || node.has("required")) throw error(schema, path, "hybrid named properties and dynamic Map unsupported");
                    Schema additional = resolve(schema.child("additionalProperties"), path + "/*");
                    String value = type(name + "Value", additional, selection, path + "/*");
                    if (value.equals("IntOrString") || models.containsKey(value) || value.startsWith("Map<") || value.startsWith("List<") || Set.of("Integer", "Long", "BigInteger", "BigDecimal").contains(value) || additional.node.path("nullable").asBoolean()) throw error(schema, path, "only scalar or preserved-unknown Map values supported");
                    yield "Map<String, " + value + ">";
                }
                throw error(schema, path, "object needs explicit field selection or supported dynamic Map schema");
            }
            case "array" -> {
                Schema element = resolve(schema.child("items"), path + "/*");
                String item = type(name + "Item", element, selection, path + "/*");
                if (item.startsWith("Map<") || item.startsWith("List<") || Set.of("Integer", "Long", "BigInteger", "BigDecimal").contains(item) || element.node.path("nullable").asBoolean()) throw error(schema, path, "nested/numeric/nullable collection items unsupported");
                yield "List<" + item + ">";
            }
            case "string" -> "String";
            case "boolean" -> "Boolean";
            case "integer" -> switch (node.path("format").asText()) { case "int32" -> "Integer"; case "int64" -> "Long"; case "" -> "BigInteger"; default -> throw error(schema, path, "unsupported integer format"); };
            case "number" -> "BigDecimal";
            default -> throw error(schema, path, "unsupported/missing type " + node.path("type"));
        };
    }
    private String object(String name, Schema schema, JsonNode selection, String path) throws IOException {
        reserveDslType(name, schema, path);
        JsonNode node = schema.node;
        List<Property> fields = new ArrayList<>(); Set<String> names = new HashSet<>();
        Set<String> required = new HashSet<>(); node.path("required").forEach(n -> required.add(n.asText()));
        for (String r : required) if (!selection.has(r)) throw error(schema, path, "required field excluded from selection: " + r);
        Iterator<Map.Entry<String,JsonNode>> it = selection.fields();
        // The finite selection tree bounds traversal. Repeated object references are expanded only where selected.
        while (it.hasNext()) {
            var entry = it.next(); String external = entry.getKey(); String childPath = path + "/" + external.replace("~", "~0").replace("/", "~1");
            Schema child = schema.child("properties").child(external);
            if (child.node.isMissingNode()) throw error(child, childPath, "selected field does not exist");
            String nativeName = identifier(external, child, childPath);
            if (!names.add(nativeName)) throw error(child, childPath, "field identifier collision");
            // CRD metadata is an explicit enrichment with a different original document location.
            if (external.equals("metadata") && resource.has("metadataOverlay") && !child.node.has("properties")) {
                check(child, childPath);
                if (!child.node.path("type").asText().equals("object") || child.node.properties().stream().anyMatch(e -> !Set.of("type", "description").contains(e.getKey())))
                    throw error(child, childPath, "metadata overlay requires an unconstrained object");
                String overlaySource = "kubernetes-v1.35.0-swagger.json";
                String overlayPointer = resource.path("metadataOverlay").asText();
                if (!pinnedSources.contains(overlaySource))
                    throw error(child, childPath, "metadata overlay source not pinned: " + overlaySource + "#" + overlayPointer);
                coverage.add(Map.of("source", child.source, "schemaPointer", child.pointer, "path", childPath,
                    "explicitOverlaySource", overlaySource, "explicitOverlayPointer", overlayPointer));
                Schema overlay = new Schema(document(overlaySource).at(overlayPointer), overlaySource, overlayPointer);
                if (overlay.node.isMissingNode()) throw error(overlay, childPath, "unresolved metadata overlay");
                child = overlay;
            }
            Schema resolved = resolve(child, childPath);
            String typ = type(name + cap(nativeName), resolved, entry.getValue(), childPath);
            String shape, slot = typ, value = typ;
            if (typ.startsWith("List<")) {
                value = typ.substring(5, typ.length()-1); shape = models.containsKey(value) ? "OBJECT_LIST" : "SCALAR_LIST";
                slot = name + cap(nativeName) + "Items";
                reserveDslType(slot, resolved, childPath);
            } else if (typ.startsWith("Map<")) { shape = "MAP"; value = typ.substring(12, typ.length()-1); }
            else shape = models.containsKey(typ) ? "OBJECT" : "SCALAR";
            fields.add(new Property(nativeName, external, typ, shape, slot, value, childPath,
                resolved.node.path("nullable").asBoolean(), required.contains(external), resolved.node.path("description").asText(), resolved));
        }
        validateOperations(fields);
        coverage.add(Map.of("source", schema.source, "schemaPointer", schema.pointer, "path", path,
            "excludedFields", node.path("properties").properties().stream().map(Map.Entry::getKey).filter(k -> !selection.has(k)).sorted().toList()));
        models.put(name, new Model(name, fields, path.equals("/"+resource.path("name").asText()) ? resource : null));
        return name;
    }
    private static String location(Property f) { return f.path + " (" + f.schema.source + "#" + f.schema.pointer + ")"; }
    private static String quote(String s) { try { return JSON.writeValueAsString(s).replace("$", "\\$"); } catch (IOException e) { throw new IllegalArgumentException(e); } }
    private String header() { return "package " + packageName + "\nimport com.blackbuild.klum.ast.*\nimport com.blackbuild.klum.ast.copy.*\nimport io.schelm.targets.*\n\n// Generated; edit the pinned definitions/selection, then regenerate.\n"; }
    private static String copyPolicy() {
        return "@Overwrite(singles = @Overwrite.Single(OverwriteStrategy.Single.ALWAYS_REPLACE), "
            + "collections = @Overwrite.Collection(OverwriteStrategy.Collection.ALWAYS_REPLACE), "
            + "maps = @Overwrite.Map(OverwriteStrategy.Map.ALWAYS_REPLACE))\n";
    }
    private String emit(Model model) throws IOException {
        StringBuilder b = new StringBuilder(header()).append("@DSL\n").append(copyPolicy());
        if (model.resource != null) b.append("@TargetResource(apiVersion=").append(quote(model.resource.path("apiVersion").asText())).append(", kind=").append(quote(model.resource.path("kind").asText())).append(", scope=TargetResource.Scope.").append(model.resource.path("scope").asText()).append(", schemaSha256=").append(quote(sha(Files.readAllBytes(definitions.resolve(model.resource.path("source").asText()))))).append(")\n");
        b.append("class ").append(model.name).append(" {\n");
        for (Property f : model.fields) {
            if (model.resource != null && (f.external.equals("apiVersion") || f.external.equals("kind"))) continue;
            String n = f.name, c = cap(n), marker = n+"Presence", slot = n+"Slot";
            String itemOp = listItemOperation(n);
            b.append("    /** ").append(f.description.replace("*/", "* /").replace("\n", " ")).append(" */\n")
                .append("    @TargetField(name=").append(quote(f.external)).append(", operation=").append(quote(n)).append(", presence=").append(quote(marker)).append(", schemaPath=").append(quote(location(f))).append(", shape=FieldShape.").append(f.shape).append(", valueType=").append(f.valueType).append(", nullable=").append(f.nullable).append(", required=").append(f.required).append(", itemOperation=").append(quote(itemOp)).append(")\n")
                .append("    @Field(FieldType.PROTECTED) @Struct.Ignore\n    ").append(f.slotType).append(' ').append(slot).append("\n")
                .append("    @Field(FieldType.PROTECTED) @Struct.Ignore\n    PresenceState ").append(marker).append(" = PresenceState.ABSENT\n")
                .append("    ").append(f.type).append(" get").append(c).append("() { ").append(marker).append(" == PresenceState.VALUE ? ").append(f.shape.equals("MAP") ? "TargetValues.copyMap("+slot+")" : slot).append(f.shape.endsWith("_LIST") ? ".elements" : "").append(" : null }\n");
            if (f.shape.equals("OBJECT") || f.shape.endsWith("_LIST")) {
                b.append("    @Builder.Method void ").append(n).append("(@DelegatesToBuilder(").append(f.slotType).append(") Closure<?> body) {\n        if (body == null) { null").append(c).append("(); return }\n        ").append(slot).append("(body)\n        ").append(marker).append(" = PresenceState.VALUE\n    }\n");
                if (f.shape.endsWith("_LIST")) b.append("    @Builder.Method void empty").append(c).append("() { ").append(slot).append(" = null; ").append(slot).append("({}); ").append(marker).append(" = PresenceState.VALUE }\n");
            } else if (f.type.equals("IntOrString")) {
                b.append("    @Builder.Method @Struct.Ignore void ").append(n).append("(IntOrString supplied) {\n")
                    .append("        if (supplied == null) { null").append(c).append("(); return }\n        ").append(slot).append(" = supplied; ").append(marker).append(" = PresenceState.VALUE\n    }\n")
                    .append("    @Builder.Method @Struct.Ignore void ").append(n).append("(Integer supplied) { if (supplied == null) { null").append(c).append("(); return }; ").append(n).append("(IntOrString.of(supplied)) }\n")
                    .append("    @Builder.Method @Struct.Ignore void ").append(n).append("(Number supplied) { if (supplied == null) { null").append(c).append("(); return }; ").append(n).append("(IntOrString.of(supplied)) }\n")
                    .append("    @Builder.Method @Struct.Ignore void ").append(n).append("(String supplied) { if (supplied == null) { null").append(c).append("(); return }; ").append(n).append("(IntOrString.of(supplied)) }\n");
            } else {
                b.append("    @Builder.Method void ").append(n).append('(').append(f.type).append(" supplied) {\n        if (supplied == null) { null").append(c).append("(); return }\n        ").append(slot).append(" = ").append(f.shape.equals("MAP") ? "TargetValues.storeMap(supplied)" : switch(f.type) { case "Integer" -> "TargetValues.int32(supplied, "+quote(location(f))+")"; case "Long" -> "TargetValues.int64(supplied, "+quote(location(f))+")"; case "BigInteger" -> "TargetValues.integer(supplied, "+quote(location(f))+")"; default -> "supplied"; }).append("\n        ").append(marker).append(" = PresenceState.VALUE\n    }\n");
                if (Set.of("Integer", "Long", "BigInteger").contains(f.type)) {
                    String conversion = switch(f.type) { case "Integer" -> "int32"; case "Long" -> "int64"; default -> "integer"; };
                    b.append("    @Builder.Method void ").append(n).append("(Number supplied) { if (supplied == null) { null").append(c).append("(); return }; ").append(n).append("(TargetValues.").append(conversion).append("(supplied, ").append(quote(location(f))).append(")) }\n");
                }
                if (f.shape.equals("MAP")) {
                    String singular = mapEntryOperation(n);
                    b.append("    @Builder.Method void ").append(singular).append("(String key, ").append(f.valueType).append(" supplied) { ").append(slot).append(" = TargetValues.putStored(").append(marker).append(" == PresenceState.VALUE ? ").append(slot).append(" : [:], key, supplied); ").append(marker).append(" = PresenceState.VALUE }\n")
                        .append("    @Builder.Method void empty").append(c).append("() { ").append(slot).append(" = [:]; ").append(marker).append(" = PresenceState.VALUE }\n");
                }
            }
            String clear = f.shape.equals("MAP") ? "[:]" : "null";
            b.append("    @Builder.Method void null").append(c).append("() { ");
            if (f.nullable) b.append(slot).append(" = ").append(clear).append("; ").append(marker).append(" = PresenceState.NULL");
            else b.append("throw new IllegalArgumentException(").append(quote(location(f)+": field is not nullable")).append(')');
            b.append(" }\n    @Builder.Method void omit").append(c).append("() { ").append(slot).append(" = ").append(clear).append("; ").append(marker).append(" = PresenceState.ABSENT }\n\n");
        }
        return b.append("}\n").toString();
    }
    public void generate(JsonNode selection, Path output, String generatorSources) throws Exception {
        // Verify every pinned input before deriving any contract.
        JsonNode pins = JSON.readTree(definitions.resolve("sources.json").toFile());
        for (JsonNode pin : pins) {
            String filename = pin.path("file").asText();
            if (!sha(Files.readAllBytes(definitions.resolve(filename))).equals(pin.path("sha256").asText()))
                throw new IllegalArgumentException("Definition digest mismatch: " + filename);
            pinnedSources.add(filename);
        }
        for (JsonNode r : selection.path("resources")) {
            resource = r;
            String source = r.path("source").asText(), pointer = r.path("pointer").asText();
            if (!pinnedSources.contains(source)) throw new IllegalArgumentException(source + "#: source not pinned");
            Schema original = new Schema(document(source).at(pointer), source, pointer);
            String rootName = r.path("name").asText();
            if (!identifier(rootName, original, "/").equals(rootName)) throw error(original, "/", "root name must be a JVM identifier");
            JsonNode schema = original.node;
            if (schema.isMissingNode()) throw error(original, pointer, "resource pointer missing");
            // Compare requested GVK with the original snapshot, independently of authored values.
            JsonNode doc = document(source);
            boolean gvk;
            if (doc.path("kind").asText().equals("CustomResourceDefinition")) {
                gvk = doc.at("/spec/names/kind").asText().equals(r.path("kind").asText());
                String[] parts = r.path("apiVersion").asText().split("/");
                gvk &= parts.length == 2 && parts[0].equals(doc.at("/spec/group").asText());
                boolean version = false;
                for (JsonNode v : doc.at("/spec/versions")) if ((parts.length == 2 && v.path("name").asText().equals(parts[1])) && v.path("schema").path("openAPIV3Schema").equals(schema)) version = true;
                gvk &= version;
            } else {
                gvk = false;
                for (JsonNode v : schema.path("x-kubernetes-group-version-kind"))
                    if ((v.path("group").asText().isEmpty() ? v.path("version").asText() : v.path("group").asText()+"/"+v.path("version").asText()).equals(r.path("apiVersion").asText()) && v.path("kind").equals(r.path("kind"))) gvk = true;
            }
            if (!gvk) throw error(original, pointer, "GVK does not match original definition");
            try {
                resource = r.deepCopy();
                ((com.fasterxml.jackson.databind.node.ObjectNode) resource).put("scope", OriginalResourceScope.read(doc, r).name());
            } catch (IllegalArgumentException failure) {
                throw error(original, pointer, failure.getMessage());
            }
            type(r.path("name").asText(), original, r.path("fields"), "/"+r.path("name").asText());
        }
        if (Files.exists(output)) try (var paths = Files.walk(output)) { for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(p); }
        Path groovy = output.resolve("groovy/"+packageName.replace('.', '/')); Files.createDirectories(groovy);
        for (Model m : models.values()) {
            Files.writeString(groovy.resolve(m.name+".groovy"), emit(m));
            for (Property f : m.fields) if (f.shape.endsWith("_LIST")) Files.writeString(groovy.resolve(f.slotType+".groovy"), header()+"@DSL\n"+copyPolicy()+"class "+f.slotType+" {\n    @Field(members = '"+listItemOperation(f.name)+"') List<"+f.valueType+"> elements\n}\n");
        }
        for (var e : enums.entrySet()) { List<String> constants = new ArrayList<>(); Set<String> names = new HashSet<>(); for (String token : e.getValue()) {
            String constant = enumConstant(token);
            if (!names.add(constant)) throw new IllegalArgumentException("enum token identifier collision in " + e.getKey() + ": " + token + " -> " + constant);
            constants.add("@Struct.Name("+quote(token)+") " + constant);
        } Files.writeString(groovy.resolve(e.getKey()+".groovy"), header()+"enum "+e.getKey()+" {\n    "+String.join(",\n    ", constants)+"\n}\n"); }
        Map<String,Object> manifest = new LinkedHashMap<>();
        manifest.put("generator", "schelm-selected-targets-java-v1"); manifest.put("generatorSourceSha256", sourceRootsDigest(generatorSources));
        manifest.put("selectionSha256", sha(JSON.writeValueAsBytes(selection))); manifest.put("selection", selection);
        manifest.put("sources", pins); manifest.put("generatedContractSha256", treeDigest(groovy)); manifest.put("coverage", coverage);
        manifest.put("notImplemented", List.of("general OpenAPI/CRD", "recursive generated types", "IntOrString structured input", "general unions/composition (except IntOrString)", "CEL evaluation/embedded resources", "server admission/defaulting/conversion", "Kubernetes topology/patch semantics", "general assertion enforcement by JVM", "multi-version resolver"));
        Path resources = output.resolve("resources/META-INF/schelm/targets"); Files.createDirectories(resources);
        JSON.writeValue(resources.resolve("manifest.json").toFile(), manifest);
        Files.writeString(resources.resolve("selection.json"), JSON.writeValueAsString(selection)+"\n");
        for (JsonNode pin : pins) Files.copy(definitions.resolve(pin.path("file").asText()), resources.resolve(pin.path("file").asText()));
    }
    // Reject ambiguous normalization rather than assign order-dependent suffixes.
    private static String enumConstant(String token) {
        String result = token.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
            .replaceAll("[^a-zA-Z0-9]+", "_").replaceAll("^_+|_+$", "").toUpperCase(Locale.ROOT);
        if (result.isEmpty()) throw new IllegalArgumentException("enum token has no identifier characters: " + token);
        // Uppercase avoids Java/Groovy keywords; prefix numeric/reserved compiler names.
        if (Character.isDigit(result.charAt(0)) || Set.of("VALUES", "VALUE_OF", "META_CLASS").contains(result)) result = "TOKEN_" + result;
        return result;
    }
    public static String sha(byte[] bytes) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); } catch (NoSuchAlgorithmException e) { throw new AssertionError(e); } }
    private static String sourceRootsDigest(String directories) throws IOException {
        StringBuilder hashes = new StringBuilder();
        for (String directory : directories.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator)))
            hashes.append(treeDigest(Path.of(directory))).append('\n');
        return sha(hashes.toString().getBytes(StandardCharsets.UTF_8));
    }
    private static String treeDigest(Path directory) throws IOException {
        StringBuilder b = new StringBuilder();
        try (var paths = Files.walk(directory)) { for (Path p : paths.filter(Files::isRegularFile).sorted().toList()) b.append(directory.relativize(p)).append(':').append(sha(Files.readAllBytes(p))).append('\n'); }
        return sha(b.toString().getBytes(StandardCharsets.UTF_8));
    }
}
