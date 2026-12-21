package com.durgesh.razorpay.vault.dto.response;

import com.durgesh.razorpay.common.enums.CardBrand;

public record TokenizeResponse(
        String token,
        String lastFour,
        CardBrand brand,
        Integer expiryMonth,
        Integer expiryYear) {

}
