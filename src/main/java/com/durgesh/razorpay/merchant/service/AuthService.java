package com.durgesh.razorpay.merchant.service;

import com.durgesh.razorpay.merchant.dto.response.MerchantResponse;
import com.durgesh.razorpay.merchant.dto.request.MerchantSignupRequest;

public interface AuthService {

    MerchantResponse signup( MerchantSignupRequest request);
}
