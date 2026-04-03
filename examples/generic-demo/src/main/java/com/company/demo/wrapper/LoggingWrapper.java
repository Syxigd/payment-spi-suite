package com.company.demo.wrapper;

import com.company.demo.MessageFormatter;
import com.company.spi.annotation.Extension;

@Extension(name = "logging", wrapper = true)
public class LoggingWrapper implements MessageFormatter {

    private final MessageFormatter delegate;

    public LoggingWrapper(MessageFormatter delegate) {
        this.delegate = delegate;
    }

    @Override
    public String format(String message) {
        System.out.println("[LOG] Before format: " + message);
        String result = delegate.format(message);
        System.out.println("[LOG] After format: " + result);
        return result;
    }
}
