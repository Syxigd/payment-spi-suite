package com.company.demo.adaptive;

import com.company.spi.annotation.Adaptive;
import com.company.spi.annotation.Extension;

import java.util.Map;

@Extension(name = "dubbo", group = "protocol")
public class DubboProtocol implements Protocol {
    @Override
    @Adaptive({"protocol"})
    public String send(Map<String, String> params, String message) {
        System.out.println("[Dubbo] Sending via Dubbo protocol: " + message);
        return "Dubbo Response: " + message;
    }
}
