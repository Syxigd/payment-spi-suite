package com.company.demo;

import com.company.spi.annotation.SPI;

@SPI
public interface MessageFormatter {
    String format(String message);
}
