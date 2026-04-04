package com.company.payment.spi.model;

import java.util.HashMap;
import java.util.Map;

public record PaymentContext(
    Map<String, Object> attributes
) {
    public static PaymentContext empty() {
        return new PaymentContext(new HashMap<>());
    }
    
    public static PaymentContext of(Map<String, Object> attributes) {
        return new PaymentContext(attributes != null ? attributes : new HashMap<>());
    }
    
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key) {
        return (T) attributes.get(key);
    }
    
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }
}
