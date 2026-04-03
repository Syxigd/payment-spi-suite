package com.company.demo.activate;

import com.company.spi.annotation.Activate;
import com.company.spi.annotation.Extension;

@Extension(name = "logging", group = "filter")
@Activate(group = {"consumer", "provider"}, order = 50)
public class LoggingFilter implements Filter {
    @Override
    public String filter(String input) {
        System.out.println("[LoggingFilter] Logging request: " + input);
        return input;
    }
}
