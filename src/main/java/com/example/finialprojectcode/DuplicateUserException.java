package com.example.finialprojectcode;

// Thrown when a reg number is already registered.
@SuppressWarnings("serial")
public class DuplicateUserException extends LostFoundException {

    public DuplicateUserException(String regNo) {
        super("Reg No " + regNo + " is already registered");
    }
}
