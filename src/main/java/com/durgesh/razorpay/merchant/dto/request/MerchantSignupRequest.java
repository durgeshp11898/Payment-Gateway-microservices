package com.durgesh.razorpay.merchant.dto.request;


import com.durgesh.razorpay.common.enums.BusinessType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
public record MerchantSignupRequest(

        @NotNull(message = "Name cannot be null")
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        String name,

        @Email(message = "Email should be valid")
        @NotNull(message = "Email cannot be null")
        String email,

        @NotNull(message = "Password cannot be null")
        @Size(min = 8, message = "Password must be at least 8 characters long")
        String password,

        @NotNull(message = "Contact number cannot be null")
        @Size(min = 10, max = 13, message = "Contact number must be between 10 and 13 characters")
        String contactNumber,

        @NotNull(message = "Business name cannot be null")
        String businessName,

        BusinessType businessType
){

}
