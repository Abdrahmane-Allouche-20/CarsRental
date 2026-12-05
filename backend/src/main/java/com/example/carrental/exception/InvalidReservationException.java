package com.example.carrental.exception;

public class InvalidReservationException extends RuntimeException {
    public InvalidReservationException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidReservationException(String message) {
        super(message);
    }
}
