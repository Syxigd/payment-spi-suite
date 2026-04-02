package com.company.payment.spi.model;

import java.util.Objects;

public record ExtensionDescriptor<T>(Class<T> contractType,
                                     Class<? extends T> implementationType,
                                     String name,
                                     RouteKey routeKey,
                                     int order,
                                     boolean defaultExtension,
                                     T target) {

    public ExtensionDescriptor {
        Objects.requireNonNull(contractType, "contractType must not be null.");
        Objects.requireNonNull(implementationType, "implementationType must not be null.");
        Objects.requireNonNull(name, "name must not be null.");
        Objects.requireNonNull(routeKey, "routeKey must not be null.");
        Objects.requireNonNull(target, "target must not be null.");
    }
}
