package com.example.finialprojectcode;

// Security office or staff user. Admin has extra rights in the app.
public class Admin extends User {

    public Admin(String regNo, String name, String password, String phone) {
        super(regNo, name, password, phone);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public boolean isAdmin() {
        return true;
    }
}
