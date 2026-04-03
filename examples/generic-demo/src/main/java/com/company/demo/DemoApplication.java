package com.company.demo;

import com.company.spi.factory.DefaultExtensionFactory;
import com.company.spi.loader.ExtensionLoader;
import com.company.spi.model.ExtensionDescriptor;
import com.company.spi.model.ExtensionKey;
import com.company.spi.registry.ExtensionRegistry;

import java.util.List;

public class DemoApplication {

    public static void main(String[] args) {
        ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
        List<ExtensionDescriptor<MessageFormatter>> descriptors = loader.load(MessageFormatter.class);
        ExtensionRegistry<MessageFormatter> registry = new ExtensionRegistry<>(MessageFormatter.class, descriptors);

        System.out.println("=== Generic SPI Demo ===");

        MessageFormatter json = registry.getByKey(ExtensionKey.of("formatter", "json"));
        System.out.println("JSON: " + json.format("Hello"));

        MessageFormatter xml = registry.getByName("xml");
        System.out.println("XML: " + xml.format("Hello"));

        List<MessageFormatter> structured = registry.getByTag("structured");
        System.out.println("Structured count: " + structured.size());
    }
}
