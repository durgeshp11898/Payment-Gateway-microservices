package com.durgesh.razorpay.merchant.service.impl;

import com.durgesh.razorpay.common.exceptions.ResourceNotFoundException;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.merchant.dto.request.ApiKeyRequest;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.durgesh.razorpay.merchant.entity.ApiKey;
import com.durgesh.razorpay.merchant.entity.Merchant;
import com.durgesh.razorpay.merchant.repository.ApiKeyRepository;
import com.durgesh.razorpay.merchant.repository.MerchantRepository;
import com.durgesh.razorpay.merchant.service.ApiKeyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApiKeyServiceImpl implements ApiKeyService {
    private final ApiKeyRepository apiKeyRepository;

    private final MerchantRepository merchantRepository;

    @Override
    @Transactional
    public ApiKeyResponse createApiKey(UUID merchantId, ApiKeyRequest request) {
        log.info("Creating API key for merchant: {}", merchantId);
        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow(() ->
                new ResourceNotFoundException(ExceptionsUtil.MERCHANT_NOT_FOUND, "merchant", "Merchant not found with id: " + merchantId));
        String keyId = "rzp_"+request.environment().name().toUpperCase()+"big_random_secret";
        String rawSecret = "bigRandomSecret"; //TODO: replace with cryptoghaphy

       ApiKey apikey =  ApiKey.builder()
                .environment(request.environment())
                .keyId(keyId)
                .keySecretHash(rawSecret)
                .merchant(merchant)
               .lastUsedAt(LocalDateTime.now())
               .build();
        log.info("Saving the ApiKey entry into Db {}",apikey);
        ApiKey savedApiKey = apiKeyRepository.save(apikey);

        ApiKeyResponse reponse = ApiKeyResponse.builder()
                .id(savedApiKey.getId())
                .keyId(savedApiKey.getKeyId())
                .enabled(savedApiKey.getEnabled())
                .environment(savedApiKey.getEnvironment())
                .lastUsedAt(savedApiKey.getLastUsedAt())
                .build();

        return reponse;
    }
}
