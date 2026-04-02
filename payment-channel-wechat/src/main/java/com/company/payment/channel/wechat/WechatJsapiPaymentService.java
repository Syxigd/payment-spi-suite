package com.company.payment.channel.wechat;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.capability.CallbackVerifier;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.capability.QueryService;
import com.company.payment.spi.capability.RefundService;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;
import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;
import org.springframework.stereotype.Component;

@Component
@PayExtension(name = "wechatJsapi", channel = "WECHAT", scene = "APP", bizType = "JSAPI", order = 100, defaultExtension = true)
public class WechatJsapiPaymentService implements PayService, RefundService, QueryService, CallbackVerifier {

    @Override
    public PayResult pay(PayRequest request, PaymentContext context) {
        return PayResult.success("WECHAT", "WX-" + request.orderId(), "wechat jsapi pay accepted");
    }

    @Override
    public RefundResult refund(RefundRequest request, PaymentContext context) {
        return RefundResult.success("WECHAT", "WX-R-" + request.refundId(), "wechat refund accepted");
    }

    @Override
    public QueryResult query(QueryRequest request, PaymentContext context) {
        return QueryResult.success("WECHAT", "SUCCESS", "wechat order queried");
    }

    @Override
    public CallbackResult verify(CallbackRequest request, PaymentContext context) {
        return CallbackResult.success("WECHAT", "wechat callback verified");
    }
}
