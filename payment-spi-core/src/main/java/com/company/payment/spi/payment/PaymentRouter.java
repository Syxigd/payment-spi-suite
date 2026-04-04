package com.company.payment.spi.payment;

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
import com.company.payment.spi.model.RouteKey;
import com.company.payment.spi.registry.ExtensionRegistry;

public class PaymentRouter {
    
    private final ExtensionRegistry<PayService> payServiceRegistry;
    private final ExtensionRegistry<RefundService> refundServiceRegistry;
    private final ExtensionRegistry<QueryService> queryServiceRegistry;
    private final ExtensionRegistry<CallbackVerifier> callbackVerifierRegistry;
    
    public PaymentRouter(ExtensionRegistry<PayService> payServiceRegistry,
                        ExtensionRegistry<RefundService> refundServiceRegistry,
                        ExtensionRegistry<QueryService> queryServiceRegistry,
                        ExtensionRegistry<CallbackVerifier> callbackVerifierRegistry) {
        this.payServiceRegistry = payServiceRegistry;
        this.refundServiceRegistry = refundServiceRegistry;
        this.queryServiceRegistry = queryServiceRegistry;
        this.callbackVerifierRegistry = callbackVerifierRegistry;
    }
    
    public PayService routePay(RouteKey routeKey) {
        return payServiceRegistry.get(routeKey);
    }
    
    public RefundService routeRefund(RouteKey routeKey) {
        return refundServiceRegistry.get(routeKey);
    }
    
    public QueryService routeQuery(RouteKey routeKey) {
        return queryServiceRegistry.get(routeKey);
    }
    
    public CallbackVerifier routeCallbackVerifier(RouteKey routeKey) {
        return callbackVerifierRegistry.get(routeKey);
    }
}
