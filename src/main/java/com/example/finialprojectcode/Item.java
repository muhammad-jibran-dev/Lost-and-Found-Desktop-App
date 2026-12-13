package com.example.finialprojectcode;

import java.time.LocalDate;

// Abstract class: common data of every item.
// We create a LostItem or a FoundItem (both extend Item).
public abstract class Item {

    // ---- fixed values (constants) ----
    public static final String STATUS_LOST = "LOST";
    public static final String STATUS_FOUND = "FOUND";
    public static final String STATUS_CLAIMED = "CLAIMED";
    public static final String STATUS_RETURNED = "RETURNED";
    public static final String STATUS_HANDED_TO_ADMIN = "HANDED_TO_ADMIN";

    private static final String[] CATEGORIES = {
        "ID Card", "Wallet", "Phone", "Laptop / Tablet", "Books / Notes",
        "Keys", "Bag", "Bottle", "Calculator", "Other"
    };

    // ---- data of the item (private = encapsulation) ----
    private int id;              // the database gives the real id later
    private String name;
    private String category;
    private String description;
    private String location;
    private LocalDate date;
    private String status;
    private String postedBy;     // reg number of the student who posted

    public Item(String name, String category, String description,
                String location, LocalDate date, String postedBy) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.postedBy = postedBy;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPostedBy() {
        return postedBy;
    }

    // gives a copy of the category list (for the ComboBox later)
    public static String[] getCategories() {
        return CATEGORIES.clone();
    }

    // each child class gives its own answer (polymorphism)
    public abstract String getType();

    public abstract String getDetails();

    @Override
    public String toString() {
        return "#" + id + " " + name + " (" + getType() + ", " + status + ")";
    }
}
