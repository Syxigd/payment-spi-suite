package com.company.payment.spi.capability;

import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;
import com.company.payment.spi.model.PaymentContext;

public interface RefundService {
    
    RefundResult refund(RefundRequest request, PaymentContext context);
}
