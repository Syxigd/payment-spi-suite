package com.company.payment.spi.registry;

import com.company.payment.spi.exception.PaymentSpiException;
import com.company.payment.spi.model.ExtensionDescriptor;
import com.company.payment.spi.model.RouteKey;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ExtensionRegistry<T> {

    private final Class<T> contractType;
    private final Map<RouteKey, ExtensionDescriptor<T>> routeMappings;
    private final Map<String, ExtensionDescriptor<T>> nameMappings;
    private final Map<String, ExtensionDescriptor<T>> defaultMappings;

    public ExtensionRegistry(Class<T> contractType, List<ExtensionDescriptor<T>> descriptors) {
        this.contractType = Objects.requireNonNull(contractType, "contractType must not be null.");
        Objects.requireNonNull(descriptors, "descriptors must not be null.");
        Map<RouteKey, ExtensionDescriptor<T>> routeMappings = new HashMap<>();
        Map<String, ExtensionDescriptor<T>> nameMappings = new HashMap<>();
        Map<String, ExtensionDescriptor<T>> defaultMappings = new HashMap<>();
        for (ExtensionDescriptor<T> descriptor : descriptors) {
            ExtensionDescriptor<T> routeConflict = routeMappings.putIfAbsent(descriptor.routeKey(), descriptor);
            if (routeConflict != null) {
                throw new PaymentSpiException("Duplicate route key for " + contractType.getName() + ": " + descriptor.routeKey());
            }
            String normalizedName = normalizeName(descriptor.name());
            ExtensionDescriptor<T> nameConflict = nameMappings.putIfAbsent(normalizedName, descriptor);
            if (nameConflict != null) {
                throw new PaymentSpiException("Duplicate extension name for " + contractType.getName() + ": " + descriptor.name());
            }
            if (descriptor.defaultExtension()) {
                String channel = descriptor.routeKey().channel();
                ExtensionDescriptor<T> defaultConflict = defaultMappings.putIfAbsent(channel, descriptor);
                if (defaultConflict != null) {
                    throw new PaymentSpiException("Duplicate default extension for " + contractType.getName() + " channel " + channel);
                }
            }
        }
        this.routeMappings = Map.copyOf(routeMappings);
        this.nameMappings = Map.copyOf(nameMappings);
        this.defaultMappings = Map.copyOf(defaultMappings);
    }

    public T getByRoute(RouteKey routeKey) {
        ExtensionDescriptor<T> exactMatch = routeMappings.get(routeKey);
        if (exactMatch != null) {
            return exactMatch.target();
        }
        ExtensionDescriptor<T> sceneFallback = routeMappings.get(RouteKey.of(routeKey.channel(), routeKey.scene(), ""));
        if (sceneFallback != null) {
            return sceneFallback.target();
        }
        ExtensionDescriptor<T> bizTypeFallback = routeMappings.get(RouteKey.of(routeKey.channel(), "", routeKey.bizType()));
        if (bizTypeFallback != null) {
            return bizTypeFallback.target();
        }
        ExtensionDescriptor<T> channelFallback = routeMappings.get(RouteKey.of(routeKey.channel(), "", ""));
        if (channelFallback != null) {
            return channelFallback.target();
        }
        ExtensionDescriptor<T> defaultDescriptor = defaultMappings.get(routeKey.channel());
        if (defaultDescriptor != null) {
            return defaultDescriptor.target();
        }
        throw new PaymentSpiException("No extension found for " + contractType.getName() + " route " + routeKey);
    }

    public T getByName(String name) {
        ExtensionDescriptor<T> descriptor = nameMappings.get(normalizeName(name));
        if (descriptor == null) {
            throw new PaymentSpiException("No extension found for " + contractType.getName() + " name " + name);
        }
        return descriptor.target();
    }

    public Map<RouteKey, ExtensionDescriptor<T>> routeMappings() {
        return routeMappings;
    }

    public Map<String, ExtensionDescriptor<T>> nameMappings() {
        return nameMappings;
    }

    private String normalizeName(String name) {
        Objects.requireNonNull(name, "name must not be null.");
        return name.trim().toUpperCase(Locale.ROOT);
    }
}
