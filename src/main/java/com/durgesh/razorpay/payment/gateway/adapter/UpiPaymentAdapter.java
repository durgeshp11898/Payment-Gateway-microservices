package com.durgesh.razorpay.payment.gateway.adapter;

import com.durgesh.razorpay.common.enums.PaymentMethod;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.payment.gateway.PaymentAdapter;
import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;
import com.durgesh.razorpay.payment.processor.PaymentProcessorRouter;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Component
public class UpiPaymentAdapter implements PaymentAdapter {
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentRequest request) {

        log.info("Initiate Payment with UpiPaymentAdapter, paymentId: {}", request.paymentId());
        try{
            PaymentProcessorRequest paymentProcessorRequest =
                    PaymentProcessorRequest.nonCardPayment(
                            request.paymentId(),
                            PaymentMethod.UPI,
                            request.amount(),
                            request.methodDetails()
                    );
            log.debug("PaymentProcessorRequest has been created : {} for PaymentId : {} ",paymentProcessorRequest, request.paymentId());
            PaymentProcessorResponse paymentProcessorResponse = paymentProcessorRouter.charge(paymentProcessorRequest);
            log.info("PaymentProcessorResponse : {} for PaymentId : {} ",paymentProcessorResponse,request.paymentId());
            return switch(paymentProcessorResponse){
                case PaymentProcessorResponse.Failure failure  ->
                        new PaymentResult.Failure(failure.errorCode(),failure.errorDescription());
                case PaymentProcessorResponse.Pending pending ->
                        new PaymentResult.Pending(pending.processorReference());
                case PaymentProcessorResponse.Success  success ->
                        new PaymentResult.Success(success.bankReference());
            };
        } catch (Exception e) {
            log.error("UpiPayment processing failed for PaymentId : {}", request.paymentId(), e.getMessage());
            return new PaymentResult.Failure(ExceptionsUtil.UPI_PAYMENT_FAILED, e.getMessage());

        }
    }

    @Override
    public PaymentResult capturePayment(UUID paymentId) {
        return new PaymentResult.Success("UPI_REF");
    }
}
