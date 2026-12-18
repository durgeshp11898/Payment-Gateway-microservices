package com.durgesh.razorpay.payment.processor.strategy;

import com.durgesh.razorpay.payment.processor.PaymentProcessor;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class UpiPaymentProcessorStrategy implements PaymentProcessor {

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        return null;
    }
}
