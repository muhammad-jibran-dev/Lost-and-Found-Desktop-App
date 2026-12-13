package com.example.finialprojectcode;

// Totals shown to the admin.
public class Statistics {

    private int totalLost;
    private int totalFound;
    private int totalReturned;

    public Statistics(int totalLost, int totalFound, int totalReturned) {
        this.totalLost = totalLost;
        this.totalFound = totalFound;
        this.totalReturned = totalReturned;
    }

    public int getTotalLost() {
        return totalLost;
    }

    public int getTotalFound() {
        return totalFound;
    }

    public int getTotalReturned() {
        return totalReturned;
    }
}
