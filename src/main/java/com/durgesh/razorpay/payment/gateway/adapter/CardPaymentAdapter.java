package com.durgesh.razorpay.payment.gateway.adapter;

import com.durgesh.razorpay.payment.gateway.PaymentAdapter;
import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;
import com.durgesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.durgesh.razorpay.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardPaymentAdapter  implements PaymentAdapter {
    private final VaultService vaultService;
    @Override
    public PaymentResult initiate(PaymentRequest request) {
        log.info("Initiate Payment with CardPaymentAdapter, paymentId: {}", request.paymentId());
        String token = (String) request.methodDetails().get("token");
        PaymentProcessorResponse response = vaultService.charge(
                request.paymentId(), token, request.amount(), request.methodDetails()
        );

        return switch (response) {
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            case PaymentProcessorResponse.Failure failure -> new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorReference());
        };
    }

    @Override
    public PaymentResult capturePayment(UUID paymentId) {
        return new PaymentResult.Success("CARD_REF");
    }

}
