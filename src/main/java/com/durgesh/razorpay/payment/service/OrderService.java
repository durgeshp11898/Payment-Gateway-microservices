package com.durgesh.razorpay.payment.service;

import com.durgesh.razorpay.payment.dto.request.CreateOrderRequest;
import com.durgesh.razorpay.payment.dto.response.OrderResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(UUID merchantId, @Valid CreateOrderRequest request);
}
