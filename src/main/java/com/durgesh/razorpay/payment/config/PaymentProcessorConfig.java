package com.durgesh.razorpay.payment.config;

import com.durgesh.razorpay.common.enums.PaymentMethod;
import com.durgesh.razorpay.payment.processor.PaymentProcessor;
import com.durgesh.razorpay.payment.processor.strategy.CardPaymentProcessorStrategy;
import com.durgesh.razorpay.payment.processor.strategy.NetBankingPaymentProcessorStrategy;
import com.durgesh.razorpay.payment.processor.strategy.UpiPaymentProcessorStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class PaymentProcessorConfig {
    private final CardPaymentProcessorStrategy  cardPaymentProcessorStrategy;
    private final NetBankingPaymentProcessorStrategy netBankingPaymentProcessorStrategy;
    private final UpiPaymentProcessorStrategy  upiPaymentProcessorStrategy;

    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorMap() {
        return Map.of(
                PaymentMethod.CARD,cardPaymentProcessorStrategy,
                PaymentMethod.NETBANKING,netBankingPaymentProcessorStrategy,
                PaymentMethod.UPI,upiPaymentProcessorStrategy
        );
    }

}
