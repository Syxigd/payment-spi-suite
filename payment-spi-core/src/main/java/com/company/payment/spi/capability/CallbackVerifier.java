package com.company.payment.spi.capability;

import com.company.payment.spi.annotation.SPI;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PaymentContext;

@SPI("callbackVerifier")
public interface CallbackVerifier {

    CallbackResult verify(CallbackRequest request, PaymentContext context);
}
