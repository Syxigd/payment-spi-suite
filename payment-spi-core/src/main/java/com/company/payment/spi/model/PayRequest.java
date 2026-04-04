package com.company.payment.spi.model;

import java.math.BigDecimal;

public record PayRequest(
    String orderId,
    BigDecimal amount,
    String currency,
    String channel,
    String scene,
    String bizType,
    Object extraData
) {
}
