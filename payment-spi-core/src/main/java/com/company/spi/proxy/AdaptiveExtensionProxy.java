package com.company.spi.proxy;

import com.company.spi.annotation.Adaptive;
import com.company.spi.registry.ExtensionRegistry;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;

public class AdaptiveExtensionProxy<T> implements InvocationHandler {

    private final ExtensionRegistry<T> registry;
    private final Class<T> contractType;

    public AdaptiveExtensionProxy(ExtensionRegistry<T> registry, Class<T> contractType) {
        this.registry = registry;
        this.contractType = contractType;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Adaptive adaptive = method.getAnnotation(Adaptive.class);
        if (adaptive == null) {
            throw new UnsupportedOperationException("Method " + method.getName() + " is not annotated with @Adaptive");
        }

        String[] paramNames = adaptive.value();
        if (paramNames.length == 0) {
            throw new IllegalStateException("@Adaptive value must not be empty on method " + method.getName());
        }

        Map<String, String> params = extractParams(args);
        String extensionName = null;
        for (String paramName : paramNames) {
            extensionName = params.get(paramName);
            if (extensionName != null && !extensionName.isEmpty()) {
                break;
            }
        }

        if (extensionName == null || extensionName.isEmpty()) {
            throw new IllegalArgumentException("Cannot determine extension name from parameters: " + String.join(", ", paramNames));
        }

        T extension = registry.getByName(extensionName);
        return method.invoke(extension, args);
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> extractParams(Object[] args) {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException("Method arguments must contain a Map<String, String> parameter");
        }
        for (Object arg : args) {
            if (arg instanceof Map) {
                return (Map<String, String>) arg;
            }
        }
        throw new IllegalArgumentException("No Map<String, String> parameter found in method arguments");
    }
}
