package com.company.payment.channel.alipay;

import com.company.payment.spi.annotation.PayExtension;
import com.company.payment.spi.capability.CallbackVerifier;
import com.company.payment.spi.capability.PayService;
import com.company.payment.spi.capability.QueryService;
import com.company.payment.spi.capability.RefundService;
import com.company.payment.spi.exception.PaymentErrorCode;
import com.company.payment.spi.merchant.MerchantConfig;
import com.company.payment.spi.merchant.MerchantConfigProvider;
import com.company.payment.spi.model.CallbackRequest;
import com.company.payment.spi.model.CallbackResult;
import com.company.payment.spi.model.PayRequest;
import com.company.payment.spi.model.PayResult;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;
import com.company.payment.spi.model.RefundRequest;
import com.company.payment.spi.model.RefundResult;
import com.company.payment.spi.util.SignatureUtils;
import org.springframework.stereotype.Component;

@Component
@PayExtension(name = "alipayQr", channel = "ALIPAY", scene = "QR", bizType = "NATIVE", order = 100, defaultExtension = true)
public class AlipayNativePaymentService implements PayService, RefundService, QueryService, CallbackVerifier {

    private final MerchantConfigProvider merchantConfigProvider;

    public AlipayNativePaymentService(MerchantConfigProvider merchantConfigProvider) {
        this.merchantConfigProvider = merchantConfigProvider;
    }

    @Override
    public PayResult pay(PayRequest request, PaymentContext context) {
        return PayResult.success("ALIPAY", "ALI-" + request.orderId(), "alipay native pay accepted");
    }

    @Override
    public RefundResult refund(RefundRequest request, PaymentContext context) {
        return RefundResult.success("ALIPAY", "ALI-R-" + request.refundId(), "alipay refund accepted");
    }

    @Override
    public QueryResult query(QueryRequest request, PaymentContext context) {
        return QueryResult.success("ALIPAY", "SUCCESS", "alipay order queried");
    }

    @Override
    public CallbackResult verify(CallbackRequest request, PaymentContext context) {
        MerchantConfig merchantConfig = merchantConfigProvider.getMerchantConfig(request.channel(), request.merchantId())
                .orElse(null);
        if (merchantConfig == null) {
            return CallbackResult.failure(request.channel(), PaymentErrorCode.MERCHANT_CONFIG_MISSING, "merchant config missing");
        }
        String expectedSignature = SignatureUtils.sha256(request.callbackId() + ":" + merchantConfig.signSecret());
        if (!expectedSignature.equals(request.signature())) {
            return CallbackResult.failure(request.channel(), PaymentErrorCode.SIGNATURE_INVALID, "alipay callback signature invalid");
        }
        return CallbackResult.success("ALIPAY", "alipay callback verified");
    }
}
