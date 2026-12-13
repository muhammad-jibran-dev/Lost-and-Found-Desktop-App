package com.example.finialprojectcode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

// Talks to the "items" table.
// One table keeps both LostItem and FoundItem. The column "type" tells which one it is.
// A lost item does not use kept_at, question1-3 and answer1-3 (they stay empty/NULL).
// A found item does not use contact (it stays empty/NULL).
public class ItemDao extends BaseDao {

    // INSERT: saves a new item and gives back the id created by the database.
    public int insert(Item item) throws DatabaseException {
        String sql = "INSERT INTO items (type, name, category, description, location, item_date, "
                + "status, posted_by, contact, kept_at, "
                + "question1, question2, question3, answer1, answer2, answer3) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // these stay null for the kind of item that does not have them
        String contact = null;
        String keptAt = null;
        String[] questions = new String[3];
        String[] answers = new String[3];

        /*if (item instanceof LostItem) {
            LostItem lost = (LostItem) item;
            contact = lost.getContact();
        } else if (item instanceof FoundItem) {*/
            FoundItem found = (FoundItem) item;
            keptAt = found.getKeptAt();
            questions = found.getQuestions();
            answers = found.getAnswersForStorage();
       // }

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getType());
            ps.setString(2, item.getName());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getLocation());
            ps.setDate(6, java.sql.Date.valueOf(item.getDate()));
            ps.setString(7, item.getStatus());
            ps.setString(8, item.getPostedBy());
            ps.setString(9, contact);
            ps.setString(10, keptAt);
            ps.setString(11, valueAt(questions, 0));
            ps.setString(12, valueAt(questions, 1));
            ps.setString(13, valueAt(questions, 2));
            ps.setString(14, valueAt(answers, 0));
            ps.setString(15, valueAt(answers, 1));
            ps.setString(16, valueAt(answers, 2));
            ps.executeUpdate();

            // the database made a new id for this item: read it and give it to the object
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    item.setId(id);
                    return id;
                }
            }
            throw new DatabaseException("The item was saved but no id was returned");
        } catch (SQLException e) {
            throw new DatabaseException("Cannot save the item: " + e.getMessage());
        }
    }

    // SELECT one item by id. Returns null if there is no such item.
    public Item findById(int id) throws DatabaseException {
        String sql = "SELECT * FROM items WHERE id = ?";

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
            throw new DatabaseException("Cannot read the item: " + e.getMessage());
        }
    }

    // SELECT all items, the newest first
    public ArrayList<Item> findAll() throws DatabaseException {
        String sql = "SELECT * FROM items ORDER BY id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return readList(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read the items: " + e.getMessage());
        }
    }

    // SELECT all LOST items or all FOUND items (type is "LOST" or "FOUND")
    public ArrayList<Item> findByType(String type) throws DatabaseException {
        String sql = "SELECT * FROM items WHERE type = ? ORDER BY id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, type);
            return readList(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read the items: " + e.getMessage());
        }
    }

    // SELECT the items posted by one student ("My Posts")
    public ArrayList<Item> findByPostedBy(String regNo) throws DatabaseException {
        String sql = "SELECT * FROM items WHERE posted_by = ? ORDER BY id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNo);
            return readList(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read the items: " + e.getMessage());
        }
    }

    // SEARCH: every filter is optional. Pass null or "" to skip a filter.
    //   keyword  -> part of the item name
    //   category -> exactly the same category
    //   place    -> part of the place
    //   date     -> exactly the same date
    public ArrayList<Item> search(String keyword, String category, String place, LocalDate date)
            throws DatabaseException {
        String sql = "SELECT * FROM items WHERE 1 = 1";
        ArrayList<Object> values = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND LOWER(name) LIKE ?";               // LOWER: capital or small letters, both work
            values.add("%" + keyword.trim().toLowerCase() + "%");
        }
        if (category != null && !category.trim().isEmpty()) {
            sql += " AND category = ?";
            values.add(category.trim());
        }
        if (place != null && !place.trim().isEmpty()) {
            sql += " AND LOWER(location) LIKE ?";
            values.add("%" + place.trim().toLowerCase() + "%");
        }
        if (date != null) {
            sql += " AND item_date = ?";
            values.add(java.sql.Date.valueOf(date));
        }
        sql += " ORDER BY id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.size(); i++) {
                ps.setObject(i + 1, values.get(i));
            }
            return readList(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot search the items: " + e.getMessage());
        }
    }

    // SELECT the found items that have one status (for example "FOUND").
    // MatchingService uses this to compare found items with a lost item.
    public ArrayList<FoundItem> findFoundWithStatus(String status) throws DatabaseException {
        String sql = "SELECT * FROM items WHERE type = 'FOUND' AND status = ? ORDER BY id DESC";
        ArrayList<FoundItem> list = new ArrayList<>();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add((FoundItem) mapRow(rs));    // type is FOUND, so it is a FoundItem
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read the found items: " + e.getMessage());
        }
    }
    // saves the picture of a found item in its own table
    public void saveImage(int itemId, byte[] image) throws DatabaseException {
        String sql = "INSERT INTO item_images (item_id, image) VALUES (?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setBytes(2, image);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot save the image: " + e.getMessage());
        }
    }

    // reads the picture of an item (null if it has no picture)
    public byte[] findImage(int itemId) throws DatabaseException {
        String sql = "SELECT image FROM item_images WHERE item_id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBytes("image") : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read the image: " + e.getMessage());
        }
    }

    // UPDATE: changes the status of one item
    public void updateStatus(int id, String status) throws DatabaseException {
        String sql = "UPDATE items SET status = ? WHERE id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot change the status: " + e.getMessage());
        }
    }

    // DELETE: removes one item
    public void delete(int id) throws DatabaseException {
        String deleteImage = "DELETE FROM item_images WHERE item_id = ?";
        String deleteItem = "DELETE FROM items WHERE id = ?";

        try (Connection con = getConnection()) {

            // first delete the picture of the item (if it has one)
            try (PreparedStatement ps = con.prepareStatement(deleteImage)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            // then delete the item itself
            try (PreparedStatement ps = con.prepareStatement(deleteItem)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Cannot delete the item: " + e.getMessage());
        }
    }

    // COUNT the items of one type ("LOST" or "FOUND")
    public int countByType(String type) throws DatabaseException {
        return count("SELECT COUNT(*) FROM items WHERE type = ?", type);
    }

    // COUNT the items that have one status (for example "RETURNED")
    public int countByStatus(String status) throws DatabaseException {
        return count("SELECT COUNT(*) FROM items WHERE status = ?", status);
    }

    // ---------------- private helpers ----------------

    private int count(String sql, String value) throws DatabaseException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot count the items: " + e.getMessage());
        }
    }

    // runs a SELECT and turns every row into an Item object
    private ArrayList<Item> readList(PreparedStatement ps) throws SQLException {
        ArrayList<Item> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // gives array[index], or null if the array is too short
    private String valueAt(String[] array, int index) {
        if (array == null || index >= array.length) {
            return null;
        }
        return array[index];
    }

    // Turns one row of the table into a LostItem or a FoundItem object.
    private Item mapRow(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        String name = rs.getString("name");
        String category = rs.getString("category");
        String description = rs.getString("description");
        String location = rs.getString("location");
        LocalDate date = rs.getDate("item_date").toLocalDate();
        String postedBy = rs.getString("posted_by");

        Item item;
        /*if (type.equals("LOST")) {
            item = new LostItem(name, category, description, location, date,
                    postedBy, rs.getString("contact"));
        } else {*/
            String[] questions = {
                    rs.getString("question1"), rs.getString("question2"), rs.getString("question3")
            };
            String[] answers = {
                    rs.getString("answer1"), rs.getString("answer2"), rs.getString("answer3")
            };
            item = new FoundItem(name, category, description, location, date,
                    postedBy, rs.getString("kept_at"), questions, answers);
        //}

        // the constructors set the first status, so we put the real saved values back
        item.setId(rs.getInt("id"));
        item.setStatus(rs.getString("status"));
        return item;
    }
}