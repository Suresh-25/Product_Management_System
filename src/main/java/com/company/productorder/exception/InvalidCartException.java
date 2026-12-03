package com.company.productorder.exception;

public class InvalidCartException extends RuntimeException {

    public InvalidCartException(String message) {
        super(message);
    }
}