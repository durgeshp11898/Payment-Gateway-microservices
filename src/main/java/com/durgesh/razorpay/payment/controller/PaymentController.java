package com.durgesh.razorpay.payment.controller;

import com.durgesh.razorpay.merchant.security.MerchantContext;
import com.durgesh.razorpay.payment.dto.request.PaymentInitRequest;
import com.durgesh.razorpay.payment.dto.response.PaymentResponse;
import com.durgesh.razorpay.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/payments")
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;
    private final MerchantContext merchantContext;

    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(@Valid @RequestBody PaymentInitRequest paymentInitRequest ) {
        UUID merchantId = merchantContext.getMerchantId();
        log.info("initiatePayment for orderID : {} and merchantId : {}",paymentInitRequest.orderId(),merchantId);
        PaymentResponse paymentResponse = paymentService.initiatePayment(merchantId,paymentInitRequest);
        log.info("PaymentResponse : {} for OrderId : {} ",paymentResponse,paymentInitRequest.orderId());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentResponse);
    }


    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<PaymentResponse> capturePayment(@PathVariable UUID  paymentId ) {
        UUID merchantId = merchantContext.getMerchantId();
        log.info("capturePayment for paymentId : {} ",paymentId,merchantId);
        PaymentResponse paymentResponse = paymentService.capturePayment(paymentId,merchantId);
        log.info("PaymentResponse : {} for paymentId : {} ",paymentResponse,paymentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentResponse);
    }

}
