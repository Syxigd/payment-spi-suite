package com.company.spi.registry;

import com.company.spi.annotation.Activate;
import com.company.spi.annotation.Extension;
import com.company.spi.loader.ExtensionLoader;
import com.company.spi.model.ExtensionDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ActivateTest {

    public interface Filter {
        String filter(String input);
    }

    @Extension(name = "auth", group = "filter")
    @Activate(group = {"consumer"}, order = 100)
    public static class AuthFilter implements Filter {
        @Override
        public String filter(String input) {
            return "auth-" + input;
        }
    }

    @Extension(name = "logging", group = "filter")
    @Activate(group = {"consumer", "provider"}, order = 50)
    public static class LoggingFilter implements Filter {
        @Override
        public String filter(String input) {
            return "logging-" + input;
        }
    }

    @Extension(name = "monitor", group = "filter")
    @Activate(group = {"provider"}, order = 80)
    public static class MonitorFilter implements Filter {
        @Override
        public String filter(String input) {
            return "monitor-" + input;
        }
    }

    @Extension(name = "cache", group = "filter")
    @Activate(value = {"cache.enabled"}, order = 90)
    public static class CacheFilter implements Filter {
        @Override
        public String filter(String input) {
            return "cache-" + input;
        }
    }

    @Extension(name = "validation", group = "filter")
    @Activate(group = {"consumer"}, value = {"validation.enabled"}, order = 95)
    public static class ValidationFilter implements Filter {
        @Override
        public String filter(String input) {
            return "validation-" + input;
        }
    }

    @Extension(name = "normal", group = "filter")
    public static class NormalFilter implements Filter {
        @Override
        public String filter(String input) {
            return "normal-" + input;
        }
    }

    @Test
    void testActivateByGroup() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new AuthFilter(), new LoggingFilter(), new MonitorFilter(), new NormalFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        List<Filter> consumerFilters = registry.getActivated(Map.of("group", "consumer"));
        assertEquals(2, consumerFilters.size());
        assertEquals("auth-test", consumerFilters.get(0).filter("test"));
        assertEquals("logging-test", consumerFilters.get(1).filter("test"));

        List<Filter> providerFilters = registry.getActivated(Map.of("group", "provider"));
        assertEquals(2, providerFilters.size());
        assertEquals("monitor-test", providerFilters.get(0).filter("test"));
        assertEquals("logging-test", providerFilters.get(1).filter("test"));
    }

    @Test
    void testActivateByValue() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new CacheFilter(), new NormalFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        List<Filter> filters = registry.getActivated(Map.of("cache.enabled", "true"));
        assertEquals(1, filters.size());
        assertEquals("cache-test", filters.get(0).filter("test"));

        List<Filter> noFilters = registry.getActivated(Map.of("other.key", "value"));
        assertEquals(0, noFilters.size());
    }

    @Test
    void testActivateByGroupAndValue() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new ValidationFilter(), new AuthFilter(), new NormalFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        List<Filter> filters = registry.getActivated(Map.of("group", "consumer", "validation.enabled", "true"));
        assertEquals(2, filters.size());
        assertEquals("auth-test", filters.get(0).filter("test"));
        assertEquals("validation-test", filters.get(1).filter("test"));

        List<Filter> filtersWithoutValue = registry.getActivated(Map.of("group", "consumer"));
        assertEquals(1, filtersWithoutValue.size());
        assertEquals("auth-test", filtersWithoutValue.get(0).filter("test"));
    }

    @Test
    void testActivateOrder() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new AuthFilter(), new LoggingFilter(), new MonitorFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        List<Filter> filters = registry.getActivated(Map.of("group", "consumer"));
        assertEquals(2, filters.size());
        assertEquals("auth-test", filters.get(0).filter("test"));
        assertEquals("logging-test", filters.get(1).filter("test"));
    }

    @Test
    void testActivateEmptyContext() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new AuthFilter(), new NormalFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        List<Filter> filters = registry.getActivated(Map.of());
        assertEquals(0, filters.size());
    }

    @Test
    void testActivateNoMatch() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new AuthFilter(), new MonitorFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        List<Filter> filters = registry.getActivated(Map.of("group", "unknown"));
        assertEquals(0, filters.size());
    }

    @Test
    void testActivateWithoutAnnotation() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new NormalFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        List<Filter> filters = registry.getActivated(Map.of("group", "consumer"));
        assertEquals(0, filters.size());
    }
}
