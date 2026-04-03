package com.company.payment.spi.autoconfigure;

import com.company.payment.spi.callback.CallbackIdempotencyStore;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.model.CallbackHandleResult;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.RouteKey;
import com.company.payment.spi.payment.PaymentFacade;
import com.company.payment.spi.registry.ExtensionRegistry;
import com.company.payment.spi.test.SpringManagedPayService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentSpiAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(PaymentSpiAutoConfiguration.class))
            .withUserConfiguration(TestConfiguration.class);

    @Test
    void shouldAutoConfigurePaymentFacadeAndPreferSpringBeans() {
        contextRunner.run(context -> {
            PaymentFacade paymentFacade = context.getBean(PaymentFacade.class);
            SpringManagedPayService springManagedPayService = context.getBean(SpringManagedPayService.class);
            @SuppressWarnings("unchecked")
            ExtensionRegistry<PayService> payServiceRegistry = (ExtensionRegistry<PayService>) context.getBean("payServiceRegistry");

            PayResult result = paymentFacade.pay(
                    new PayRequest("SPRING", "WEB", "DIRECT", "1001", BigDecimal.TEN, Map.of()),
                    PaymentContext.empty()
            );

            assertNotNull(paymentFacade);
            assertEquals("SPRING", result.channel());
            assertEquals("SPRING-1001", result.externalTradeNo());
            assertSame(springManagedPayService, payServiceRegistry.getByRoute(RouteKey.of("SPRING", "WEB", "DIRECT")));
        });
    }

    @Test
    void shouldProvideCallbackIdempotencyByDefault() {
        contextRunner.run(context -> {
            PaymentFacade paymentFacade = context.getBean(PaymentFacade.class);
            CallbackIdempotencyStore callbackIdempotencyStore = context.getBean(CallbackIdempotencyStore.class);

            CallbackHandleResult first = paymentFacade.handleCallback(
                    new CallbackRequest("SPRING", "WEB", "DIRECT", "cb-1001", Map.of()),
                    PaymentContext.empty()
            );
            CallbackHandleResult second = paymentFacade.handleCallback(
                    new CallbackRequest("SPRING", "WEB", "DIRECT", "cb-1001", Map.of()),
                    PaymentContext.empty()
            );

            assertNotNull(callbackIdempotencyStore);
            assertTrue(first.success());
            assertTrue(second.duplicate());
        });
    }

    @Configuration(proxyBeanMethods = false)
    @Import(SpringManagedPayService.class)
    static class TestConfiguration {
    }
}
