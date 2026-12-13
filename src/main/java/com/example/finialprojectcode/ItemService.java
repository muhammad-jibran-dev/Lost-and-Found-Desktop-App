package com.example.finialprojectcode;

import java.time.LocalDate;
import java.util.ArrayList;

// Handles item rules. ItemDao only performs database operations.
public class ItemService {
    private static final int MAX_IMAGE_BYTES = 2 * 1024 * 1024;   // 2 MB
    private ItemDao itemDao;

    public ItemService() {
        itemDao = new ItemDao();
    }

    // Creates and saves a lost-item report for the logged-in user.
/*    public LostItem reportLost(String name, String category, String description,
                               String place, LocalDate date, String contact)
            throws LostFoundException {

        User user = requireLogin();
        Validator.validateRequired("Item name", name);
        Validator.validateCategory(category);
        Validator.validateRequired("Description", description);
        Validator.validateRequired("Place", place);
        Validator.validateDateNotInFuture(date);
        Validator.validateRequired("Contact", contact);

        LostItem item = new LostItem(name.trim(), category, description.trim(),
                place.trim(), date, user.getRegNo(), contact.trim());
        itemDao.insert(item);
        return item;
    }
*/
    // Creates and saves a found-item report with three private questions/answers.
    public FoundItem reportFound(String name, String category, String description,
                                 String place, LocalDate date, String keptAt,
                                 String[] questions, String[] answers)
            throws LostFoundException {

        User user = requireLogin();
        Validator.validateRequired("Item name", name);
        Validator.validateCategory(category);
        Validator.validateRequired("Description", description);
        Validator.validateRequired("Place", place);
        Validator.validateDateNotInFuture(date);
        Validator.validateRequired("Kept at", keptAt);
        validateQuestionsAndAnswers(questions, answers);

        FoundItem item = new FoundItem(name.trim(), category, description.trim(),
                place.trim(), date, user.getRegNo(), keptAt.trim(), questions, answers);
        itemDao.insert(item);
        return item;
    }

    // Returns every item, newest first.
    public ArrayList<Item> getAllItems() throws LostFoundException {
        requireLogin();
        return itemDao.findAll();
    }

    // Returns LOST or FOUND items only.
    public ArrayList<Item> getItemsByType(String type) throws LostFoundException {
        requireLogin();
        if (type == null || (!type.equalsIgnoreCase("LOST") && !type.equalsIgnoreCase("FOUND"))) {
            throw new ValidationException("Type must be LOST or FOUND");
        }
        return itemDao.findByType(type.trim().toUpperCase());
    }

    // Returns posts of the current user. Admin can view any user's posts.
    public ArrayList<Item> getMyPosts(String regNo) throws LostFoundException {
        User current = requireLogin();
        Validator.validateRequired("Reg No", regNo);

        if (!current.isAdmin() && !current.getRegNo().equalsIgnoreCase(regNo.trim())) {
            throw new UnauthorizedActionException();
        }
        String targetRegNo = current.isAdmin() ? regNo.trim() : current.getRegNo();
        return itemDao.findByPostedBy(targetRegNo);
    }

    // Finds one item by its database ID.
    public Item getItemById(int id) throws LostFoundException {
        requireLogin();
        return itemDao.findById(id);
    }

    // Searches by any combination of keyword, category, place and date.
    public ArrayList<Item> search(String keyword, String category,
                                  String place, LocalDate date) throws LostFoundException {
        requireLogin();
        return itemDao.search(keyword, category, place, date);
    }

    // Deletes a post. Only an admin is allowed to do this.
    public void deleteItem(int id) throws LostFoundException {
        requireAdmin();
        Item item = itemDao.findById(id);
        if (item == null) {
            throw new ValidationException("Item not found");
        }
        itemDao.delete(id);
    }

    // Marks an item as returned after the admin confirms handover.
    public void markReturned(int id) throws LostFoundException {
        requireAdmin();
        Item item = itemDao.findById(id);
        if (item == null) {
            throw new ValidationException("Item not found");
        }
        if (Item.STATUS_RETURNED.equals(item.getStatus())
                || Item.STATUS_HANDED_TO_ADMIN.equals(item.getStatus())) {
            throw new ValidationException("This item cannot be marked as returned again");
        }
        itemDao.updateStatus(id, Item.STATUS_RETURNED);
    }

    // Moves found items to the admin after they have remained unclaimed for 30 days.
    public int expireOldItems() throws DatabaseException {
        ArrayList<FoundItem> foundItems = itemDao.findFoundWithStatus(Item.STATUS_FOUND);
        int expired = 0;

        for (FoundItem item : foundItems) {
            if (item.isUnclaimedFor(30)) {
                itemDao.updateStatus(item.getId(), Item.STATUS_HANDED_TO_ADMIN);
                expired++;
            }
        }
        return expired;
    }

    // Creates the statistics shown in the admin panel.
    public Statistics getStatistics() throws LostFoundException {
        requireAdmin();
        int totalLost = itemDao.countByType("LOST");
        int totalFound = itemDao.countByType("FOUND");
        int totalReturned = itemDao.countByStatus(Item.STATUS_RETURNED);
        return new Statistics(totalLost, totalFound, totalReturned);
    }

    private void validateQuestionsAndAnswers(String[] questions, String[] answers)
            throws ValidationException {
        if (questions == null || answers == null
                || questions.length != FoundItem.QUESTION_COUNT
                || answers.length != FoundItem.QUESTION_COUNT) {
            throw new ValidationException("Exactly three questions and three answers are required");
        }

        for (int i = 0; i < FoundItem.QUESTION_COUNT; i++) {
            Validator.validateRequired("Question " + (i + 1), questions[i]);
            Validator.validateRequired("Answer " + (i + 1), answers[i]);
        }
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
    // Same as reportFound, but with a picture instead of a description.
    public FoundItem reportFoundWithImage(String name, String category, byte[] image,
                                          String place, LocalDate date, String keptAt,
                                          String[] questions, String[] answers)
            throws LostFoundException {

        User user = requireLogin();
        Validator.validateRequired("Item name", name);
        Validator.validateCategory(category);
        if (image == null || image.length == 0) {
            throw new ValidationException("Please choose a picture of the item");
        }
        if (image.length > MAX_IMAGE_BYTES) {
            throw new ValidationException("The picture is too big. Please choose one under 2 MB");
        }
        Validator.validateRequired("Place", place);
        Validator.validateDateNotInFuture(date);
        Validator.validateRequired("Kept at", keptAt);
        validateQuestionsAndAnswers(questions, answers);

        FoundItem item = new FoundItem(name.trim(), category, "",
                place.trim(), date, user.getRegNo(), keptAt.trim(), questions, answers);
        itemDao.insert(item);
        itemDao.saveImage(item.getId(), image);
        return item;
    }

    public byte[] getItemImage(int itemId) throws LostFoundException {
        requireLogin();
        return itemDao.findImage(itemId);
    }
}
