package com.company.payment.spi.factory;

import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultExtensionFactory implements ExtensionFactory {

    private final Map<Class<?>, Object> singletons = new ConcurrentHashMap<>();

    @Override
    public <T> Optional<T> getExtension(Class<T> contractType, Class<? extends T> implementationType) {
        Object target = singletons.computeIfAbsent(implementationType, this::instantiate);
        return Optional.of(contractType.cast(target));
    }

    private Object instantiate(Class<?> implementationType) {
        try {
            Constructor<?> constructor = implementationType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot instantiate extension: " + implementationType.getName(), ex);
        }
    }
}
