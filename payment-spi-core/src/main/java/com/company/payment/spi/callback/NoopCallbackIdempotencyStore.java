package com.company.payment.spi.callback;

public class NoopCallbackIdempotencyStore implements CallbackIdempotencyStore {
    
    @Override
    public boolean tryMarkAsProcessed(String callbackId) {
        return true;
    }
    
    @Override
    public void clear() {
        // No-op
    }
}
