package com.company.payment.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentDemoApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldPayByChannel() throws Exception {
        mockMvc.perform(get("/payments/pay")
                        .param("channel", "ALIPAY")
                        .param("scene", "QR")
                        .param("bizType", "NATIVE")
                        .param("orderId", "1001")
                        .param("amount", "10.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.channel", is("ALIPAY")))
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    void shouldRefundByChannel() throws Exception {
        mockMvc.perform(get("/payments/refund")
                        .param("channel", "WECHAT")
                        .param("scene", "APP")
                        .param("bizType", "JSAPI")
                        .param("orderId", "1001")
                        .param("refundId", "R1001")
                        .param("amount", "10.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.channel", is("WECHAT")))
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    void shouldQueryByChannel() throws Exception {
        mockMvc.perform(get("/payments/query")
                        .param("channel", "ALIPAY")
                        .param("scene", "QR")
                        .param("bizType", "NATIVE")
                        .param("orderId", "1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.channel", is("ALIPAY")))
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    void shouldHandleCallbackIdempotently() throws Exception {
        String body = """
                {
                  \"channel\": \"ALIPAY\",
                  \"scene\": \"QR\",
                  \"bizType\": \"NATIVE\",
                  \"callbackId\": \"cb-demo-001\",
                  \"payload\": {
                    \"tradeStatus\": \"SUCCESS\"
                  }
                }
                """;

        mockMvc.perform(post("/payments/callback/handle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.duplicate", is(false)));

        mockMvc.perform(post("/payments/callback/handle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.duplicate", is(true)));
    }

    @Test
    void shouldVerifyCallback() throws Exception {
        String body = """
                {
                  \"channel\": \"WECHAT\",
                  \"scene\": \"APP\",
                  \"bizType\": \"JSAPI\",
                  \"callbackId\": \"cb-demo-verify\",
                  \"payload\": {
                    \"tradeStatus\": \"SUCCESS\"
                  }
                }
                """;

        mockMvc.perform(post("/payments/callback/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.channel", is("WECHAT")));
    }
}
