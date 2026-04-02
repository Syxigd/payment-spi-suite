package com.company.payment.spi.test;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;

@PayExtension(name = "fallbackPay", channel = "TEST", order = 1, defaultExtension = true)
public class FallbackPayService implements PayService {

    @Override
    public PayResult pay(PayRequest request, PaymentContext context) {
        return PayResult.success("TEST", "FALLBACK-" + request.orderId(), "fallback");
    }
}
