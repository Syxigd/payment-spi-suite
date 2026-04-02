package com.company.payment.spi.registry;

import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.exception.PaymentSpiException;
import com.company.payment.spi.factory.DefaultExtensionFactory;
import com.company.payment.spi.loader.ExtensionLoader;
import com.company.payment.spi.model.ExtensionDescriptor;
import com.company.payment.spi.model.RouteKey;
import com.company.payment.spi.test.DuplicateRoutePayServiceA;
import com.company.payment.spi.test.DuplicateRoutePayServiceB;
import com.company.payment.spi.test.FallbackPayService;
import com.company.payment.spi.test.TestPayService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtensionRegistryTest {

    private final ExtensionLoader extensionLoader = new ExtensionLoader(new DefaultExtensionFactory());

    @Test
    void shouldRouteByExactRouteKey() {
        ExtensionRegistry<PayService> registry = new ExtensionRegistry<>(
                PayService.class,
                extensionLoader.loadFromMappings(PayService.class, Map.of(
                        TestPayService.class, new TestPayService(),
                        FallbackPayService.class, new FallbackPayService()
                ))
        );

        PayService payService = registry.getByRoute(RouteKey.of("TEST", "WEB", "DIRECT"));

        assertTrue(payService instanceof TestPayService);
    }

    @Test
    void shouldFallbackToChannelDefault() {
        ExtensionRegistry<PayService> registry = new ExtensionRegistry<>(
                PayService.class,
                extensionLoader.loadFromMappings(PayService.class, Map.of(FallbackPayService.class, new FallbackPayService()))
        );

        PayService payService = registry.getByRoute(RouteKey.of("TEST", "APP", "UNKNOWN"));

        assertTrue(payService instanceof FallbackPayService);
    }

    @Test
    void shouldFailOnDuplicateRouteKey() {
        List<ExtensionDescriptor<PayService>> descriptors = extensionLoader.loadFromMappings(
                PayService.class,
                Map.of(
                        DuplicateRoutePayServiceA.class, new DuplicateRoutePayServiceA(),
                        DuplicateRoutePayServiceB.class, new DuplicateRoutePayServiceB()
                )
        );

        PaymentSpiException ex = assertThrows(PaymentSpiException.class,
                () -> new ExtensionRegistry<>(PayService.class, descriptors));

        assertEquals("Duplicate route key for com.company.payment.spi.capability.PayService: DUP/WEB/DIRECT", ex.getMessage());
    }
}
