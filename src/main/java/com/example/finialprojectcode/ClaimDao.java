
package com.example.finialprojectcode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// Talks to the "claims" table.
public class ClaimDao extends BaseDao {

    // Saves a claim and returns the ID created by the database.
    public int insert(Claim claim) throws DatabaseException {

        String sql = "INSERT INTO claims (item_id, claimer_reg_no, answer1_given, "
                + "answer2_given, answer3_given, status, claim_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String[] answers = claim.getAnswersGiven();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, claim.getItemId());
            ps.setString(2, claim.getClaimerRegNo());
            ps.setString(3, valueAt(answers, 0));
            ps.setString(4, valueAt(answers, 1));
            ps.setString(5, valueAt(answers, 2));
            ps.setString(6, claim.getStatus());
            ps.setDate(7, java.sql.Date.valueOf(claim.getClaimDate()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    claim.setId(id);
                    return id;
                }
            }

            throw new DatabaseException(
                    "The claim was saved but no id was returned");

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Cannot save the claim: " + e.getMessage());
        }
    }

    // Finds one claim by ID. Returns null if it does not exist.
    public Claim findById(int id) throws DatabaseException {

        String sql = "SELECT c.*, i.name AS item_name FROM claims c "
                + "LEFT JOIN items i ON c.item_id = i.id WHERE c.id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Cannot read the claim: " + e.getMessage());
        }
    }

    // Finds all claims, newest first.
    public ArrayList<Claim> findAll() throws DatabaseException {

        String sql = "SELECT c.*, i.name AS item_name FROM claims c "
                + "LEFT JOIN items i ON c.item_id = i.id ORDER BY c.id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            return readList(ps);

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Cannot read the claims: " + e.getMessage());
        }
    }

    // Finds all pending claims.
    public ArrayList<Claim> findPending() throws DatabaseException {

        String sql = "SELECT c.*, i.name AS item_name FROM claims c "
                + "LEFT JOIN items i ON c.item_id = i.id "
                + "WHERE c.status = ? ORDER BY c.id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, Claim.STATUS_PENDING);

            return readList(ps);

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Cannot read pending claims: " + e.getMessage());
        }
    }

    // Finds all claims submitted by one student.
    public ArrayList<Claim> findByClaimer(String regNo)
            throws DatabaseException {

        String sql = "SELECT c.*, i.name AS item_name FROM claims c "
                + "LEFT JOIN items i ON c.item_id = i.id "
                + "WHERE c.claimer_reg_no = ? ORDER BY c.id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, regNo);

            return readList(ps);

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Cannot read the student's claims: " + e.getMessage());
        }
    }

    // Changes the status of a claim.
    public void updateStatus(int id, String status)
            throws DatabaseException {

        String sql = "UPDATE claims SET status = ? WHERE id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Cannot change the claim status: " + e.getMessage());
        }
    }

    // Reads all rows returned by a SELECT query.
    private ArrayList<Claim> readList(PreparedStatement ps)
            throws SQLException {

        ArrayList<Claim> list = new ArrayList<>();

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    // Converts one database row into a Claim object.
    private Claim mapRow(ResultSet rs) throws SQLException {

        String[] answers = {
                rs.getString("answer1_given"),
                rs.getString("answer2_given"),
                rs.getString("answer3_given")
        };

        Claim claim = new Claim(
                rs.getInt("item_id"),
                rs.getString("claimer_reg_no"),
                answers,
                rs.getString("status"),
                rs.getDate("claim_date").toLocalDate()
        );

        claim.setId(rs.getInt("id"));

        String itemName = rs.getString("item_name");
        claim.setItemName(itemName == null ? "" : itemName);

        return claim;
    }

    // Returns the requested answer, or null if the array is too short.
    private String valueAt(String[] answers, int index) {
        if (answers == null || index >= answers.length) {
            return null;
        }
        return answers[index];
    }
}
