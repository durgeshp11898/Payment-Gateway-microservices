package com.durgesh.razorpay.common.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse (
        String errorCode,
        String errorMessage,
        LocalDateTime timestamp,
        List<FieldError> fieldErrors
){

    public record  FieldError(
            String field,
            String message
    ){}

    public static ErrorResponse of(String errorCode, String errorMessage, List<FieldError> fieldErrors) {
        return new ErrorResponse(errorCode, errorMessage, LocalDateTime.now(), fieldErrors);
    }
}
