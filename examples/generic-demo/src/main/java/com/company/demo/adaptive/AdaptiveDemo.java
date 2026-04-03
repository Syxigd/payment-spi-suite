package com.company.demo.adaptive;

import com.company.spi.loader.ExtensionLoader;
import com.company.spi.model.ExtensionDescriptor;
import com.company.spi.registry.ExtensionRegistry;

import java.util.List;
import java.util.Map;

public class AdaptiveDemo {
    public static void main(String[] args) {
        ExtensionLoader loader = new ExtensionLoader(null);
        List<ExtensionDescriptor<Protocol>> descriptors = loader.loadFromInstances(
            Protocol.class,
            List.of(new HttpProtocol(), new DubboProtocol(), new GrpcProtocol())
        );
        ExtensionRegistry<Protocol> registry = new ExtensionRegistry<>(Protocol.class, descriptors);

        Protocol adaptive = registry.getAdaptive();

        System.out.println("=== Adaptive Protocol Selection ===");

        String result1 = adaptive.send(Map.of("protocol", "http"), "Hello World");
        System.out.println("Result: " + result1);

        System.out.println();
        String result2 = adaptive.send(Map.of("protocol", "dubbo"), "User Request");
        System.out.println("Result: " + result2);

        System.out.println();
        String result3 = adaptive.send(Map.of("protocol", "grpc"), "Data Sync");
        System.out.println("Result: " + result3);
    }
}
