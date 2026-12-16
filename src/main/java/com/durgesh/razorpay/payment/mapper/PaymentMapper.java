package com.durgesh.razorpay.payment.mapper;

import com.durgesh.razorpay.payment.dto.response.PaymentResponse;
import com.durgesh.razorpay.payment.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    @Mapping(target = "orderId", source = "orderRecord.id")
    PaymentResponse toPaymentResponse(Payment payment);

    @Mapping(target = "orderId", source = "orderRecord.id")
    List<PaymentResponse> toResponseList(List<Payment> paymentList);

}
