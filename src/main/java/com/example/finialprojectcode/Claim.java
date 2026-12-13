
package com.example.finialprojectcode;

import java.time.LocalDate;

// A request by a student: "this found item is mine".
public class Claim {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    private int id;                  // the database gives the real id later
    private int itemId;              // which item is claimed
    private String claimerRegNo;     // who claims
    private String[] answersGiven;   // three answers typed by the claimer
    private String status;
    private LocalDate claimDate;
    private String itemName;         // only for showing in tables

    public Claim(int itemId, String claimerRegNo, String[] answersGiven,
                 String status, LocalDate claimDate) {
        this.itemId = itemId;
        this.claimerRegNo = claimerRegNo;
        this.answersGiven = answersGiven == null
                ? new String[3] : answersGiven.clone();
        this.status = status;
        this.claimDate = claimDate;
        this.itemName = "";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getItemId() {
        return itemId;
    }

    public String getClaimerRegNo() {
        return claimerRegNo;
    }

    public String[] getAnswersGiven() {
        return answersGiven.clone();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    @Override
    public String toString() {
        return "Claim #" + id + " for " + itemName + " (item " + itemId + ") by "
                + claimerRegNo + " - " + status;
    }
}
