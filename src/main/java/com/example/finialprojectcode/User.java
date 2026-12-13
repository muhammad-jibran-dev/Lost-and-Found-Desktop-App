package com.example.finialprojectcode;

// Abstract class: we never create a plain User.
// We create a Student or an Admin (both extend User).
public abstract class User {

    // private = encapsulation: other classes use getters
    private String regNo;
    private String name;
    private String password;
    private String phone;

    public User(String regNo, String name, String password, String phone) {
        this.regNo = regNo;
        this.name = name;
        this.password = password;
        this.phone = phone;
    }

    public String getRegNo() {
        return regNo;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }

    // true if the typed password is the same as the saved password
    public boolean checkPassword(String input) {
        return input != null && password.equals(input);
    }

    // each child class gives its own answer (polymorphism)
    public abstract String getRole();

    public abstract boolean isAdmin();

    @Override
    public String toString() {
        return name + " (" + regNo + ")";
    }
}
