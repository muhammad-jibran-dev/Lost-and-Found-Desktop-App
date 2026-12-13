package com.example.finialprojectcode;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

// Run this class one time to check the database connection.
// You can delete it after the test passes.
public class DatabaseTest {

    public static void main(String[] args) {
        try {
            DatabaseManager.initialize();
            System.out.println("Connected. Tables and default admin are ready.");

            try (Connection con = DatabaseManager.getConnection();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT name, is_admin FROM users WHERE reg_no = 'ADMIN'")) {
                if (rs.next()) {
                    System.out.println("Default admin found: " + rs.getString("name"));
                }
            }
        } catch (Exception e) {
            System.out.println("TEST FAILED: " + e.getMessage());
        }
    }
}