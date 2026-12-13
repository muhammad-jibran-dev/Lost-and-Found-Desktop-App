package com.example.finialprojectcode;

import java.time.LocalDate;
import java.util.ArrayList;

// Builds in-app notifications from saved claims and possible item matches.
// Notifications are generated when requested; this version does not store them in a table.
public class NotificationService {
    private UserDao userDao;
    private ClaimDao claimDao;
    private ItemDao itemDao;
    //private MatchingService matchingService;

    public NotificationService() {
        userDao = new UserDao() ;
        claimDao = new ClaimDao();
        itemDao = new ItemDao();
        //matchingService = new MatchingService();
    }

    // Returns claim-status updates and possible matches for one logged-in user.
    public ArrayList<Notification> getNotifications(String regNo) throws LostFoundException {

        User current = Session.getCurrentUser();
        if (current == null) {
            throw new ValidationException("Please log in first");
        }
        if (regNo == null || !current.isAdmin()
                && !current.getRegNo().equalsIgnoreCase(regNo.trim())) {
            throw new UnauthorizedActionException();
        }

        ArrayList<Notification> notifications = new ArrayList<>();

        // Add a notification when one of this student's claims has been decided.
        if (!current.isAdmin()) {
            ArrayList<Claim> claims = claimDao.findByClaimer(current.getRegNo());
            for (Claim claim : claims) {
                if(Claim.STATUS_APPROVED.equals(claim.getStatus())){
                    String message = "Your claim for " + claim.getItemName()
                            + " has been approved.";

                    // add the contact details of the student who found the item
                    Item item = itemDao.findById(claim.getItemId());
                    if (item != null) {
                        User finder = userDao.findByRegNo(item.getPostedBy());
                        if (finder != null) {
                            message += " You can contact " + finder.getName()
                                    + " on " + finder.getPhone()
                                    + " to take your item.";
                        }
                    }

                    notifications.add(new Notification(current.getRegNo(),
                            message, claim.getClaimDate()));
                }
                 else if (Claim.STATUS_REJECTED.equals(claim.getStatus())) {
                    notifications.add(new Notification(current.getRegNo(),
                            "Your claim for " + claim.getItemName() + " was rejected.",
                            claim.getClaimDate()));
                }
            }

            // Check this student's lost posts for possible found-item matches.
            /*ArrayList<Item> posts = itemDao.findByPostedBy(current.getRegNo());
            for (Item post : posts) {
                if (post instanceof LostItem && Item.STATUS_LOST.equals(post.getStatus())) {
                    ArrayList<MatchResult> matches = matchingService.findMatches((LostItem) post);
                    for (MatchResult match : matches) {
                        FoundItem found = match.getFoundItem();
                        String message = "Possible match for your lost item '" + post.getName()
                                + "': found item '" + found.getName() + "' (Item #"
                                + found.getId() + ").";
                        notifications.add(new Notification(current.getRegNo(),
                                message, LocalDate.now()));
                    }
                }
            }*/
        }

        return notifications;
    }
}
