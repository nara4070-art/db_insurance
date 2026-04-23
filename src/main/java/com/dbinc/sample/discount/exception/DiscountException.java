package com.dbinc.sample.discount.exception;

public class DiscountException extends RuntimeException {

    private final String errorCode;

    public DiscountException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
