package com.durgesh.razorpay.payment.service;

import com.durgesh.razorpay.payment.dto.request.PaymentInitRequest;
import com.durgesh.razorpay.payment.dto.response.PaymentResponse;

import java.util.UUID;

public interface PaymentService {

    PaymentResponse intiatePayment(UUID merchantId, PaymentInitRequest paymentInitRequestDto);
}
