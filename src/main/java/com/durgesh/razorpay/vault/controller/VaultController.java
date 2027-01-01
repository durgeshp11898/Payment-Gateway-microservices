package com.durgesh.razorpay.vault.controller;

import com.durgesh.razorpay.merchant.security.MerchantContext;
import com.durgesh.razorpay.vault.dto.request.TokenizeRequest;
import com.durgesh.razorpay.vault.dto.response.TokenizeResponse;
import com.durgesh.razorpay.vault.service.VaultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/vault")
@RequiredArgsConstructor
@Slf4j
public class VaultController {

    private final VaultService vaultService;
    private final MerchantContext merchantContext;

    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@Valid @RequestBody TokenizeRequest request) {
        UUID merchantId = merchantContext.getMerchantId();
        log.info("Tokenize Request has been invoked for MerchantId : {}",merchantId);
        TokenizeResponse tokenizeResponse = vaultService.tokenize(request, merchantId);
        log.info("TokenizeResponse : {} for MerchantId : {}",tokenizeResponse,merchantId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tokenizeResponse);
    }

}
