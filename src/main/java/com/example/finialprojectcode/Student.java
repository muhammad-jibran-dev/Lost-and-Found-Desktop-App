package com.example.finialprojectcode;

// A normal student user.
public class Student extends User {

    public Student(String regNo, String name, String password, String phone) {
        super(regNo, name, password, phone);
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    @Override
    public boolean isAdmin() {
        return false;
    }
}
