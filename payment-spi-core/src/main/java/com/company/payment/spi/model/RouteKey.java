package com.company.payment.spi.model;

import java.util.Locale;
import java.util.Objects;

public record RouteKey(String channel, String scene, String bizType) {

    public RouteKey {
        channel = normalizeRequired(channel, "channel");
        scene = normalize(scene);
        bizType = normalize(bizType);
    }

    public static RouteKey of(String channel, String scene, String bizType) {
        return new RouteKey(channel, scene, bizType);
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
        return String.join("/",
                channel,
                scene.isBlank() ? "*" : scene,
                bizType.isBlank() ? "*" : bizType);
    }
}
