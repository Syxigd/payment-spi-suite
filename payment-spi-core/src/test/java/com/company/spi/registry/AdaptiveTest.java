package com.company.spi.registry;

import com.company.spi.annotation.Adaptive;
import com.company.spi.annotation.Extension;
import com.company.spi.loader.ExtensionLoader;
import com.company.spi.model.ExtensionDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AdaptiveTest {

    public interface Protocol {
        @Adaptive({"protocol"})
        String send(Map<String, String> params, String message);
    }

    @Extension(name = "http", group = "protocol")
    public static class HttpProtocol implements Protocol {
        @Override
        public String send(Map<String, String> params, String message) {
            return "HTTP: " + message;
        }
    }

    @Extension(name = "dubbo", group = "protocol")
    public static class DubboProtocol implements Protocol {
        @Override
        public String send(Map<String, String> params, String message) {
            return "DUBBO: " + message;
        }
    }

    @Extension(name = "grpc", group = "protocol")
    public static class GrpcProtocol implements Protocol {
        @Override
        public String send(Map<String, String> params, String message) {
            return "GRPC: " + message;
        }
    }

    @Test
    void testAdaptiveExtension() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Protocol>> descriptors = loader.loadFromInstances(
            Protocol.class,
            List.of(new HttpProtocol(), new DubboProtocol(), new GrpcProtocol())
        );
        ExtensionRegistry<Protocol> registry = new ExtensionRegistry<>(Protocol.class, descriptors);

        Protocol adaptive = registry.getAdaptive();

        String result1 = adaptive.send(Map.of("protocol", "http"), "Hello");
        assertEquals("HTTP: Hello", result1);

        String result2 = adaptive.send(Map.of("protocol", "dubbo"), "World");
        assertEquals("DUBBO: World", result2);

        String result3 = adaptive.send(Map.of("protocol", "grpc"), "Test");
        assertEquals("GRPC: Test", result3);
    }

    @Test
    void testAdaptiveWithMultipleParamNames() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Protocol>> descriptors = loader.loadFromInstances(
            Protocol.class,
            List.of(new HttpProtocol(), new DubboProtocol())
        );
        ExtensionRegistry<Protocol> registry = new ExtensionRegistry<>(Protocol.class, descriptors);

        Protocol adaptive = registry.getAdaptive();

        String result = adaptive.send(Map.of("protocol", "http"), "Message");
        assertEquals("HTTP: Message", result);
    }

    @Test
    void testAdaptiveMissingParameter() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Protocol>> descriptors = loader.loadFromInstances(
            Protocol.class,
            List.of(new HttpProtocol())
        );
        ExtensionRegistry<Protocol> registry = new ExtensionRegistry<>(Protocol.class, descriptors);

        Protocol adaptive = registry.getAdaptive();

        assertThrows(IllegalArgumentException.class, () -> {
            adaptive.send(Map.of("other", "value"), "Message");
        });
    }

    @Test
    void testAdaptiveExtensionNotFound() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Protocol>> descriptors = loader.loadFromInstances(
            Protocol.class,
            List.of(new HttpProtocol())
        );
        ExtensionRegistry<Protocol> registry = new ExtensionRegistry<>(Protocol.class, descriptors);

        Protocol adaptive = registry.getAdaptive();

        assertThrows(IllegalArgumentException.class, () -> {
            adaptive.send(Map.of("protocol", "unknown"), "Message");
        });
    }

    public interface Router {
        @Adaptive({"router", "strategy"})
        String route(Map<String, String> params);
    }

    @Extension(name = "random", group = "router")
    public static class RandomRouter implements Router {
        @Override
        public String route(Map<String, String> params) {
            return "random";
        }
    }

    @Extension(name = "roundrobin", group = "router")
    public static class RoundRobinRouter implements Router {
        @Override
        public String route(Map<String, String> params) {
            return "roundrobin";
        }
    }

    @Test
    void testAdaptiveWithPriorityParamNames() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Router>> descriptors = loader.loadFromInstances(
            Router.class,
            List.of(new RandomRouter(), new RoundRobinRouter())
        );
        ExtensionRegistry<Router> registry = new ExtensionRegistry<>(Router.class, descriptors);

        Router adaptive = registry.getAdaptive();

        String result1 = adaptive.route(Map.of("router", "random"));
        assertEquals("random", result1);

        String result2 = adaptive.route(Map.of("strategy", "roundrobin"));
        assertEquals("roundrobin", result2);

        String result3 = adaptive.route(Map.of("router", "random", "strategy", "roundrobin"));
        assertEquals("random", result3);
    }

    @Test
    void testAdaptiveMethodWithoutAnnotation() {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<NoAdaptiveInterface>> descriptors = loader.loadFromInstances(
            NoAdaptiveInterface.class,
            List.of(new NoAdaptiveImpl())
        );
        ExtensionRegistry<NoAdaptiveInterface> registry = new ExtensionRegistry<>(NoAdaptiveInterface.class, descriptors);

        NoAdaptiveInterface adaptive = registry.getAdaptive();

        assertThrows(UnsupportedOperationException.class, () -> {
            adaptive.execute(Map.of());
        });
    }

    public interface NoAdaptiveInterface {
        String execute(Map<String, String> params);
    }

    @Extension(name = "impl", group = "test")
    public static class NoAdaptiveImpl implements NoAdaptiveInterface {
        @Override
        public String execute(Map<String, String> params) {
            return "executed";
        }
    }
}
