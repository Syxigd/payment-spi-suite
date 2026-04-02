package com.company.payment.spi.test;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;

@PayExtension(name = "duplicateB", channel = "DUP", scene = "WEB", bizType = "DIRECT", order = 5)
public class DuplicateRoutePayServiceB implements PayService {

    @Override
    public PayResult pay(PayRequest request, PaymentContext context) {
        return PayResult.success("DUP", "B", "b");
    }
}
