package com.example.finialprojectcode;

// Thrown when something goes wrong with the database.
@SuppressWarnings("serial")
public class DatabaseException extends LostFoundException {

    public DatabaseException(String message) {
        super(message);
    }
}
