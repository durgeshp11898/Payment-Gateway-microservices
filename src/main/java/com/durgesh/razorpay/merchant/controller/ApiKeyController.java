package com.durgesh.razorpay.merchant.controller;

import com.durgesh.razorpay.merchant.dto.request.ApiKeyRequest;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.durgesh.razorpay.merchant.security.MerchantContext;
import com.durgesh.razorpay.merchant.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "Api Key API", description = "API Key management APIs")
@RequestMapping("/v1/merchants")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final MerchantContext merchantContext;

    @PostMapping("/api-keys")
    @Operation(summary = "Create API Key", description = "Creates a new API key for the authenticated merchant")
    public ResponseEntity<ApiKeyResponse> createApiKey(@Valid @RequestBody ApiKeyRequest request) {
        log.info("Creating API key for merchant with request: {}", request);
        UUID merchantID = merchantContext.getMerchantId();
        log.info("Fetched  merchantId from  context: {}", merchantID);
        ApiKeyResponse response = apiKeyService.createApiKey(merchantID, request);
        log.info("ApiKeyResponse after saved entry {}",response);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{merchantID}")
    public ResponseEntity<List<ApiKeyResponse>> getAllApiKeyList(@PathVariable UUID merchantID) {
        log.info("Start For Fetching Api Key List With MerchantId :{} ",merchantID);
        List<ApiKeyResponse> apiKeyResponse=  apiKeyService.fetchApiKeyListOfMerchant(merchantID);
        log.info("Merchant Api Key List has been Fetched Successfully with List Size : {}",apiKeyResponse.size());
        return ResponseEntity.status(HttpStatus.OK).body(apiKeyResponse);
    }

    @DeleteMapping("/{merchantID}/apiKey/{keyId}/revoke")
    public ResponseEntity<Void> revokeKeyId(@PathVariable UUID merchantID, @PathVariable UUID keyId) {
        log.info("Revoking Api Key Id : {} and Merchant Id : {}", keyId,merchantID);
        apiKeyService.revokeKeyId(merchantID,keyId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{merchantID}/apiKey/{keyId}/rotate")
    public ResponseEntity<ApiKeyCreateResponse> rotateApiKey(@PathVariable UUID merchantID, @PathVariable UUID keyId) {
        log.info("Starting the invoking Rotate API for MerchantId : {} and keyID : {}",merchantID,keyId);
        ApiKeyCreateResponse apiKeyResponse=   apiKeyService.rotateApiKey(merchantID,keyId);
        log.info("KeySecret and Api-Key rotation done with Razorpay Server Successfully !");
        return ResponseEntity.status(HttpStatus.OK).body(apiKeyResponse);
    }


}

