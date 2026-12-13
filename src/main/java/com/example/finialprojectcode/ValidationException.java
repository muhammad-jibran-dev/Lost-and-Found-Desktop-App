package com.example.finialprojectcode;


// Thrown when the user enters wrong or empty data.
@SuppressWarnings("serial")
public class ValidationException extends LostFoundException {

    public ValidationException(String message) {
        super(message);
    }
}
