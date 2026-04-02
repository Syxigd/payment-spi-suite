package com.company.payment.spi.model;

import java.util.Map;

public record CallbackRequest(String channel,
                              String scene,
                              String bizType,
                              Map<String, String> payload) {

    public CallbackRequest {
        payload = payload == null ? Map.of() : Map.copyOf(payload);
    }

    public RouteKey routeKey() {
        return RouteKey.of(channel, scene, bizType);
    }
}
