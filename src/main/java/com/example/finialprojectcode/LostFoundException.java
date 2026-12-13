package com.example.finialprojectcode;

// Parent of all our own exceptions.
@SuppressWarnings("serial")
public class LostFoundException extends Exception {

    public LostFoundException(String message) {
        super(message);
    }
}
