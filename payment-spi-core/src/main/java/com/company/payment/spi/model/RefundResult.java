package com.company.payment.spi.model;

public record RefundResult(boolean success, String channel, String refundNo, String message) {

    public static RefundResult success(String channel, String refundNo, String message) {
        return new RefundResult(true, channel, refundNo, message);
    }

    public static RefundResult failure(String channel, String message) {
        return new RefundResult(false, channel, "", message);
    }
}
