package com.company.spi.loader;

import com.company.spi.annotation.Extension;
import com.company.spi.factory.ExtensionFactory;
import com.company.spi.model.ExtensionDescriptor;
import com.company.spi.model.ExtensionKey;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

public class ExtensionLoader {

    private final ExtensionFactory extensionFactory;

    public ExtensionLoader(ExtensionFactory extensionFactory) {
        this.extensionFactory = extensionFactory;
    }

    public <T> List<ExtensionDescriptor<T>> load(Class<T> contractType) {
        return load(contractType, Thread.currentThread().getContextClassLoader());
    }

    public <T> List<ExtensionDescriptor<T>> load(Class<T> contractType, ClassLoader classLoader) {
        List<ExtensionDescriptor<T>> descriptors = new ArrayList<>();
        ServiceLoader<T> serviceLoader = ServiceLoader.load(contractType, classLoader);
        for (ServiceLoader.Provider<T> provider : serviceLoader.stream().toList()) {
            descriptors.add(toDescriptor(contractType, provider.type()));
        }
        return wrapAndSort(descriptors);
    }

    public <T> List<ExtensionDescriptor<T>> loadFromInstances(Class<T> contractType, Collection<? extends T> instances) {
        Map<Class<? extends T>, T> instancesByType = new LinkedHashMap<>();
        for (T instance : instances) {
            @SuppressWarnings("unchecked")
            Class<? extends T> implementationType = (Class<? extends T>) instance.getClass();
            instancesByType.put(implementationType, instance);
        }
        return loadFromMappings(contractType, instancesByType);
    }

    public <T> List<ExtensionDescriptor<T>> loadFromMappings(Class<T> contractType,
                                                             Map<Class<? extends T>, ? extends T> instancesByType) {
        List<ExtensionDescriptor<T>> descriptors = new ArrayList<>();
        for (Map.Entry<Class<? extends T>, ? extends T> entry : instancesByType.entrySet()) {
            descriptors.add(toDescriptor(contractType, entry.getKey(), entry.getValue()));
        }
        return wrapAndSort(descriptors);
    }

    private <T> ExtensionDescriptor<T> toDescriptor(Class<T> contractType, Class<?> rawType) {
        if (!contractType.isAssignableFrom(rawType)) {
            throw new IllegalArgumentException("Illegal extension type " + rawType.getName() + " for " + contractType.getName());
        }
        @SuppressWarnings("unchecked")
        Class<? extends T> implementationType = (Class<? extends T>) rawType;
        T target = extensionFactory.getExtension(contractType, implementationType)
                .orElseThrow(() -> new IllegalStateException("Cannot create extension " + implementationType.getName()));
        return toDescriptor(contractType, implementationType, target);
    }

    private <T> ExtensionDescriptor<T> toDescriptor(Class<T> contractType,
                                                    Class<? extends T> implementationType,
                                                    T target) {
        Extension annotation = implementationType.getAnnotation(Extension.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Missing @Extension on " + implementationType.getName());
        }
        String name = annotation.name().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Extension name must not be blank: " + implementationType.getName());
        }

        com.company.spi.annotation.Activate activate = implementationType.getAnnotation(com.company.spi.annotation.Activate.class);
        String[] activateGroups = activate != null ? activate.group() : new String[0];
        String[] activateValues = activate != null ? activate.value() : new String[0];
        int activateOrder = activate != null ? activate.order() : 0;

        return new ExtensionDescriptor<>(
                contractType,
                implementationType,
                name,
                annotation.group(),
                annotation.tags(),
                ExtensionKey.of(annotation.group(), name),
                annotation.order(),
                annotation.defaultExtension(),
                annotation.wrapper(),
                activateGroups,
                activateValues,
                activateOrder,
                target
        );
    }

    private <T> List<ExtensionDescriptor<T>> sort(List<ExtensionDescriptor<T>> descriptors) {
        descriptors.sort(Comparator.comparingInt(ExtensionDescriptor<T>::order).reversed());
        return List.copyOf(descriptors);
    }

    private <T> List<ExtensionDescriptor<T>> wrapAndSort(List<ExtensionDescriptor<T>> descriptors) {
        List<ExtensionDescriptor<T>> wrappers = new ArrayList<>();
        List<ExtensionDescriptor<T>> extensions = new ArrayList<>();

        for (ExtensionDescriptor<T> descriptor : descriptors) {
            if (descriptor.wrapper()) {
                wrappers.add(descriptor);
            } else {
                extensions.add(descriptor);
            }
        }

        for (ExtensionDescriptor<T> extension : extensions) {
            T wrapped = extension.target();
            for (ExtensionDescriptor<T> wrapper : wrappers) {
                wrapped = wrapExtension(extension.contractType(), wrapper.implementationType(), wrapped);
            }
            extension = new ExtensionDescriptor<>(
                extension.contractType(), extension.implementationType(), extension.name(),
                extension.group(), extension.tags(), extension.extensionKey(),
                extension.order(), extension.defaultExtension(), extension.wrapper(),
                extension.activateGroups(), extension.activateValues(), extension.activateOrder(), wrapped
            );
            descriptors.set(descriptors.indexOf(extension), extension);
        }

        return sort(descriptors.stream().filter(d -> !d.wrapper()).toList());
    }

    private <T> T wrapExtension(Class<T> contractType, Class<? extends T> wrapperType, T target) {
        try {
            return wrapperType.getConstructor(contractType).newInstance(target);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot wrap extension with " + wrapperType.getName() +
                ". Wrapper must have constructor with single parameter of type " + contractType.getName(), e);
        }
    }
}
