package com.durgesh.razorpay.payment.processor.strategy;

import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.common.utils.RandomizerUtil;
import com.durgesh.razorpay.payment.processor.PaymentProcessor;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class NetBankingPaymentProcessorStrategy implements PaymentProcessor {


    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {

        final String  BANK_CODE_FAIL = "BANK_CODE_FAIL";

        log.info("NetBankingPaymentProcessorStrategy invoked for PaymentId : {}", request.paymentId());
        String bankCode =  request.methodDetails() !=null ?
                request.methodDetails().get("BANK").toString() : null;
        if(BANK_CODE_FAIL.equals(bankCode)){
            log.error("Invalid Bank Details received in request with bank name : {}", request.methodDetails());
            return new PaymentProcessorResponse.Failure(ExceptionsUtil.INVALID_BANK_DETAILS,"" +
                    "Bank Rejected the transaction registration");
        }
        String processorRef = "NBK_PROCESSOR_"+ RandomizerUtil.randomBase64(16);
        String redirectRef = "https://redirect.bank.com/" +processorRef;
        return new PaymentProcessorResponse.Success(processorRef,redirectRef);
    }
}
