package com.briefready.service;

public class ReviewFailedException extends RuntimeException {

    public ReviewFailedException(String message) {
        super(message);
    }

    public ReviewFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}