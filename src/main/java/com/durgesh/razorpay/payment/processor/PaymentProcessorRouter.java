package com.durgesh.razorpay.payment.processor;

import com.durgesh.razorpay.common.enums.PaymentMethod;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Component
public class PaymentProcessorRouter {

    private final Map<PaymentMethod, PaymentProcessor> paymentProcessors;

    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        log.info("Initiating PaymentProcessorRouter : {}",request.method());

        PaymentProcessor processor = paymentProcessors.get(request.method());
        log.info("Found the processor for request is : {}",processor);

        if (processor == null) {
            throw new IllegalArgumentException("No payment processor registered for method: "+request.method());
        }
        log.info("PaymentProcessorRouter processor for PaymentId : {} and  PaymentResult is : {}",request.paymentId(),processor);

        PaymentProcessorResponse response = processor.charge(request);
        log.info("PaymentProcessorResponse : {} for paymentId : {}",response, request.paymentId());
        return response;
    }

}
