package com.company.payment.spi.test;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.capability.CallbackVerifier;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.capability.QueryService;
import com.company.payment.spi.capability.RefundService;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;
import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;
import org.springframework.stereotype.Component;

@Component
@PayExtension(name = "springPay", channel = "SPRING", scene = "WEB", bizType = "DIRECT", defaultExtension = true)
public class SpringManagedPayService implements PayService, RefundService, QueryService, CallbackVerifier {

    @Override
    public PayResult pay(PayRequest request, PaymentContext context) {
        return PayResult.success("SPRING", "SPRING-" + request.orderId(), "spring bean");
    }

    @Override
    public RefundResult refund(RefundRequest request, PaymentContext context) {
        return RefundResult.success("SPRING", "SPRING-R-" + request.refundId(), "spring bean");
    }

    @Override
    public QueryResult query(QueryRequest request, PaymentContext context) {
        return QueryResult.success("SPRING", "SUCCESS", "spring bean");
    }

    @Override
    public CallbackResult verify(CallbackRequest request, PaymentContext context) {
        return CallbackResult.success("SPRING", "spring bean");
    }
}
