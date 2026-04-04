package com.company.payment.spi.model;

public record RefundResult(
    boolean success,
    String channel,
    String refundTransactionId,
    String message,
    Object extraData
) {
    public static RefundResult success(String channel, String refundTransactionId, String message) {
        return new RefundResult(true, channel, refundTransactionId, message, null);
    }
    
    public static RefundResult failure(String channel, String message) {
        return new RefundResult(false, channel, null, message, null);
    }
}
