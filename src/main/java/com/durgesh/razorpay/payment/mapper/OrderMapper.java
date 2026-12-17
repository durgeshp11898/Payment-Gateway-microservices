package com.durgesh.razorpay.payment.mapper;

import com.durgesh.razorpay.payment.dto.response.OrderResponse;
import com.durgesh.razorpay.payment.entity.OrderRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

   @Mapping(target ="amount" ,source ="amount" )
   OrderResponse  toOrderResponse(OrderRecord orderRecord);
}
