package com.durgesh.razorpay.payment.processor.strategy;

import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.common.utils.RandomizerUtil;
import com.durgesh.razorpay.payment.processor.PaymentProcessor;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class UpiPaymentProcessorStrategy implements PaymentProcessor {

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String  VPA_CODE_FAIL = "fail@okaxis";

        log.info("UpiPaymentProcessorStrategy invoked for PaymentId : {}", request.paymentId());
        String vpaCode =  request.methodDetails() !=null ?
                request.methodDetails().get("vpa").toString() : null;
        if(VPA_CODE_FAIL.equals(vpaCode)){
            log.error("Invalid Upi Details received in request with bank name : {}", request.methodDetails());
            return new PaymentProcessorResponse.Failure(ExceptionsUtil.INVALID_UPI_DETAILS,"" +
                    "upi Rejected the transaction registration");
        }

        String processorRef = "UPI_PROCESSOR_"+ RandomizerUtil.randomBase64(16);
        String bankRef = "BANK_REF"+RandomizerUtil.randomBase64(16);
        return new PaymentProcessorResponse.Success(processorRef,bankRef);
    }
}

