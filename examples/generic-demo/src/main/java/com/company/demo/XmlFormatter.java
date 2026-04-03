package com.company.demo;

import com.company.spi.annotation.Extension;

@Extension(name = "xml", group = "formatter", tags = {"structured"})
public class XmlFormatter implements MessageFormatter {
    @Override
    public String format(String message) {
        return "<message>" + message + "</message>";
    }
}
