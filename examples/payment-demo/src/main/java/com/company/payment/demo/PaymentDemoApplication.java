package com.company.payment.demo;

import com.company.payment.spi.model.CallbackHandleResult;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;
import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;
import com.company.payment.spi.payment.PaymentFacade;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

        @GetMapping("/refund")
        public RefundResult refund(@RequestParam String channel,
                                   @RequestParam(defaultValue = "") String scene,
                                   @RequestParam(defaultValue = "") String bizType,
                                   @RequestParam String orderId,
                                   @RequestParam String refundId,
                                   @RequestParam BigDecimal amount) {
            RefundRequest request = new RefundRequest(channel, scene, bizType, orderId, refundId, amount, Map.of());
            return paymentFacade.refund(request, PaymentContext.empty());
        }

        @GetMapping("/query")
        public QueryResult query(@RequestParam String channel,
                                 @RequestParam(defaultValue = "") String scene,
                                 @RequestParam(defaultValue = "") String bizType,
                                 @RequestParam String orderId) {
            QueryRequest request = new QueryRequest(channel, scene, bizType, orderId, Map.of());
            return paymentFacade.query(request, PaymentContext.empty());
        }

        @PostMapping("/callback/verify")
        public CallbackResult verify(@RequestBody CallbackPayload payload) {
            CallbackRequest request = payload.toCallbackRequest();
            return paymentFacade.verify(request, PaymentContext.empty());
        }

        @PostMapping("/callback/handle")
        public CallbackHandleResult handle(@RequestBody CallbackPayload payload) {
            CallbackRequest request = payload.toCallbackRequest();
            return paymentFacade.handleCallback(request, PaymentContext.empty());
        }
    }

    record CallbackPayload(String channel,
                           String scene,
                           String bizType,
                           String callbackId,
                           Map<String, String> payload) {

        CallbackRequest toCallbackRequest() {
            return new CallbackRequest(channel, scene, bizType, callbackId, payload);
        }
    }
}
