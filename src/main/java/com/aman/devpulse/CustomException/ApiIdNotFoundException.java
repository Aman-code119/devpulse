package com.aman.devpulse.CustomException;

public class ApiIdNotFoundException extends RuntimeException {

    public ApiIdNotFoundException(String message) {
        super(message);
    }
}
