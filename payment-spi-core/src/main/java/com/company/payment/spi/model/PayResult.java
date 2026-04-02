package com.company.payment.spi.model;

public record PayResult(boolean success, String channel, String externalTradeNo, String message) {

    public static PayResult success(String channel, String externalTradeNo, String message) {
        return new PayResult(true, channel, externalTradeNo, message);
    }

    public static PayResult failure(String channel, String message) {
        return new PayResult(false, channel, "", message);
    }
}
