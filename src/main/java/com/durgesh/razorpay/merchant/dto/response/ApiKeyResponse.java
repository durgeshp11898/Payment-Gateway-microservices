package com.durgesh.razorpay.merchant.dto.response;

import com.durgesh.razorpay.common.enums.Environment;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ApiKeyResponse(

        UUID id,
        String keyId,
        Environment environment,
        boolean enabled,
        String keySecret,
        LocalDateTime lastUsedAt,
        LocalDateTime createdAt

) {
}
