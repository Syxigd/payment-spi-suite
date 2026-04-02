package com.company.payment.spi.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "payment.spi")
public class PaymentSpiProperties {

    private boolean preferSpringBeans = true;

    public boolean isPreferSpringBeans() {
        return preferSpringBeans;
    }

    public void setPreferSpringBeans(boolean preferSpringBeans) {
        this.preferSpringBeans = preferSpringBeans;
    }
}
