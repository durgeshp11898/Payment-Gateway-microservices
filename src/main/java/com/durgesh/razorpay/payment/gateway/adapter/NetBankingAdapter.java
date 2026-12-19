package com.durgesh.razorpay.payment.gateway.adapter;

import com.durgesh.razorpay.payment.gateway.PaymentAdapter;
import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NetBankingAdapter implements PaymentAdapter {

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        log.info("Initiate Payment with NetBankingAdapter, paymentId: {}", request.paymentId());
        return null;
    }
}
