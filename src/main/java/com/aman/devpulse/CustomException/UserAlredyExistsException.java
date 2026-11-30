package com.aman.devpulse.CustomException;

public class UserAlredyExistsException extends RuntimeException{

    public UserAlredyExistsException(String message)
    {
        super(message);
    }
}
