package com.durgesh.razorpay.merchant.service;

import com.durgesh.razorpay.merchant.dto.MerchantResponse;
import com.durgesh.razorpay.merchant.dto.MerchantSignupRequest;
import jakarta.validation.Valid;

public interface AuthService {

    MerchantResponse signup( MerchantSignupRequest request);
}
