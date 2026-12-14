package com.durgesh.razorpay.merchant.service.impl;

import com.durgesh.razorpay.common.enums.MerchantStatus;
import com.durgesh.razorpay.common.enums.UserRole;
import com.durgesh.razorpay.common.exceptions.DuplicateResourceException;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.merchant.dto.response.MerchantResponse;
import com.durgesh.razorpay.merchant.dto.request.MerchantSignupRequest;
import com.durgesh.razorpay.merchant.entity.AppUser;
import com.durgesh.razorpay.merchant.entity.Merchant;
import com.durgesh.razorpay.merchant.repository.AppUserRepository;
import com.durgesh.razorpay.merchant.repository.MerchantRepository;
import com.durgesh.razorpay.merchant.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final MerchantRepository merchantRepository;
    private final AppUserRepository appUserRepository;

    @Override
    @Transactional
    public MerchantResponse signup(MerchantSignupRequest request) {
        log.info("Signing up merchant with request: {}", request.email());
        if(merchantRepository.existsByEmail(request.email())){
            log.error("Merchant with email {} already exists", request.email());
            throw new DuplicateResourceException(ExceptionsUtil.MERCHANT_ALREADY_EXISTS, "Merchant with email " + request.email() + " already exists");
        }

        Merchant merchant = Merchant.builder()
                .name(request.name())
                .email(request.email())
                .contactNumber(request.contactNumber())
                .businessName(request.businessName())
                .businessType(request.businessType())
                .status(MerchantStatus.PENDING_KYC)
                .build();
        Merchant savedMerchant = merchantRepository.save(merchant);
        log.info("Merchant saved with id: {}", savedMerchant.getId());

        AppUser appUser = AppUser.builder()
                .email(request.email())
                .passwordHash(request.password()) //TODO: Hash the password before saving
                .merchant(savedMerchant)
                .userRole(UserRole.OWNER)
                .build();
        AppUser savedAppUser = appUserRepository.save(appUser);

        log.info("AppUser saved with id: {}", savedAppUser.getId());

        MerchantResponse merchantResponse = MerchantResponse.builder() //TODO: Use a MapStruct to map entity to DTO
                .id(savedMerchant.getId())
                .name(savedMerchant.getName())
                .email(savedMerchant.getEmail())
                .businessName(savedMerchant.getBusinessName())
                .businessType(savedMerchant.getBusinessType())
                .merchantStatus(savedMerchant.getStatus())
                .build();

        return merchantResponse;
    }
}
