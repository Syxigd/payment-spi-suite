package com.company.demo.adaptive;

import com.company.spi.annotation.Adaptive;
import com.company.spi.annotation.Extension;

import java.util.Map;

@Extension(name = "http", group = "protocol")
public class HttpProtocol implements Protocol {
    @Override
    @Adaptive({"protocol"})
    public String send(Map<String, String> params, String message) {
        System.out.println("[HTTP] Sending via HTTP protocol: " + message);
        return "HTTP Response: " + message;
    }
}
