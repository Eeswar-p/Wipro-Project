package com.sms.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public BusinessRuleException(String message) {
        this(message, HttpStatus.UNPROCESSABLE_ENTITY, "BUSINESS_RULE_VIOLATION");
    }

    public BusinessRuleException(String message, HttpStatus status) {
        this(message, status, "BUSINESS_RULE_VIOLATION");
    }

    public BusinessRuleException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
