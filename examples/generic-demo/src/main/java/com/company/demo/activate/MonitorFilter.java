package com.company.demo.activate;

import com.company.spi.annotation.Activate;
import com.company.spi.annotation.Extension;

@Extension(name = "monitor", group = "filter")
@Activate(group = {"provider"}, order = 80)
public class MonitorFilter implements Filter {
    @Override
    public String filter(String input) {
        System.out.println("[MonitorFilter] Monitoring metrics...");
        return input;
    }
}
