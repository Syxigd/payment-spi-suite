package com.company.payment.spi.model;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

public record RefundRequest(String channel,
                            String scene,
                            String bizType,
                            String orderId,
                            String refundId,
                            BigDecimal amount,
                            Map<String, String> payload) {

    public RefundRequest {
        Objects.requireNonNull(orderId, "orderId must not be null.");
        Objects.requireNonNull(refundId, "refundId must not be null.");
        Objects.requireNonNull(amount, "amount must not be null.");
        payload = payload == null ? Map.of() : Map.copyOf(payload);
    }

    public RouteKey routeKey() {
        return RouteKey.of(channel, scene, bizType);
    }
}
