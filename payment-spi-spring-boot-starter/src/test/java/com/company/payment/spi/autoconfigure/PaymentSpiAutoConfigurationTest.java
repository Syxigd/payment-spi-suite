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
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PaymentSpiAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class);

    @Test
    void shouldAutoConfigurePaymentFacadeAndPreferSpringBeans() {
        contextRunner.run(context -> {
            PaymentFacade paymentFacade = context.getBean(PaymentFacade.class);
            SpringManagedPayService springManagedPayService = context.getBean(SpringManagedPayService.class);
            @SuppressWarnings("unchecked")
            ExtensionRegistry<PayService> payServiceRegistry = (ExtensionRegistry<PayService>) context.getBean("payServiceRegistry");

            PayResult result = paymentFacade.pay(
                    new PayRequest("1001", BigDecimal.TEN, "CNY", "SPRING", "WEB", "DIRECT", Map.of()),
                    PaymentContext.empty()
            );

            assertNotNull(paymentFacade);
            assertNotNull(context.getBean(com.company.spi.loader.ExtensionLoader.class));
            assertNotNull(context.getBean(com.company.payment.spi.loader.ExtensionLoader.class));
            assertEquals("SPRING", result.channel());
            assertEquals("SPRING-1001", result.transactionId());
            assertSame(springManagedPayService, payServiceRegistry.getByRoute(RouteKey.of("SPRING", "WEB", "DIRECT")));
        });
    }

    @Test
    void shouldProvideCallbackIdempotencyByDefault() {
        contextRunner.run(context -> {
            PaymentFacade paymentFacade = context.getBean(PaymentFacade.class);
            CallbackIdempotencyStore callbackIdempotencyStore = context.getBean(CallbackIdempotencyStore.class);

            CallbackHandleResult first = paymentFacade.verify(
                    new CallbackRequest("cb-1001", "SPRING", Map.of(), null, null),
                    PaymentContext.empty()
            );
            CallbackHandleResult second = paymentFacade.verify(
                    new CallbackRequest("cb-1001", "SPRING", Map.of(), null, null),
                    PaymentContext.empty()
            );

            assertNotNull(callbackIdempotencyStore);
            assertEquals(CallbackHandleResult.SUCCESS, first);
            assertEquals(CallbackHandleResult.DUPLICATE, second);
        });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import(SpringManagedPayService.class)
    static class TestConfiguration {
    }
}
