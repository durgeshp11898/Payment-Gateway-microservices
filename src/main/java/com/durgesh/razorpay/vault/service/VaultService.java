package com.durgesh.razorpay.vault.service;

import com.durgesh.razorpay.vault.dto.request.TokenizeRequest;
import com.durgesh.razorpay.vault.dto.response.TokenizeResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface VaultService {
    TokenizeResponse tokenize( TokenizeRequest request, UUID merchantId);
    //PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
