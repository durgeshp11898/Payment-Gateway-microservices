package com.durgesh.razorpay.payment.gateway.adapter;

import com.durgesh.razorpay.payment.gateway.PaymentAdapter;
import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class CardPaymentAdapter  implements PaymentAdapter {


    @Override
    public PaymentResult initiate(PaymentRequest request) {

        return null;
    }

    @Override
    public PaymentResult capturePayment(UUID paymentId) {
        return null;
    }
}
