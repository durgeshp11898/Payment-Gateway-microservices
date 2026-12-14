package com.durgesh.razorpay.merchant.dto.request;

import com.durgesh.razorpay.common.enums.Environment;

public record ApiKeyRequest(
        Environment environment
) {
}
