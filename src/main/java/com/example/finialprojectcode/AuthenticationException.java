package com.example.finialprojectcode;

// Thrown when the reg number or password is wrong at login.
@SuppressWarnings("serial")
public class AuthenticationException extends LostFoundException {

    public AuthenticationException() {
        super("Wrong Reg No or password");
    }
}
