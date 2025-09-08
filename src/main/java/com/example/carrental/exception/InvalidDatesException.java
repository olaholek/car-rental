package com.example.carrental.exception;

public class InvalidDatesException extends RuntimeException {

    public InvalidDatesException() {
        super();
    }

    public InvalidDatesException(String message) {
        super(message);
    }
}
