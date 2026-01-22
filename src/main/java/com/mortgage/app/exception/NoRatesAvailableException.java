package com.mortgage.app.exception;

public class NoRatesAvailableException extends RuntimeException {
    public NoRatesAvailableException(String message) {
        super(message);
    }
}
