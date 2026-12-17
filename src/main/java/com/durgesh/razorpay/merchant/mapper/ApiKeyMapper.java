package com.durgesh.razorpay.merchant.mapper;

import com.durgesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.durgesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.durgesh.razorpay.merchant.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApiKeyMapper {

    ApiKeyCreateResponse toCreateResponse(ApiKey apiKey);
    ApiKeyResponse toApiKeyResponse(ApiKey apiKey);
    List<ApiKeyResponse> toResponseList(List<ApiKey> apiKeyList);

}


