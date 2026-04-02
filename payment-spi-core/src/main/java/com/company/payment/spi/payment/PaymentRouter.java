package com.company.payment.spi.payment;

import com.company.payment.spi.capability.CallbackVerifier;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.capability.QueryService;
import com.company.payment.spi.capability.RefundService;
import com.company.payment.spi.model.RouteKey;
import com.company.payment.spi.registry.ExtensionRegistry;

public class PaymentRouter {

    private final ExtensionRegistry<PayService> payRegistry;
    private final ExtensionRegistry<RefundService> refundRegistry;
    private final ExtensionRegistry<QueryService> queryRegistry;
    private final ExtensionRegistry<CallbackVerifier> callbackRegistry;

    public PaymentRouter(ExtensionRegistry<PayService> payRegistry,
                         ExtensionRegistry<RefundService> refundRegistry,
                         ExtensionRegistry<QueryService> queryRegistry,
                         ExtensionRegistry<CallbackVerifier> callbackRegistry) {
        this.payRegistry = payRegistry;
        this.refundRegistry = refundRegistry;
        this.queryRegistry = queryRegistry;
        this.callbackRegistry = callbackRegistry;
    }

    public PayService routePay(RouteKey routeKey) {
        return payRegistry.getByRoute(routeKey);
    }

    public RefundService routeRefund(RouteKey routeKey) {
        return refundRegistry.getByRoute(routeKey);
    }

    public QueryService routeQuery(RouteKey routeKey) {
        return queryRegistry.getByRoute(routeKey);
    }

    public CallbackVerifier routeCallback(RouteKey routeKey) {
        return callbackRegistry.getByRoute(routeKey);
    }
}
