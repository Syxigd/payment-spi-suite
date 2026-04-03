package com.company.demo.activate;

import com.company.spi.loader.ExtensionLoader;
import com.company.spi.model.ExtensionDescriptor;
import com.company.spi.registry.ExtensionRegistry;

import java.util.List;
import java.util.Map;

public class ActivateDemo {
    public static void main(String[] args) {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Filter>> descriptors = loader.loadFromInstances(
            Filter.class,
            List.of(new AuthFilter(), new LoggingFilter(), new MonitorFilter())
        );
        ExtensionRegistry<Filter> registry = new ExtensionRegistry<>(Filter.class, descriptors);

        System.out.println("=== Consumer Side Filter Chain ===");
        List<Filter> consumerFilters = registry.getActivated(Map.of("group", "consumer"));
        System.out.println("Activated filters: " + consumerFilters.size());
        for (Filter filter : consumerFilters) {
            filter.filter("request-data");
        }

        System.out.println("\n=== Provider Side Filter Chain ===");
        List<Filter> providerFilters = registry.getActivated(Map.of("group", "provider"));
        System.out.println("Activated filters: " + providerFilters.size());
        for (Filter filter : providerFilters) {
            filter.filter("response-data");
        }
    }
}
