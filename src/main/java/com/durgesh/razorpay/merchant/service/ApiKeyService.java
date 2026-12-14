package com.durgesh.razorpay.merchant.service;

import com.durgesh.razorpay.merchant.dto.request.ApiKeyRequest;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;


public interface ApiKeyService {

   ApiKeyResponse createApiKey(UUID merchantId, ApiKeyRequest request);
}
