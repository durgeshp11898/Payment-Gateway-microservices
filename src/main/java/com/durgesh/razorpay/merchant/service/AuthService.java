package com.durgesh.razorpay.merchant.service;

import com.durgesh.razorpay.merchant.dto.request.LoginRequest;
import com.durgesh.razorpay.merchant.dto.response.LoginResponse;
import com.durgesh.razorpay.merchant.dto.response.MerchantResponse;
import com.durgesh.razorpay.merchant.dto.request.MerchantSignupRequest;

public interface AuthService {

    MerchantResponse signup( MerchantSignupRequest request);

    LoginResponse login(LoginRequest request);
}
