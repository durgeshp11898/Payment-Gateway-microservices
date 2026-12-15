package com.durgesh.razorpay.merchant.service;

import com.durgesh.razorpay.merchant.dto.request.ApiKeyRequest;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


public interface ApiKeyService {

   ApiKeyResponse createApiKey(UUID merchantId, ApiKeyRequest request);

   List<ApiKeyResponse> fetchApiKeyListOfMerchant(UUID merchantID);

   void revokeKeyId(UUID merchantID, UUID keyId);

   ApiKeyCreateResponse rotateApiKey(UUID merchantID, UUID keyId);
}
