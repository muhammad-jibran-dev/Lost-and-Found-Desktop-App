package com.example.finialprojectcode;

// Thrown when a student tries to do an admin-only action.
@SuppressWarnings("serial")
public class UnauthorizedActionException extends LostFoundException {

    public UnauthorizedActionException() {
        super("Only the admin can do this action");
    }
}
