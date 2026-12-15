package com.durgesh.razorpay.payment.controller;

import com.durgesh.razorpay.payment.dto.request.CreateOrderRequest;
import com.durgesh.razorpay.payment.dto.response.OrderResponse;
import com.durgesh.razorpay.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/v1/orders")
@Slf4j
public class OrderController {

    private final OrderService orderService;
    //dummy merchant added for Order
    UUID merchantId = UUID.fromString("edc8c47c-7fd0-4f73-a3f1-24e645d3079c");//TODO: Replace it with Merchant id

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        log.info("Order Creation Flow Started for Order : {}",request);
        OrderResponse orderResponse =  orderService.createOrder(merchantId,request);
        //merchantContext.getMerchantId()
        log.info("Order has been created successfully !");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderResponse);
    }

}
