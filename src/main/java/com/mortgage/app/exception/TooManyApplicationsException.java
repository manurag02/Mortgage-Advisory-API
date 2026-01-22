package com.mortgage.app.exception;

public class TooManyApplicationsException extends RuntimeException {
    public TooManyApplicationsException(String message) {
        super(message);
    }
}
