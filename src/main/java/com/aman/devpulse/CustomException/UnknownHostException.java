package com.aman.devpulse.CustomException;

public class UnknownHostException extends RuntimeException {
    public UnknownHostException(String message) {
        super(message);
    }
}
