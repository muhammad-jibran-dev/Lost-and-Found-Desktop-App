package com.example.finialprojectcode;

import java.time.LocalDate;

// A short message for one user, for example "A possible match was found".
public class Notification {

    private String regNo;       // the user who gets the message
    private String message;
    private LocalDate date;

    public Notification(String regNo, String message, LocalDate date) {
        this.regNo = regNo;
        this.message = message;
        this.date = date;
    }

    public String getRegNo() {
        return regNo;
    }

    public String getMessage() {
        return message;
    }

    public LocalDate getDate() {
        return date;
    }
}
