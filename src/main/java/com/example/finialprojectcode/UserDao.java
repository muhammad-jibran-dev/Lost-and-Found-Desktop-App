package com.example.finialprojectcode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Talks to the "users" table.
// Every method opens a connection and closes it again (try-with-resources).
public class UserDao extends BaseDao {

    // INSERT: saves a new user (Student or Admin)
    public void insert(User user) throws DatabaseException {
        String sql = "INSERT INTO users (reg_no, name, password, phone, is_admin) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getRegNo());
            ps.setString(2, user.getName());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getPhone());
            ps.setInt(5, user.isAdmin() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot save the user: " + e.getMessage());
        }
    }

    // SELECT: finds one user by reg number. Returns null if there is no such user.
    public User findByRegNo(String regNo) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE reg_no = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read the user: " + e.getMessage());
        }
    }

    // true if this reg number is already registered
    public boolean exists(String regNo) throws DatabaseException {
        String sql = "SELECT 1 FROM users WHERE reg_no = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot check the user: " + e.getMessage());
        }
    }

    // Turns one row of the table into a Student or an Admin object.
    private User mapRow(ResultSet rs) throws SQLException {
        String regNo = rs.getString("reg_no");
        String name = rs.getString("name");
        String password = rs.getString("password");
        String phone = rs.getString("phone");

        if (rs.getInt("is_admin") == 1) {
            return new Admin(regNo, name, password, phone);
        }
        return new Student(regNo, name, password, phone);
    }
}