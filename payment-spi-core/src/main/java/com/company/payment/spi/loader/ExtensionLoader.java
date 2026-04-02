package com.company.payment.spi.loader;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.exception.PaymentSpiException;
import com.company.payment.spi.factory.ExtensionFactory;
import com.company.payment.spi.model.ExtensionDescriptor;
import com.company.payment.spi.model.RouteKey;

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
        return sort(descriptors);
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
        return sort(descriptors);
    }

    private <T> ExtensionDescriptor<T> toDescriptor(Class<T> contractType, Class<?> rawType) {
        if (!contractType.isAssignableFrom(rawType)) {
            throw new PaymentSpiException("Illegal extension type " + rawType.getName() + " for " + contractType.getName());
        }
        @SuppressWarnings("unchecked")
        Class<? extends T> implementationType = (Class<? extends T>) rawType;
        T target = extensionFactory.getExtension(contractType, implementationType)
                .orElseThrow(() -> new PaymentSpiException("Cannot create extension " + implementationType.getName()));
        return toDescriptor(contractType, implementationType, target);
    }

    private <T> ExtensionDescriptor<T> toDescriptor(Class<T> contractType,
                                                    Class<? extends T> implementationType,
                                                    T target) {
        PayExtension annotation = implementationType.getAnnotation(PayExtension.class);
        if (annotation == null) {
            throw new PaymentSpiException("Missing @PayExtension on " + implementationType.getName());
        }
        String name = annotation.name().trim();
        if (name.isEmpty()) {
            throw new PaymentSpiException("Extension name must not be blank: " + implementationType.getName());
        }
        return new ExtensionDescriptor<>(
                contractType,
                implementationType,
                name,
                RouteKey.of(annotation.channel(), annotation.scene(), annotation.bizType()),
                annotation.order(),
                annotation.defaultExtension(),
                target
        );
    }

    private <T> List<ExtensionDescriptor<T>> sort(List<ExtensionDescriptor<T>> descriptors) {
        descriptors.sort(Comparator.comparingInt(ExtensionDescriptor<T>::order).reversed());
        return List.copyOf(descriptors);
    }
}
