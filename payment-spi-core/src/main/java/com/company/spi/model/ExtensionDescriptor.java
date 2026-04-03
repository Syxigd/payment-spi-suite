package com.company.spi.model;

import java.util.Arrays;
import java.util.Objects;

public record ExtensionDescriptor<T>(Class<T> contractType,
                                     Class<? extends T> implementationType,
                                     String name,
                                     String group,
                                     String[] tags,
                                     ExtensionKey extensionKey,
                                     int order,
                                     boolean defaultExtension,
                                     boolean wrapper,
                                     String[] activateGroups,
                                     String[] activateValues,
                                     int activateOrder,
                                     T target) {

    public ExtensionDescriptor {
        Objects.requireNonNull(contractType, "contractType must not be null.");
        Objects.requireNonNull(implementationType, "implementationType must not be null.");
        Objects.requireNonNull(name, "name must not be null.");
        Objects.requireNonNull(extensionKey, "extensionKey must not be null.");
        Objects.requireNonNull(target, "target must not be null.");
        tags = tags == null ? new String[0] : Arrays.copyOf(tags, tags.length);
        group = group == null ? "" : group;
        activateGroups = activateGroups == null ? new String[0] : Arrays.copyOf(activateGroups, activateGroups.length);
        activateValues = activateValues == null ? new String[0] : Arrays.copyOf(activateValues, activateValues.length);
    }
}
