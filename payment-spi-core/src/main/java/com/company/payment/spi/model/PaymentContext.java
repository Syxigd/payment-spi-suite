package com.company.payment.spi.model;

import java.util.Map;

public record PaymentContext(Map<String, String> attributes) {

    public PaymentContext {
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }

    public static PaymentContext empty() {
        return new PaymentContext(Map.of());
    }

    public static PaymentContext of(Map<String, String> attributes) {
        return new PaymentContext(attributes);
    }
}
