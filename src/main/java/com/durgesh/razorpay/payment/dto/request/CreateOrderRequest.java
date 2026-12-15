package com.durgesh.razorpay.payment.dto.request;

import com.durgesh.razorpay.payment.entity.Money;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

@Builder
public record CreateOrderRequest(
        @NotNull(message = "Amount is required")
        Money amount,

        @Size(max = 100)
        String receipt, //Order-id (known to merchant only not razorpay)

        Map<String,Object> notes, //merchant will provide info userdetails phone, address,ordered etc.

        LocalDateTime expiresAt
) {
}
