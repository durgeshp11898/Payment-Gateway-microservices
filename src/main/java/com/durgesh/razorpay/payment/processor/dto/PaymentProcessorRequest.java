package com.durgesh.razorpay.payment.processor.dto;

import com.durgesh.razorpay.common.enums.PaymentMethod;
import com.durgesh.razorpay.payment.entity.Money;

import java.util.Map;
import java.util.UUID;

public record PaymentProcessorRequest(
        UUID processingId,
        UUID paymentId,
        PaymentMethod method,
        Money amount,
        String pan,
        String expiry,
        Map<String, Object> methodDetails

) {

}
