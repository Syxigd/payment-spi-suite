package com.company.demo.adaptive;

import java.util.Map;

public interface Protocol {
    String send(Map<String, String> params, String message);
}
