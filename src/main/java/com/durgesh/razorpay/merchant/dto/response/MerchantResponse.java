package com.durgesh.razorpay.merchant.dto.response;

import com.durgesh.razorpay.common.enums.BusinessType;
import com.durgesh.razorpay.common.enums.MerchantStatus;
import lombok.*;

import java.util.UUID;

@Builder
public record MerchantResponse (

        UUID id,
        String name,
        String email,
        String businessName,
        BusinessType businessType,
        MerchantStatus  merchantStatus
){

}
