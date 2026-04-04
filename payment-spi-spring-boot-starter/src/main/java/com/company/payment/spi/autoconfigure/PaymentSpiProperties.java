package com.company.payment.spi.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "payment.spi")
public class PaymentSpiProperties {
    
    private boolean preferSpringBeans = true;
    
    private boolean enableCallbackIdempotency = true;
    
    public boolean isPreferSpringBeans() {
        return preferSpringBeans;
    }
    
    public void setPreferSpringBeans(boolean preferSpringBeans) {
        this.preferSpringBeans = preferSpringBeans;
    }
    
    public boolean isEnableCallbackIdempotency() {
        return enableCallbackIdempotency;
    }
    
    public void setEnableCallbackIdempotency(boolean enableCallbackIdempotency) {
        this.enableCallbackIdempotency = enableCallbackIdempotency;
    }
}
