package com.company.payment.spi.model;

public record QueryResult(boolean success, String channel, String orderStatus, String message) {

    public static QueryResult success(String channel, String orderStatus, String message) {
        return new QueryResult(true, channel, orderStatus, message);
    }

    public static QueryResult failure(String channel, String message) {
        return new QueryResult(false, channel, "", message);
    }
}
