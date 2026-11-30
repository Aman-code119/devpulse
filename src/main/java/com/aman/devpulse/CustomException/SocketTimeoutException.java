package com.aman.devpulse.CustomException;

public class SocketTimeoutException extends RuntimeException {
    public SocketTimeoutException(String message) {
        super(message);
    }
}
