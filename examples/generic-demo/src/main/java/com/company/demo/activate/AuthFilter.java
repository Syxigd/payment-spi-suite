package com.company.demo.activate;

import com.company.spi.annotation.Activate;
import com.company.spi.annotation.Extension;

@Extension(name = "auth", group = "filter")
@Activate(group = {"consumer"}, order = 100)
public class AuthFilter implements Filter {
    @Override
    public String filter(String input) {
        System.out.println("[AuthFilter] Checking authentication...");
        return input;
    }
}
