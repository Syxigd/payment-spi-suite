package com.company.payment.spi.callback;

public interface CallbackIdempotencyStore {
    
    boolean tryMarkAsProcessed(String callbackId);
    
    void clear();
}
