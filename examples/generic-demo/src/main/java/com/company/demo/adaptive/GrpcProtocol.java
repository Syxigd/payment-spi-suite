package com.company.demo.adaptive;

import com.company.spi.annotation.Adaptive;
import com.company.spi.annotation.Extension;

import java.util.Map;

@Extension(name = "grpc", group = "protocol")
public class GrpcProtocol implements Protocol {
    @Override
    @Adaptive({"protocol"})
    public String send(Map<String, String> params, String message) {
        System.out.println("[gRPC] Sending via gRPC protocol: " + message);
        return "gRPC Response: " + message;
    }
}
