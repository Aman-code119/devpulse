package com.aman.devpulse.CustomException;

public class TrialLimitExceededException extends RuntimeException {
    public TrialLimitExceededException(String message) {
        super(message);
    }
}
