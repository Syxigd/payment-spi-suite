package com.company.payment.spi.model;

import java.util.Map;

public record CallbackRequest(
    String callbackId,
    String channel,
    Map<String, String> parameters,
    Object rawData,
    Object extraData
) {
}
