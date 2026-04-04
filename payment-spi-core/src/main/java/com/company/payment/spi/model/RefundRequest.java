package com.company.payment.spi.model;

import java.math.BigDecimal;

public record RefundRequest(
    String refundId,
    String orderId,
    String transactionId,
    BigDecimal amount,
    String currency,
    String reason,
    Object extraData
) {
    public String channel() {
        return "";
    }
}
