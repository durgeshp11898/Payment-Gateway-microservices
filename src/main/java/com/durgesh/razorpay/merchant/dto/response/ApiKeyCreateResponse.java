package com.durgesh.razorpay.merchant.dto.response;

import com.durgesh.razorpay.common.enums.Environment;
import lombok.Builder;

import java.util.UUID;

@Builder
public record ApiKeyCreateResponse(
        UUID id,
        String keyId,
        String keySecret,
        Environment environment
) {
}
