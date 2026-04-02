package com.company.payment.spi.loader;

import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.factory.DefaultExtensionFactory;
import com.company.payment.spi.model.ExtensionDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExtensionLoaderTest {

    @Test
    void shouldLoadProvidersFromServiceLoader() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());

        List<ExtensionDescriptor<PayService>> descriptors = loader.load(PayService.class, getClass().getClassLoader());

        assertEquals(2, descriptors.size());
        assertEquals("testPay", descriptors.get(0).name());
        assertEquals("fallbackPay", descriptors.get(1).name());
    }
}
