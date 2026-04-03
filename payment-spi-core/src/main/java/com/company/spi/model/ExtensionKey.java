package com.company.spi.model;

import java.util.Locale;

public record ExtensionKey(String group, String name) {

    public ExtensionKey {
        group = normalize(group);
        name = normalizeRequired(name, "name");
    }

    public static ExtensionKey of(String group, String name) {
        return new ExtensionKey(group, name);
    }

    private static String normalizeRequired(String value, String fieldName) {
        String normalized = normalize(value);
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return normalized;
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return group.isBlank() ? name : group + "/" + name;
    }
}
