package com.company.payment.spi.payment;

import com.company.payment.spi.callback.CallbackIdempotencyStore;
import com.company.payment.spi.capability.CallbackVerifier;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.capability.QueryService;
import com.company.payment.spi.capability.RefundService;
import com.company.payment.spi.model.CallbackHandleResult;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;
import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;
import com.company.payment.spi.model.RouteKey;

public class PaymentFacade {
    
    private final PaymentRouter paymentRouter;
    private final CallbackIdempotencyStore callbackIdempotencyStore;
    
    public PaymentFacade(PaymentRouter paymentRouter, CallbackIdempotencyStore callbackIdempotencyStore) {
        this.paymentRouter = paymentRouter;
        this.callbackIdempotencyStore = callbackIdempotencyStore;
    }
    
    public PayResult pay(PayRequest request, PaymentContext context) {
        RouteKey routeKey = buildRouteKey(request.channel(), request.scene(), request.bizType());
        PayService payService = paymentRouter.routePay(routeKey);
        if (payService == null) {
            return PayResult.failure(request.channel(), "No pay service found for route: " + routeKey);
        }
        return payService.pay(request, context);
    }
    
    public RefundResult refund(RefundRequest request, PaymentContext context) {
        RouteKey routeKey = buildRouteKeyFromChannel(request.channel());
        RefundService refundService = paymentRouter.routeRefund(routeKey);
        if (refundService == null) {
            return RefundResult.failure(request.channel(), "No refund service found for route: " + routeKey);
        }
        return refundService.refund(request, context);
    }
    
    public QueryResult query(QueryRequest request, PaymentContext context) {
        RouteKey routeKey = buildRouteKeyFromChannel(request.channel());
        QueryService queryService = paymentRouter.routeQuery(routeKey);
        if (queryService == null) {
            return QueryResult.failure(request.channel(), "No query service found for route: " + routeKey);
        }
        return queryService.query(request, context);
    }
    
    public CallbackHandleResult verify(CallbackRequest request, PaymentContext context) {
        RouteKey routeKey = buildRouteKeyFromChannel(request.channel());
        CallbackVerifier verifier = paymentRouter.routeCallbackVerifier(routeKey);
        if (verifier == null) {
            return CallbackHandleResult.FAILED;
        }
        
        if (!callbackIdempotencyStore.tryMarkAsProcessed(request.callbackId())) {
            return CallbackHandleResult.DUPLICATE;
        }
        
        CallbackResult result = verifier.verify(request, context);
        return result.success() ? CallbackHandleResult.SUCCESS : CallbackHandleResult.FAILED;
    }
    
    private RouteKey buildRouteKey(String channel, String scene, String bizType) {
        return new RouteKey(channel, scene, bizType);
    }
    
    private RouteKey buildRouteKeyFromChannel(String channel) {
        return new RouteKey(channel, null, null);
    }
}
