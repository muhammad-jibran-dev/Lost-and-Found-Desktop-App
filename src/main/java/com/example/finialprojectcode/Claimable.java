package com.example.finialprojectcode;

// Interface: an item that can be claimed must have these two methods.
public interface Claimable {

    // true if somebody is allowed to claim this item right now
    boolean canBeClaimed();

    // true if enough of the given answers are correct
    boolean checkAnswers(String[] given);
}