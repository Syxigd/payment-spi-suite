package com.company.payment.spi.payment;

import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;
import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;

public class PaymentFacade {

    private final PaymentRouter paymentRouter;

    public PaymentFacade(PaymentRouter paymentRouter) {
        this.paymentRouter = paymentRouter;
    }

    public PayResult pay(PayRequest request, PaymentContext context) {
        return paymentRouter.routePay(request.routeKey()).pay(request, context);
    }

    public RefundResult refund(RefundRequest request, PaymentContext context) {
        return paymentRouter.routeRefund(request.routeKey()).refund(request, context);
    }

    public QueryResult query(QueryRequest request, PaymentContext context) {
        return paymentRouter.routeQuery(request.routeKey()).query(request, context);
    }

    public CallbackResult verify(CallbackRequest request, PaymentContext context) {
        return paymentRouter.routeCallback(request.routeKey()).verify(request, context);
    }
}
