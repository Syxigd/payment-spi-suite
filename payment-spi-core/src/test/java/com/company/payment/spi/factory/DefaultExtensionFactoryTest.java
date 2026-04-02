package com.company.payment.spi.factory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class DefaultExtensionFactoryTest {

    @Test
    void shouldCacheSingletonInstance() {
        DefaultExtensionFactory factory = new DefaultExtensionFactory();

        SampleExtension first = factory.getExtension(SampleExtension.class, SampleExtensionImpl.class).orElseThrow();
        SampleExtension second = factory.getExtension(SampleExtension.class, SampleExtensionImpl.class).orElseThrow();

        assertSame(first, second);
    }

    interface SampleExtension {
    }

    public static class SampleExtensionImpl implements SampleExtension {
    }
}
