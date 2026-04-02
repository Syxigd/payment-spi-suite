package com.company.payment.spi.test;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;

@PayExtension(name = "testPay", channel = "TEST", scene = "WEB", bizType = "DIRECT", order = 10)
public class TestPayService implements PayService {

    @Override
    public PayResult pay(PayRequest request, PaymentContext context) {
        return PayResult.success("TEST", "TEST-" + request.orderId(), "ok");
    }
}
