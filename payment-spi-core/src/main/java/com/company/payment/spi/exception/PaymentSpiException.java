package com.company.payment.spi.exception;

public class PaymentSpiException extends RuntimeException {
    
    public PaymentSpiException(String message) {
        super(message);
    }
    
    public PaymentSpiException(String message, Throwable cause) {
        super(message, cause);
    }
}
