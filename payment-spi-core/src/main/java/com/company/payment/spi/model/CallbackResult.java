package com.company.payment.spi.model;

public record CallbackResult(boolean success, String channel, String message) {

    public static CallbackResult success(String channel, String message) {
        return new CallbackResult(true, channel, message);
    }

    public static CallbackResult failure(String channel, String message) {
        return new CallbackResult(false, channel, message);
    }
}
