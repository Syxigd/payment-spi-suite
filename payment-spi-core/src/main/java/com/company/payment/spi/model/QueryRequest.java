package com.company.payment.spi.model;

public record QueryRequest(
    String orderId,
    String transactionId,
    String channel,
    Object extraData
) {
}
