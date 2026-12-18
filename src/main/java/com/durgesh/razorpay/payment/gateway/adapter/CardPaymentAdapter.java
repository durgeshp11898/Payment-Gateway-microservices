package com.durgesh.razorpay.payment.gateway.adapter;

import com.durgesh.razorpay.payment.gateway.PaymentAdapter;
import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CardPaymentAdapter  implements PaymentAdapter {


    @Override
    public PaymentResult initiate(PaymentRequest request) {

        return null;
    }
}
