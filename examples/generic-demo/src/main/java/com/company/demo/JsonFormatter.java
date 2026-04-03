package com.company.demo;

import com.company.spi.annotation.Extension;

@Extension(name = "json", group = "formatter", tags = {"structured"})
public class JsonFormatter implements MessageFormatter {
    @Override
    public String format(String message) {
        return "{\"message\":\"" + message + "\"}";
    }
}
