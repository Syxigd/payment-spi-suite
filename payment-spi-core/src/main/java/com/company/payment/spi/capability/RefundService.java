package com.company.payment.spi.capability;

import com.company.payment.spi.annotation.SPI;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;

@SPI("refund")
public interface RefundService {

    RefundResult refund(RefundRequest request, PaymentContext context);
}
