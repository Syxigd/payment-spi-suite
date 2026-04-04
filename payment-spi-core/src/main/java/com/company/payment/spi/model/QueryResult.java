package com.company.payment.spi.model;

public record QueryResult(
    boolean success,
    String channel,
    String status,
    String message,
    Object extraData
) {
    public static QueryResult success(String channel, String status, String message) {
        return new QueryResult(true, channel, status, message, null);
    }
    
    public static QueryResult failure(String channel, String message) {
        return new QueryResult(false, channel, null, message, null);
    }
}
