package com.company.payment.spi.callback;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCallbackIdempotencyStore implements CallbackIdempotencyStore {
    
    private final Set<String> processedIds = ConcurrentHashMap.newKeySet();
    
    @Override
    public boolean tryMarkAsProcessed(String callbackId) {
        return processedIds.add(callbackId);
    }
    
    @Override
    public void clear() {
        processedIds.clear();
    }
}
