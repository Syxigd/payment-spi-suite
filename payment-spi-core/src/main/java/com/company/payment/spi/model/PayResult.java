package com.company.payment.spi.model;

public record PayResult(
    boolean success,
    String channel,
    String transactionId,
    String message,
    Object extraData
) {
    public static PayResult success(String channel, String transactionId, String message) {
        return new PayResult(true, channel, transactionId, message, null);
    }
    
    public static PayResult failure(String channel, String message) {
        return new PayResult(false, channel, null, message, null);
    }
}
