package com.example.finialprojectcode;


import java.time.LocalDate;

// Checks the data typed by the user.
// Every method is static, so we call it like: Validator.validateRegNo(text);
// If the data is wrong, the method throws a ValidationException.
public class Validator {
    // Validator.java mein add karein
    public static void validateCategory(String category) throws ValidationException {
        validateRequired("Category", category);
        for (String c : Item.getCategories()) {
            if (c.equals(category)) {
                return;                 // category list mein mil gayi, sab theek
            }
        }
        throw new ValidationException("Please choose a category from the list");
    }
    // Example of a correct reg number: SP26-BCS-013
    private static final String REG_NO_PATTERN = "^[A-Za-z]{2}[0-9]{2}-[A-Za-z]{3}-[0-9]{3}$";

    public static void validateRegNo(String regNo) throws ValidationException {
        validateRequired("Reg No", regNo);
        if (!regNo.trim().matches(REG_NO_PATTERN)) {
            throw new ValidationException("Reg No must look like SP26-BCS-013");
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        validateRequired("Password", password);
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters");
        }
    }

    public static void validateRequired(String fieldName, String value) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    public static void validateDateNotInFuture(LocalDate date) throws ValidationException {
        if (date == null) {
            throw new ValidationException("Date is required");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException("Date cannot be in the future");
        }
    }
}
