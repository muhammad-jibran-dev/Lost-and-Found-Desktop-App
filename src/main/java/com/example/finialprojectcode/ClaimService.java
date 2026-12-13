package com.example.finialprojectcode;

import java.time.LocalDate;
import java.util.ArrayList;

// Handles claim verification and admin decisions.
public class ClaimService {

    private ClaimDao claimDao;
    private ItemDao itemDao;

    public ClaimService() {
        claimDao = new ClaimDao();
        itemDao = new ItemDao();
    }

    // Submits a claim using the three answers typed by the logged-in student.
    public Claim submitClaim(int itemId, String[] answers) throws LostFoundException {

        User user = requireLogin();
        if (user.isAdmin()) {
            throw new ClaimNotAllowedException("Only a student can submit a claim");
        }

        if (answers == null || answers.length != FoundItem.QUESTION_COUNT) {
            throw new ValidationException("Please provide all three answer fields");
        }

        Item item = itemDao.findById(itemId);
        if (!(item instanceof FoundItem)) {
            throw new ClaimNotAllowedException("This found item does not exist");
        }

        FoundItem found = (FoundItem) item;
        if (!found.canBeClaimed()) {
            throw new ClaimNotAllowedException("This item is not available for claiming");
        }

        if (found.getPostedBy().equalsIgnoreCase(user.getRegNo())) {
            throw new ClaimNotAllowedException("You cannot claim your own found item");
        }

        // Correct: claim becomes PENDING and item becomes CLAIMED.
        // Wrong: claim is saved as REJECTED and item remains FOUND.
        boolean correct = found.checkAnswers(answers);
        String status = correct ? Claim.STATUS_PENDING : Claim.STATUS_REJECTED;

        Claim claim = new Claim(itemId, user.getRegNo(), answers,
                status, LocalDate.now());
        claimDao.insert(claim);

        if (correct) {
            itemDao.updateStatus(itemId, Item.STATUS_CLAIMED);
        }

        return claim;
    }

    // Returns claims waiting for admin review.
    public ArrayList<Claim> getPendingClaims() throws LostFoundException {
        requireAdmin();
        return claimDao.findPending();
    }

    // Returns claims belonging to the logged-in student.
    public ArrayList<Claim> getMyClaims(String regNo) throws LostFoundException {
        User user = requireLogin();
        if (user.isAdmin() || regNo == null
                || !user.getRegNo().equalsIgnoreCase(regNo.trim())) {
            throw new UnauthorizedActionException();
        }
        return claimDao.findByClaimer(user.getRegNo());
    }

    // Admin approves a pending claim and marks its item as RETURNED.
    public void approveClaim(int claimId) throws LostFoundException {
        requireAdmin();
        Claim claim = claimDao.findById(claimId);
        if (claim == null || !Claim.STATUS_PENDING.equals(claim.getStatus())) {
            throw new ClaimNotAllowedException("Pending claim not found");
        }

        Item item = itemDao.findById(claim.getItemId());
        if (item == null || !Item.STATUS_CLAIMED.equals(item.getStatus())) {
            throw new ClaimNotAllowedException("The claimed item is not in CLAIMED status");
        }

        claimDao.updateStatus(claimId, Claim.STATUS_APPROVED);
        itemDao.updateStatus(item.getId(), Item.STATUS_RETURNED);
    }

    // Admin rejects a pending claim and makes the item available again.
    public void rejectClaim(int claimId) throws LostFoundException {
        requireAdmin();
        Claim claim = claimDao.findById(claimId);
        if (claim == null || !Claim.STATUS_PENDING.equals(claim.getStatus())) {
            throw new ClaimNotAllowedException("Pending claim not found");
        }

        Item item = itemDao.findById(claim.getItemId());
        if (item == null || !Item.STATUS_CLAIMED.equals(item.getStatus())) {
            throw new ClaimNotAllowedException("The claimed item is not in CLAIMED status");
        }

        claimDao.updateStatus(claimId, Claim.STATUS_REJECTED);
        itemDao.updateStatus(item.getId(), Item.STATUS_FOUND);
    }

    private User requireLogin() throws ValidationException {
        User user = Session.getCurrentUser();
        if (user == null) {
            throw new ValidationException("Please log in first");
        }
        return user;
    }

    private void requireAdmin() throws UnauthorizedActionException {
        if (!Session.isAdmin()) {
            throw new UnauthorizedActionException();
        }
    }
}
