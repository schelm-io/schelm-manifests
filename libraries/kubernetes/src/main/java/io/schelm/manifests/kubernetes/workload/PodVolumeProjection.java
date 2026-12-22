// SPDX-License-Identifier: Apache-2.0
package io.schelm.manifests.kubernetes.workload;

import io.schelm.targets.TargetValues;
import io.schelm.targets.TargetWireProjection.EntrySelection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Completed volume and mount semantics for the detached PodSpec wire tree. */
final class PodVolumeProjection {
    private static final Pattern DNS_LABEL = Pattern.compile("[a-z0-9](?:[-a-z0-9]{0,61}[a-z0-9])?");
    private static final List<String> VOLUME_SOURCES = List.of("configMap", "emptyDir", "persistentVolumeClaim", "secret");

    private PodVolumeProjection() {}

    static EntrySelection selectEntries(Map<String, Object> pod, String path) {
        List<Map<String, Object>> volumes = objects(pod, "volumes");
        Map<String, Integer> firstByName = new LinkedHashMap<>();
        for (int index = 0; index < volumes.size(); index++) {
            Map<String, Object> entry = volumes.get(index);
            String name = (String) entry.get("name");
            if (!DNS_LABEL.matcher(name).matches())
                throw new IllegalArgumentException(path + ": volumes[" + index + "] has invalid DNS label '" + name + "'");
            List<String> sources = VOLUME_SOURCES.stream().filter(entry::containsKey).toList();
            if (sources.size() > 1)
                throw new IllegalArgumentException(path + ": volume '" + name + "' at volumes[" + index
                        + "] selects multiple sources " + sources);

            Integer first = firstByName.putIfAbsent(name, index);
            if (first != null && !volumes.get(first).equals(entry)) {
                String difference = firstDifference(volumes.get(first), entry, "");
                throw new IllegalArgumentException(path + ": volume '" + name + "' differs at " + difference
                        + " between volumes[" + first + "] and volumes[" + index + "]");
            }
        }

        validateMounts(pod, path, "containers", firstByName.keySet());
        validateMounts(pod, path, "initContainers", firstByName.keySet());
        if (firstByName.size() == volumes.size()) return null;
        return new EntrySelection("volumes", new ArrayList<>(firstByName.values()));
    }

    private static void validateMounts(Map<String, Object> pod, String path, String collection, Set<String> names) {
        List<Map<String, Object>> containers = objects(pod, collection);
        for (int index = 0; index < containers.size(); index++) {
            Map<String, Object> container = containers.get(index);
            String location = path + ": " + collection + "[" + index + "] ('" + container.get("name") + "')";
            List<Map<String, Object>> mounts = objects(container, "volumeMounts");
            Map<String, Integer> firstByPath = new HashMap<>();
            for (int ordinal = 0; ordinal < mounts.size(); ordinal++) {
                Map<String, Object> mount = mounts.get(ordinal);
                String name = (String) mount.get("name");
                String mountPath = (String) mount.get("mountPath");
                String mountLocation = location + " volumeMounts[" + ordinal + "] for volume '" + name + "'";
                if (!names.contains(name))
                    throw new IllegalArgumentException(mountLocation + " references a volume absent from this Pod");
                if (mountPath.isBlank() || mountPath.contains(":"))
                    throw new IllegalArgumentException(mountLocation + " requires a nonblank mountPath without ':'");
                Integer first = firstByPath.putIfAbsent(mountPath, ordinal);
                if (first != null)
                    throw new IllegalArgumentException(mountLocation + " repeats mountPath '" + mountPath
                            + "' from volumeMounts[" + first + "]");
            }
        }
    }

    @SuppressWarnings("unchecked") // TargetWire validated the OBJECT_LIST descriptors.
    private static List<Map<String, Object>> objects(Map<String, Object> object, String field) {
        return (List<Map<String, Object>>) object.getOrDefault(field, List.of());
    }

    /** Finds the first differing relative pointer using structural wire equality. */
    static String firstDifference(Object first, Object second, String path) {
        if (Objects.equals(first, second)) return null;
        if (first instanceof Map<?, ?> firstMap && second instanceof Map<?, ?> secondMap) {
            Set<String> keys = new TreeSet<>();
            firstMap.keySet().forEach(key -> keys.add((String) key));
            secondMap.keySet().forEach(key -> keys.add((String) key));
            for (String key : keys) {
                String child = TargetValues.pointer(path, key);
                if (!firstMap.containsKey(key) || !secondMap.containsKey(key)) return child;
                String difference = firstDifference(firstMap.get(key), secondMap.get(key), child);
                if (difference != null) return difference;
            }
        }
        if (first instanceof List<?> firstList && second instanceof List<?> secondList) {
            int firstExtra = Math.min(firstList.size(), secondList.size());
            for (int index = 0; index < firstExtra; index++) {
                String difference = firstDifference(firstList.get(index), secondList.get(index),
                        TargetValues.pointer(path, index));
                if (difference != null) return difference;
            }
            return TargetValues.pointer(path, firstExtra);
        }
        return path;
    }
}
