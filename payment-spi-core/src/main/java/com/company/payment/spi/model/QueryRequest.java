package com.company.payment.spi.model;

import java.util.Map;
import java.util.Objects;

public record QueryRequest(String channel,
                           String scene,
                           String bizType,
                           String orderId,
                           Map<String, String> payload) {

    public QueryRequest {
        Objects.requireNonNull(orderId, "orderId must not be null.");
        payload = payload == null ? Map.of() : Map.copyOf(payload);
    }

    public RouteKey routeKey() {
        return RouteKey.of(channel, scene, bizType);
    }
}
