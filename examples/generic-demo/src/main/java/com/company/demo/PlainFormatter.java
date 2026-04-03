package com.company.demo;

import com.company.spi.annotation.Extension;

@Extension(name = "plain", group = "formatter", defaultExtension = true)
public class PlainFormatter implements MessageFormatter {
    @Override
    public String format(String message) {
        return message;
    }
}
