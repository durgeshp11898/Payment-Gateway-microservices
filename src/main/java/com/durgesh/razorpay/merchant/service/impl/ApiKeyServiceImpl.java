package com.durgesh.razorpay.merchant.service.impl;

import com.durgesh.razorpay.common.exceptions.ResourceNotEnabledException;
import com.durgesh.razorpay.common.exceptions.ResourceNotFoundException;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.common.utils.RandomizerUtil;
import com.durgesh.razorpay.merchant.dto.request.ApiKeyRequest;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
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
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
        String keyId = "rzp_"+request.environment().name().toLowerCase()+"_"+ RandomizerUtil.randomBase64(24);
        String rawSecret = RandomizerUtil.randomBase64(40);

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
                .createdAt(LocalDateTime.now())
                .build();

        return reponse;
    }

    @Override
    public List<ApiKeyResponse> fetchApiKeyListOfMerchant(UUID merchantID) {
        log.info("Fetching List Inside Service Impl Layer");
        List<ApiKey> apiKey = apiKeyRepository.findByMerchantId(merchantID);
        List<ApiKeyResponse> apiKeyResponse = apiKey.stream().map(
                apikey -> ApiKeyResponse.builder()
                        .environment(apikey.getEnvironment())
                        .enabled(apikey.getEnabled())
                        .lastUsedAt(apikey.getLastUsedAt())
                        .id(apikey.getId())
                        .keyId(apikey.getKeyId())
                        .build()
        ).collect(Collectors.toList());

        log.debug("Fetched api Key List with Merchant_id : {} Successfully : {}",merchantID,apiKeyResponse);

        return apiKeyResponse;
    }

    @Override
    @Transactional
    public void revokeKeyId(UUID merchantID, UUID keyId) {
        log.debug("Revoking the keyId :{} Service Impl Layer",keyId);
        ApiKey key = apiKeyRepository.findById(keyId)
                .filter(apikey -> apikey.getMerchant().getId().equals(merchantID)) //check key id associated with merchant
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.RESOURCE_NOT_FOUND, "ApiKey", keyId));

        key.setEnabled(false);
        log.info("KeyId is set to Enable as : {}",key.getEnabled());
        apiKeyRepository.save(key);

    }

    @Override
    @Transactional
    public ApiKeyCreateResponse rotateApiKey(UUID merchantID, UUID keyId) {
        log.debug("Rotating  the keyId :{} Service Impl Layer",keyId);
        ApiKey key = apiKeyRepository.findById(keyId)
                .filter(apikey -> apikey.getMerchant().getId().equals(merchantID)) //check key id associated with merchant
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.RESOURCE_NOT_FOUND, "ApiKey", keyId));
        if (Boolean.FALSE.equals(key.getEnabled())) {
            throw new ResourceNotEnabledException(
                    ExceptionsUtil.RESOURCE_NOT_ENABLED,
                    "KeyId is not enabled in system",
                    keyId
            );
        }

        String newRawSecret = RandomizerUtil.randomBase64(40);
        key.setPreviousKeysSecretHash(key.getKeySecretHash()); // setting old secret to previous secret and adding new
        key.setKeySecretHash(newRawSecret); //TODO: need to encode with Bcrypt password encoder
        key.setRotatedAt(LocalDateTime.now());
        key.setGracePeriodExpiresAt(LocalDateTime.now().plusHours(24)); //set grace period to 24 hours
        log.info("Persisting the updated key with new KeySecret ApiKey: {}", key);
        ApiKey savedApiKey = apiKeyRepository.save(key);

        ApiKeyCreateResponse apiKeyCreateResponse = ApiKeyCreateResponse.builder()
                .id(savedApiKey.getId())
                .keyId(savedApiKey.getKeyId())
                .environment(savedApiKey.getEnvironment())
                .keySecret(savedApiKey.getKeySecretHash())
                .build();
        return apiKeyCreateResponse;
    }

}
