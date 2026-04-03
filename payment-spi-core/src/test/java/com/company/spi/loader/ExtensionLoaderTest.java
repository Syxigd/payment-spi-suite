package com.company.spi.loader;

import com.company.spi.annotation.Extension;
import com.company.spi.factory.DefaultExtensionFactory;
import com.company.spi.model.ExtensionDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExtensionLoaderTest {

    interface TestService {
        String execute();
    }

    @Extension(name = "impl1", group = "test", tags = {"tag1"}, order = 100)
    static class TestServiceImpl1 implements TestService {
        public String execute() { return "impl1"; }
    }

    @Extension(name = "impl2", group = "test", order = 50, defaultExtension = true)
    static class TestServiceImpl2 implements TestService {
        public String execute() { return "impl2"; }
    }

    @Test
    void testLoadFromInstances() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<TestService> instances = List.of(new TestServiceImpl1(), new TestServiceImpl2());

        List<ExtensionDescriptor<TestService>> descriptors = loader.loadFromInstances(TestService.class, instances);

        assertEquals(2, descriptors.size());
        assertEquals("impl1", descriptors.get(0).name());
        assertEquals(100, descriptors.get(0).order());
        assertTrue(descriptors.get(1).defaultExtension());
    }

    @Test
    void testMissingAnnotation() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());

        assertThrows(IllegalArgumentException.class, () ->
            loader.loadFromInstances(TestService.class, List.of(new TestService() {
                public String execute() { return "no-annotation"; }
            }))
        );
    }
}
