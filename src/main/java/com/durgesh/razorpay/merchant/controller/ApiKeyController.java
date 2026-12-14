package com.durgesh.razorpay.merchant.controller;

import com.durgesh.razorpay.merchant.dto.request.ApiKeyRequest;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.durgesh.razorpay.merchant.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Slf4j
@RequestMapping("/v1/merchants")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping("/{merchantID}/api-keys")
    public ResponseEntity<ApiKeyResponse> createApiKey(@Valid @RequestBody ApiKeyRequest request, @PathVariable("merchantID") UUID merchantID) {
        log.info("Creating API key for merchant with request: {}", request);
        ApiKeyResponse response = apiKeyService.createApiKey(merchantID, request);
        log.info("ApiKeyResponse after saved entry {}",response);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

}

