package com.company.payment.spi.capability;

import com.company.payment.spi.annotation.SPI;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;

@SPI("pay")
public interface PayService {

    PayResult pay(PayRequest request, PaymentContext context);
}
