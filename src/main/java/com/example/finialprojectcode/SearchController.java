package com.example.finialprojectcode;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class SearchController {

    private final ItemService itemService = new ItemService();
    private final ClaimService claimService = new ClaimService();

    // all items are loaded once; typing only filters this list in memory
    private ArrayList<Item> allItems = new ArrayList<>();

    @FXML private TextField searchField;
    @FXML private Label resultCountLabel;
    @FXML private Button backButton;
    @FXML private Button claimButton;

    @FXML private TableView<Item> resultsTable;
    @FXML private TableColumn<Item, String> nameCol;
    @FXML private TableColumn<Item, String> categoryCol;
    @FXML private TableColumn<Item, String> placeCol;
    @FXML private TableColumn<Item, String> dateCol;
    @FXML private TableColumn<Item, String> statusCol;

    @FXML
    public void initialize() {
        configureColumns();

        backButton.setOnAction(event -> MainApp.switchTo("dashboard.fxml"));
        claimButton.setOnAction(event -> claimSelectedItem());

        String normalStyle = "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18; -fx-background-radius: 6; -fx-cursor: hand;";
        String hoverStyle  = "-fx-background-color: #1D4ED8; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18; -fx-background-radius: 6; -fx-cursor: hand;";
        backButton.setStyle(normalStyle);
        backButton.setOnMouseEntered(e -> backButton.setStyle(hoverStyle));
        backButton.setOnMouseExited(e -> backButton.setStyle(normalStyle));

        String claimNormal = "-fx-text-fill: WHITE; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #10B981; -fx-background-radius: 6; -fx-cursor: hand;";
        String claimHover  = "-fx-text-fill: WHITE; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #059669; -fx-background-radius: 6; -fx-cursor: hand;";
        claimButton.setStyle(claimNormal);
        claimButton.setOnMouseEntered(e -> claimButton.setStyle(claimHover));
        claimButton.setOnMouseExited(e -> claimButton.setStyle(claimNormal));

        // runs every time the user types or deletes a letter
        searchField.textProperty().addListener(
                (observable, oldText, newText) -> filterItems(newText));

        loadItems();
    }

    private void configureColumns() {
        nameCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getName()));
        categoryCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getCategory()));
        placeCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getLocation()));
        dateCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getDate().toString()));
        statusCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getStatus()));
    }

    // loads all items from the database once, then applies the current search text
    private void loadItems() {
        try {
            allItems = itemService.getAllItems();
        } catch (LostFoundException e) {
            showError("Could not load items:\n" + e.getMessage());
        }
        filterItems(searchField.getText());
    }

    private void filterItems(String text) {
        String query = (text == null) ? "" : text.trim().toLowerCase();

        ArrayList<Item> result = new ArrayList<>();
        for (Item item : allItems) {
            if (query.isEmpty() || matches(item, query)) {
                result.add(item);
            }
        }
        resultsTable.getItems().setAll(result);
        resultCountLabel.setText("Results: " + result.size());
    }

    // Every word typed by the user must match some word of the item.
    private boolean matches(Item item, String query) {
        String[] itemWords = (item.getName() + " " + item.getCategory()
                + " " + item.getLocation()).toLowerCase().split("\\s+");

        for (String typed : query.split("\\s+")) {
            boolean found = false;
            for (String word : itemWords) {
                if (word.contains(typed)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    // ---------------- CLAIM ----------------

    private void claimSelectedItem() {
        Item selected = resultsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showWarning("Please select an item first.");
            return;
        }
        if (!(selected instanceof FoundItem)) {
            showWarning("Selected item is not a found item.");
            return;
        }

        FoundItem foundItem = (FoundItem) selected;

        if (!foundItem.canBeClaimed()) {
            showWarning("This item is not currently available for claiming.");
            return;
        }
        if (foundItem.getPostedBy().equalsIgnoreCase(
                Session.getCurrentUser().getRegNo())) {
            showWarning("You cannot claim your own posted item.");
            return;
        }

        String[] questions = foundItem.getQuestions();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Verify Item Ownership");
        dialog.setHeaderText("Answer at least two of the three questions correctly.");

        ButtonType submitButton =
                new ButtonType("Submit Claim", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(submitButton, ButtonType.CANCEL);

        TextField answer1 = new TextField();
        TextField answer2 = new TextField();
        TextField answer3 = new TextField();
        answer1.setPromptText("Your answer");
        answer2.setPromptText("Your answer");
        answer3.setPromptText("Your answer");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.addRow(0, new Label(questions[0]), answer1);
        grid.addRow(1, new Label(questions[1]), answer2);
        grid.addRow(2, new Label(questions[2]), answer3);

        VBox content = new VBox(12);
        try {
            byte[] bytes = itemService.getItemImage(foundItem.getId());
            if (bytes != null) {
                ImageView view = new ImageView(new Image(new ByteArrayInputStream(bytes)));
                view.setFitWidth(250);
                view.setPreserveRatio(true);
                content.getChildren().add(view);
            }
        } catch (LostFoundException e) {
            // show the questions even if the picture cannot be loaded
        }
        content.getChildren().add(grid);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(520);

        dialog.showAndWait().ifPresent(result -> {
            if (result == submitButton) {
                submitClaim(foundItem.getId(), new String[]{
                        answer1.getText(), answer2.getText(), answer3.getText()
                });
            }
        });
    }

    private void submitClaim(int itemId, String[] answers) {
        try {
            Claim claim = claimService.submitClaim(itemId, answers);
            if (Claim.STATUS_PENDING.equals(claim.getStatus())) {
                showInfo("Your answers were accepted.\n"
                        + "Your claim is now PENDING admin approval.");
            } else {
                showWarning("Your answers did not match.\n"
                        + "Your claim has been REJECTED.");
            }
            loadItems();      // refresh the table so the new status is shown
        } catch (LostFoundException e) {
            showError("Claim could not be submitted:\n" + e.getMessage());
        }
    }

    // ---------------- ALERTS ----------------

    private void showInfo(String message) {
        showAlert(Alert.AlertType.INFORMATION, "Information", message);
    }

    private void showWarning(String message) {
        showAlert(Alert.AlertType.WARNING, "Warning", message);
    }

    private void showError(String message) {
        showAlert(Alert.AlertType.ERROR, "Error", message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}