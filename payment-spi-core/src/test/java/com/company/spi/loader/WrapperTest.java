package com.company.spi.loader;

import com.company.spi.annotation.Extension;
import com.company.spi.factory.DefaultExtensionFactory;
import com.company.spi.model.ExtensionDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WrapperTest {

    interface Service {
        String execute();
    }

    @Extension(name = "impl", group = "test")
    static class ServiceImpl implements Service {
        public String execute() { return "result"; }
    }

    @Extension(name = "wrapper", wrapper = true)
    static class ServiceWrapper implements Service {
        private final Service delegate;
        public ServiceWrapper(Service delegate) { this.delegate = delegate; }
        public String execute() { return "wrapped[" + delegate.execute() + "]"; }
    }

    @Test
    void testWrapperApplied() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<ExtensionDescriptor<Service>> descriptors = loader.loadFromInstances(
            Service.class, List.of(new ServiceImpl(), new ServiceWrapper(null))
        );

        assertEquals(1, descriptors.size());
        assertEquals("wrapped[result]", descriptors.get(0).target().execute());
    }
}
