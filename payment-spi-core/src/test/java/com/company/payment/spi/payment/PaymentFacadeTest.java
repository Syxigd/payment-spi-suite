package com.company.payment.spi.payment;

import com.company.payment.spi.callback.InMemoryCallbackIdempotencyStore;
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
import com.company.payment.spi.registry.ExtensionRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentFacadeTest {

    @Test
    void shouldMarkDuplicateCallbackWhenHandledTwice() {
        PaymentFacade paymentFacade = new PaymentFacade(
                new PaymentRouter(
                        new ExtensionRegistry<>(PayService.class, java.util.List.of()),
                        new ExtensionRegistry<>(RefundService.class, java.util.List.of()),
                        new ExtensionRegistry<>(QueryService.class, java.util.List.of()),
                        new ExtensionRegistry<>(CallbackVerifier.class, java.util.List.of(
                                new com.company.payment.spi.model.ExtensionDescriptor<>(
                                        CallbackVerifier.class,
                                        TestCallbackVerifier.class,
                                        "testCallbackVerifier",
                                        com.company.payment.spi.model.RouteKey.of("ALIPAY", "QR", "NATIVE"),
                                        1,
                                        true,
                                        new TestCallbackVerifier()
                                )
                        ))
                ),
                new InMemoryCallbackIdempotencyStore()
        );

        CallbackRequest request = new CallbackRequest("ALIPAY", "QR", "NATIVE", "cb-001", java.util.Map.of("tradeStatus", "SUCCESS"));

        CallbackHandleResult first = paymentFacade.handleCallback(request, PaymentContext.empty());
        CallbackHandleResult second = paymentFacade.handleCallback(request, PaymentContext.empty());

        assertTrue(first.success());
        assertFalse(first.duplicate());
        assertTrue(second.success());
        assertTrue(second.duplicate());
        assertEquals("cb-001", second.callbackId());
    }

    static class TestCallbackVerifier implements CallbackVerifier {

        @Override
        public CallbackResult verify(CallbackRequest request, PaymentContext context) {
            return CallbackResult.success(request.channel(), "verified");
        }
    }
}
