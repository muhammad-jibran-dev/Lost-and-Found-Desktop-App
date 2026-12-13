package com.example.finialprojectcode;

// Thrown when a claim is not allowed
// (for example: the item is already claimed, or it is your own post).
@SuppressWarnings("serial")
public class ClaimNotAllowedException extends LostFoundException {

    public ClaimNotAllowedException(String message) {
        super(message);
    }
}
