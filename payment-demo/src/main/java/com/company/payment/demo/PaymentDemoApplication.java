package com.company.payment.demo;

import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.payment.PaymentFacade;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@SpringBootApplication(scanBasePackages = "com.company.payment")
public class PaymentDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentDemoApplication.class, args);
    }

    @RestController
    @RequestMapping("/payments")
    static class PaymentController {

        private final PaymentFacade paymentFacade;

        PaymentController(PaymentFacade paymentFacade) {
            this.paymentFacade = paymentFacade;
        }

        @GetMapping("/pay")
        public PayResult pay(@RequestParam String channel,
                             @RequestParam(defaultValue = "") String scene,
                             @RequestParam(defaultValue = "") String bizType,
                             @RequestParam String orderId,
                             @RequestParam BigDecimal amount) {
            PayRequest request = new PayRequest(channel, scene, bizType, orderId, amount, Map.of());
            return paymentFacade.pay(request, PaymentContext.empty());
        }
    }
}
