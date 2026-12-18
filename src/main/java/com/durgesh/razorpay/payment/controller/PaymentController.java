package com.durgesh.razorpay.payment.controller;

import com.durgesh.razorpay.payment.dto.request.PaymentInitRequest;
import com.durgesh.razorpay.payment.dto.response.PaymentResponse;
import com.durgesh.razorpay.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/payments")
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(@Valid @RequestBody PaymentInitRequest paymentInitRequest ) {
        UUID merchantId = UUID.fromString("edc8c47c-7fd0-4f73-a3f1-24e645d3079c"); //TODO:: replace with merchant context
        log.info("initiatePayment for orderID : {} and merchantId : {}",paymentInitRequest.orderId(),merchantId);
        PaymentResponse paymentResponse = paymentService.intiatePayment(merchantId,paymentInitRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentResponse);
    }

}
