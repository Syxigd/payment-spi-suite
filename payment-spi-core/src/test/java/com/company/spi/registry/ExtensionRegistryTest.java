package com.company.spi.registry;

import com.company.spi.annotation.Extension;
import com.company.spi.factory.DefaultExtensionFactory;
import com.company.spi.loader.ExtensionLoader;
import com.company.spi.model.ExtensionDescriptor;
import com.company.spi.model.ExtensionKey;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExtensionRegistryTest {

    interface Formatter {
        String format(String input);
    }

    @Extension(name = "json", group = "formatter", tags = {"structured"})
    static class JsonFormatter implements Formatter {
        public String format(String input) { return "{\"data\":\"" + input + "\"}"; }
    }

    @Extension(name = "json", group = "formatter")
    static class DuplicateJsonFormatter implements Formatter {
        public String format(String input) { return input; }
    }

    @Extension(name = "xml", group = "formatter", tags = {"structured"})
    static class XmlFormatter implements Formatter {
        public String format(String input) { return "<data>" + input + "</data>"; }
    }

    @Extension(name = "plain", group = "formatter", defaultExtension = true)
    static class PlainFormatter implements Formatter {
        public String format(String input) { return input; }
    }

    @Test
    void testGetByKey() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<ExtensionDescriptor<Formatter>> descriptors = loader.loadFromInstances(
            Formatter.class, List.of(new JsonFormatter(), new PlainFormatter())
        );
        ExtensionRegistry<Formatter> registry = new ExtensionRegistry<>(Formatter.class, descriptors);

        Formatter formatter = registry.getByKey(ExtensionKey.of("formatter", "json"));
        assertEquals("{\"data\":\"test\"}", formatter.format("test"));
    }

    @Test
    void testGetByName() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<ExtensionDescriptor<Formatter>> descriptors = loader.loadFromInstances(
            Formatter.class, List.of(new XmlFormatter())
        );
        ExtensionRegistry<Formatter> registry = new ExtensionRegistry<>(Formatter.class, descriptors);

        Formatter formatter = registry.getByName("xml");
        assertEquals("<data>test</data>", formatter.format("test"));
    }

    @Test
    void testGetByTag() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<ExtensionDescriptor<Formatter>> descriptors = loader.loadFromInstances(
            Formatter.class, List.of(new JsonFormatter(), new XmlFormatter(), new PlainFormatter())
        );
        ExtensionRegistry<Formatter> registry = new ExtensionRegistry<>(Formatter.class, descriptors);

        List<Formatter> formatters = registry.getByTag("structured");
        assertEquals(2, formatters.size());
    }

    @Test
    void testDefaultExtension() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<ExtensionDescriptor<Formatter>> descriptors = loader.loadFromInstances(
            Formatter.class, List.of(new PlainFormatter())
        );
        ExtensionRegistry<Formatter> registry = new ExtensionRegistry<>(Formatter.class, descriptors);

        Formatter formatter = registry.getByKey(ExtensionKey.of("formatter", "unknown"));
        assertEquals("test", formatter.format("test"));
    }

    @Test
    void testDuplicateKey() {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<ExtensionDescriptor<Formatter>> descriptors = loader.loadFromInstances(
            Formatter.class, List.of(new JsonFormatter(), new DuplicateJsonFormatter())
        );

        assertThrows(IllegalStateException.class, () ->
            new ExtensionRegistry<>(Formatter.class, descriptors)
        );
    }
}
