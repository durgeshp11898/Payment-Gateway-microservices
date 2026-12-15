package com.durgesh.razorpay.common.exceptions;

import lombok.Getter;

@Getter
public class ResourceNotEnabledException  extends RuntimeException {

    private final String resourceName;
    private final String errorCode;

    public ResourceNotEnabledException(String errorCode, String resourceName, Object identifier) {
        super(String.format("%s with identifier %s not found", resourceName, errorCode));
        this.errorCode = errorCode;
        this.resourceName = resourceName;
    }
}
