package com.company.payment.spi.test;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;

@PayExtension(name = "duplicateA", channel = "DUP", scene = "WEB", bizType = "DIRECT", order = 10)
public class DuplicateRoutePayServiceA implements PayService {

    @Override
    public PayResult pay(PayRequest request, PaymentContext context) {
        return PayResult.success("DUP", "A", "a");
    }
}
