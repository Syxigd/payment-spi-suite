package com.company.spi.registry;

import com.company.spi.model.ExtensionDescriptor;
import com.company.spi.model.ExtensionKey;
import com.company.spi.proxy.AdaptiveExtensionProxy;

import java.lang.reflect.Proxy;
import java.util.*;
import java.util.stream.Collectors;

public class ExtensionRegistry<T> {

    private final Class<T> contractType;
    private final Map<ExtensionKey, ExtensionDescriptor<T>> keyMappings;
    private final Map<String, ExtensionDescriptor<T>> nameMappings;
    private final Map<String, ExtensionDescriptor<T>> defaultByGroup;

    public ExtensionRegistry(Class<T> contractType, List<ExtensionDescriptor<T>> descriptors) {
        this.contractType = Objects.requireNonNull(contractType, "contractType must not be null.");
        Objects.requireNonNull(descriptors, "descriptors must not be null.");

        Map<ExtensionKey, ExtensionDescriptor<T>> keyMappings = new HashMap<>();
        Map<String, ExtensionDescriptor<T>> nameMappings = new HashMap<>();
        Map<String, ExtensionDescriptor<T>> defaultByGroup = new HashMap<>();

        for (ExtensionDescriptor<T> descriptor : descriptors) {
            ExtensionDescriptor<T> keyConflict = keyMappings.putIfAbsent(descriptor.extensionKey(), descriptor);
            if (keyConflict != null) {
                throw new IllegalStateException("Duplicate extension key for " + contractType.getName() + ": " + descriptor.extensionKey());
            }

            String normalizedName = normalizeName(descriptor.name());
            ExtensionDescriptor<T> nameConflict = nameMappings.putIfAbsent(normalizedName, descriptor);
            if (nameConflict != null) {
                throw new IllegalStateException("Duplicate extension name for " + contractType.getName() + ": " + descriptor.name());
            }

            if (descriptor.defaultExtension()) {
                String group = descriptor.extensionKey().group();
                ExtensionDescriptor<T> defaultConflict = defaultByGroup.putIfAbsent(group, descriptor);
                if (defaultConflict != null) {
                    throw new IllegalStateException("Duplicate default extension for " + contractType.getName() + " group " + group);
                }
            }
        }

        this.keyMappings = Map.copyOf(keyMappings);
        this.nameMappings = Map.copyOf(nameMappings);
        this.defaultByGroup = Map.copyOf(defaultByGroup);
    }

    public T getByKey(ExtensionKey key) {
        ExtensionDescriptor<T> descriptor = keyMappings.get(key);
        if (descriptor != null) {
            return descriptor.target();
        }

        ExtensionDescriptor<T> defaultDescriptor = defaultByGroup.get(key.group());
        if (defaultDescriptor != null) {
            return defaultDescriptor.target();
        }

        throw new IllegalArgumentException("No extension found for " + contractType.getName() + " key " + key);
    }

    public T getByName(String name) {
        ExtensionDescriptor<T> descriptor = nameMappings.get(normalizeName(name));
        if (descriptor == null) {
            throw new IllegalArgumentException("No extension found for " + contractType.getName() + " name " + name);
        }
        return descriptor.target();
    }

    public List<T> getByTag(String tag) {
        String normalizedTag = normalizeName(tag);
        return keyMappings.values().stream()
                .filter(d -> Arrays.stream(d.tags()).anyMatch(t -> normalizeName(t).equals(normalizedTag)))
                .map(ExtensionDescriptor::target)
                .collect(Collectors.toList());
    }

    public List<T> getActivated(Map<String, String> context) {
        String contextGroup = context.getOrDefault("group", "");
        return keyMappings.values().stream()
                .filter(d -> d.activateGroups().length > 0 || d.activateValues().length > 0)
                .filter(d -> matchActivate(d, contextGroup, context))
                .sorted(Comparator.comparingInt(ExtensionDescriptor<T>::activateOrder).reversed())
                .map(ExtensionDescriptor::target)
                .collect(Collectors.toList());
    }

    private boolean matchActivate(ExtensionDescriptor<T> descriptor, String contextGroup, Map<String, String> context) {
        if (descriptor.activateGroups().length > 0) {
            boolean groupMatch = Arrays.asList(descriptor.activateGroups()).contains(contextGroup);
            if (!groupMatch) return false;
        }
        if (descriptor.activateValues().length > 0) {
            for (String key : descriptor.activateValues()) {
                if (!context.containsKey(key)) return false;
            }
        }
        return true;
    }

    public Map<ExtensionKey, ExtensionDescriptor<T>> keyMappings() {
        return keyMappings;
    }

    public Map<String, ExtensionDescriptor<T>> nameMappings() {
        return nameMappings;
    }

    @SuppressWarnings("unchecked")
    public T getAdaptive() {
        return (T) Proxy.newProxyInstance(
            contractType.getClassLoader(),
            new Class<?>[]{contractType},
            new AdaptiveExtensionProxy<>(this, contractType)
        );
    }

    private String normalizeName(String name) {
        Objects.requireNonNull(name, "name must not be null.");
        return name.trim().toUpperCase(Locale.ROOT);
    }
}
