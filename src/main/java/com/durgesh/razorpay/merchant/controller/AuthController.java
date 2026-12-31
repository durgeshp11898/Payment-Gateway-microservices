package com.durgesh.razorpay.merchant.controller;


import com.durgesh.razorpay.merchant.dto.request.LoginRequest;
import com.durgesh.razorpay.merchant.dto.response.LoginResponse;
import com.durgesh.razorpay.merchant.dto.response.MerchantResponse;
import com.durgesh.razorpay.merchant.dto.request.MerchantSignupRequest;
import com.durgesh.razorpay.merchant.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<MerchantResponse> signUp(@Valid  @RequestBody MerchantSignupRequest request) {
        log.info("Sign up request: {}", request);
        MerchantResponse merchantResponse =  authService.signup(request);
        log.info("Sign up response: {}", merchantResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(merchantResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid  @RequestBody LoginRequest request) {
        log.info("Login  request: {}", request);
        LoginResponse loginResponse =  authService.login(request);
        log.info("Login response: {}", loginResponse);
        return ResponseEntity.status(HttpStatus.OK).body(loginResponse);
    }



}
