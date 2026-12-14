package com.durgesh.razorpay.common.exceptions;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends  RuntimeException{

    private final String resourceName;
    private final Object identifier;
    private final String errorCode;

    public ResourceNotFoundException(String errorCode, String resourceName, Object identifier) {
        super(String.format("%s with identifier %s not found", resourceName, identifier));
        this.errorCode = errorCode;
        this.resourceName = resourceName;
        this.identifier = identifier;
    }

}
