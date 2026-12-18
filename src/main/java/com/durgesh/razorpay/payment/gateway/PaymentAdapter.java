package com.durgesh.razorpay.payment.gateway;

import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;

public interface PaymentAdapter {

    PaymentResult initiate(PaymentRequest request);
}
