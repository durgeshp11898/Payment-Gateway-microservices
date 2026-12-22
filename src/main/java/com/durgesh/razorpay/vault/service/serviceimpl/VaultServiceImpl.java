package com.durgesh.razorpay.vault.service.serviceimpl;

import com.durgesh.razorpay.common.enums.CardBrand;
import com.durgesh.razorpay.common.exceptions.ResourceNotFoundException;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.common.utils.RandomizerUtil;
import com.durgesh.razorpay.payment.entity.Money;
import com.durgesh.razorpay.payment.processor.PaymentProcessorRouter;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.durgesh.razorpay.vault.config.VaultEncryptionConfig;
import com.durgesh.razorpay.vault.dto.request.TokenizeRequest;
import com.durgesh.razorpay.vault.dto.response.TokenizeResponse;
import com.durgesh.razorpay.vault.entity.CardToken;
import com.durgesh.razorpay.vault.entity.VaultCard;
import com.durgesh.razorpay.vault.repository.CardTokenRepository;
import com.durgesh.razorpay.vault.repository.VaultCardRepository;
import com.durgesh.razorpay.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class VaultServiceImpl implements VaultService {

    private final VaultCardRepository vaultCardRepository;
    private final CardTokenRepository cardTokenRepository;
    private final BytesEncryptor dekEncrypter;
    private  final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    @Transactional
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {
        log.info("Calling tokenize service with Request : {}",request);

        String lastFour = request.pan().substring(request.pan().length() - 4);
        String bin = request.pan().substring(0,6);
        CardBrand cardBrand = detectBrand(request.pan());
        byte[] dek = KeyGenerators.secureRandom(32).generateKey();
        log.info("Dek Encryption Config invoked : {}",dek);

        byte[] encryptedPan = VaultEncryptionConfig.panEncrypter(dek)
                .encrypt(request.pan().getBytes(StandardCharsets.UTF_8));

        byte[] encryptedDek = dekEncrypter.encrypt(dek);

        VaultCard vaultCard = vaultCardRepository.save(VaultCard.builder()
                .brand(cardBrand)
                .expiryYear(request.expiryYear().toString())
                .expiryMonth(request.expiryMonth().toString())
                .bin(bin)
                .lastFour(lastFour)
                .encryptedDek(encryptedDek)
                .encryptedPan(encryptedPan)
                .cardHolderName(request.cardHolderName())
                .build());
        log.info("VaultCard Entry Saving for PAN : {} with Vault : {} ",request.pan(),vaultCard);

        String token = "tok_" + RandomizerUtil.randomBase64(32);

        cardTokenRepository.save(CardToken.builder()
                .vaultCard(vaultCard)
                .token(token)
                .customer(request.customerId())
                .merchant(merchantId)
                .build());
        return new TokenizeResponse(token, lastFour, cardBrand, request.expiryMonth(), request.expiryYear());
    }

    @Override
    @Transactional
    public PaymentProcessorResponse charge(UUID paymentId, String token,
                                           Money amount, Map<String, Object> methodDetails) {
        log.info("Vault service Charge Method invoked for paymentId : {}",paymentId);
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull(token)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.RESOURCE_NOT_FOUND,"CardToken", token));

        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] panBytes = null;

        try {
            byte[] dek = dekEncrypter.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultEncryptionConfig.panEncrypter(dek).decrypt(vaultCard.getEncryptedPan());

            String pan = new String(panBytes, StandardCharsets.UTF_8);
            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();

            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest
                    .cardPayment(paymentId, pan, expiry, amount, methodDetails);
            PaymentProcessorResponse response = paymentProcessorRouter.charge(paymentProcessorRequest);
            log.info("Vault charge registered, token={}****", token.substring(0, 4));

            return response;
        } catch (Exception e) {
            log.warn("Vault charge failed, token={}****", token.substring(0, 4));
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED", e.getMessage());
        } finally {
            if (panBytes != null) Arrays.fill(panBytes, (byte) 0);
        }
    }

    private CardBrand detectBrand(String pan) {
        if (pan.startsWith("4")) return CardBrand.VISA;
        if (pan.startsWith("5") || pan.startsWith("2")) return CardBrand.MASTERCARD;
        if (pan.startsWith("37") || pan.startsWith("34")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }

}
