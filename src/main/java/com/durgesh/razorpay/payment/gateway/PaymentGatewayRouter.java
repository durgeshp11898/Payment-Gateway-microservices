package com.durgesh.razorpay.payment.gateway;


import com.durgesh.razorpay.common.enums.PaymentMethod;
import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentGatewayRouter {

    private final Map<PaymentMethod,PaymentAdapter> paymentMethodPaymentAdapterMap;

    public PaymentResult initiatePayment(PaymentRequest request){
        log.info("Initiating PaymentGatewayRouter");
        PaymentAdapter adapter = paymentMethodPaymentAdapterMap.get(request.method());
        log.info("Found the Adapter for request is : {}",adapter);
        if (adapter == null) {
            throw new IllegalArgumentException("No payment adapter registered for method: "+request.method());
        }
        PaymentResult paymentResult = adapter.initiate(request);
        log.info("PaymentGatewayRouter paymentResult for PaymentId : {} and  PaymentResult is : {}",request.paymentId(),paymentResult);
        return paymentResult;
    }

    public PaymentResult capturePayment(PaymentMethod method, UUID paymentId) {
        log.info("Initiating PaymentGatewayRouter for capturePayment");
        PaymentAdapter adapter = paymentMethodPaymentAdapterMap.get(method);
        log.info("Found the Adapter for capturePayment is : {}",adapter);
        if (adapter == null) {
            throw new IllegalArgumentException("No payment adapter registered for method: "+method);
        }
        PaymentResult paymentResult = adapter.capturePayment(paymentId);
        log.info("PaymentGatewayRouter paymentResult for method : {} and  PaymentResult is : {}",method,paymentResult);
        return paymentResult;

    }
}
