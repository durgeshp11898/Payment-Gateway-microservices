package com.durgesh.razorpay.vault.service.serviceimpl;

import com.durgesh.razorpay.vault.dto.request.TokenizeRequest;
import com.durgesh.razorpay.vault.dto.response.TokenizeResponse;
import com.durgesh.razorpay.vault.repository.CardTokenRepository;
import com.durgesh.razorpay.vault.repository.VaultCardRepository;
import com.durgesh.razorpay.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class VaultServiceImpl implements VaultService {

    private final VaultCardRepository vaultCardRepository;
    private final CardTokenRepository cardTokenRepository;

    @Override
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {
        log.info("Calling tokenize service with Request : {}",request);
        return null;
    }
}
