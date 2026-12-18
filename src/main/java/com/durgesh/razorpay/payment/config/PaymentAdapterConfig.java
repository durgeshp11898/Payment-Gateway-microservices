package com.durgesh.razorpay.payment.config;

import com.durgesh.razorpay.common.enums.PaymentMethod;
import com.durgesh.razorpay.payment.gateway.PaymentAdapter;
import com.durgesh.razorpay.payment.gateway.adapter.CardPaymentAdapter;
import com.durgesh.razorpay.payment.gateway.adapter.NetBankingAdapter;
import com.durgesh.razorpay.payment.gateway.adapter.UpiPaymentAdapter;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentAdapterConfig {

    public Map<PaymentMethod, PaymentAdapter>  paymentMethodPaymentAdapterMap(){
        return Map.of(
                PaymentMethod.CARD, new CardPaymentAdapter(),
                PaymentMethod.NETBANKING, new NetBankingAdapter(),
                PaymentMethod.UPI, new UpiPaymentAdapter()
        );
    }
}
