package com.company.payment.spi.payment;

import com.company.payment.spi.callback.InMemoryCallbackIdempotencyStore;
import com.company.payment.spi.capability.CallbackVerifier;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.capability.QueryService;
import com.company.payment.spi.capability.RefundService;
import com.company.payment.spi.model.CallbackHandleResult;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.registry.ExtensionRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

        CallbackRequest request = new CallbackRequest("cb-001", "ALIPAY", java.util.Map.of("tradeStatus", "SUCCESS"), null, null);

        CallbackHandleResult first = paymentFacade.verify(request, PaymentContext.empty());
        CallbackHandleResult second = paymentFacade.verify(request, PaymentContext.empty());

        assertEquals(CallbackHandleResult.SUCCESS, first);
        assertEquals(CallbackHandleResult.DUPLICATE, second);
    }

    static class TestCallbackVerifier implements CallbackVerifier {

        @Override
        public CallbackResult verify(CallbackRequest request, PaymentContext context) {
            return CallbackResult.success(request.channel(), "verified");
        }
    }
}
