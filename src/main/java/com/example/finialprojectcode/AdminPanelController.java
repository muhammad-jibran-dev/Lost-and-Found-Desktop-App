package com.example.finialprojectcode;

import java.util.ArrayList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

public class AdminPanelController {

    private final ItemService itemService = new ItemService();
    private final ClaimService claimService = new ClaimService();

    //@FXML private Label totalLostLabel;
    @FXML private Label totalFoundLabel;
    @FXML private Label totalReturnedLabel;
    @FXML private Label pendingClaimsLabel;
    @FXML private Label messageLabel;

    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private Button approveButton;
    @FXML private Button rejectButton;
    @FXML private Button markReturnedButton;
    @FXML private Button deleteItemButton;

    @FXML private TextArea claimDetailsArea;

    @FXML private TableView<Claim> pendingClaimsTable;
    @FXML private TableColumn<Claim, String> claimIdCol;
    @FXML private TableColumn<Claim, String> claimItemCol;
    @FXML private TableColumn<Claim, String> claimerCol;
    @FXML private TableColumn<Claim, String> claimDateCol;
    @FXML private TableColumn<Claim, String> claimStatusCol;

    @FXML private TableView<Item> allItemsTable;
    @FXML private TableColumn<Item, String> itemIdCol;
   // @FXML private TableColumn<Item, String> itemTypeCol;
    @FXML private TableColumn<Item, String> itemNameCol;
    @FXML private TableColumn<Item, String> itemCategoryCol;
    @FXML private TableColumn<Item, String> itemPlaceCol;
    @FXML private TableColumn<Item, String> itemDateCol;
    @FXML private TableColumn<Item, String> itemStatusCol;
    @FXML private TableColumn<Item, String> itemPostedByCol;

    @FXML
    public void initialize() {
        // Only the admin may see this page.
        if (!Session.isAdmin()) {
            MainApp.switchTo("dashboard.fxml");
            return;
        }

        configureColumns();

        backButton.setOnAction(e -> MainApp.switchTo("dashboard.fxml"));
        refreshButton.setOnAction(e -> loadData());
        approveButton.setOnAction(e -> handleApprove());
        rejectButton.setOnAction(e -> handleReject());
        markReturnedButton.setOnAction(e -> handleMarkReturned());
        deleteItemButton.setOnAction(e -> handleDelete());

        // Saare buttons par smooth hover effects lagane ke liye
        applyHoverEffects();

        // When a claim row is selected, show its questions and answers.
        pendingClaimsTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldClaim, newClaim) -> showClaimDetails(newClaim));

        claimDetailsArea.setEditable(false);
        messageLabel.setText("");
        loadData();
    }

    private void applyHoverEffects() {
        addHoverEffect(backButton,
                "-fx-background-color: #334155; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #475569; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addHoverEffect(approveButton,
                "-fx-background-color: #059669; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #047857; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addHoverEffect(rejectButton,
                "-fx-background-color: #E74C3C; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #C0392B; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addHoverEffect(refreshButton,
                "-fx-background-color: #64748B; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #475569; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addHoverEffect(markReturnedButton,
                "-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #1D4ED8; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addHoverEffect(deleteItemButton,
                "-fx-background-color: #E74C3C; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #C0392B; -fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
    }

    private void addHoverEffect(Button btn, String normalStyle, String hoverStyle) {
        if (btn != null) {
            btn.setStyle(normalStyle);
            btn.setOnMouseEntered(e -> {
                btn.setStyle(hoverStyle);
                btn.setScaleX(1.04);
                btn.setScaleY(1.04);
            });
            btn.setOnMouseExited(e -> {
                btn.setStyle(normalStyle);
                btn.setScaleX(1.0);
                btn.setScaleY(1.0);
            });
        }
    }

    private void configureColumns() {
        claimIdCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(String.valueOf(d.getValue().getId())));
        claimItemCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getItemName()));
        claimerCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getClaimerRegNo()));
        claimDateCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getClaimDate().toString()));
        claimStatusCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getStatus()));

        itemIdCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(String.valueOf(d.getValue().getId())));
        /*itemTypeCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getType()));*/
        itemNameCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getName()));
        itemCategoryCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getCategory()));
        itemPlaceCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getLocation()));
        itemDateCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getDate().toString()));
        itemStatusCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getStatus()));
        itemPostedByCol.setCellValueFactory(d ->
                new ReadOnlyStringWrapper(d.getValue().getPostedBy()));
    }

    // Loads statistics, pending claims and all items from the database.
    private void loadData() {
        try {
            Statistics stats = itemService.getStatistics();
            //totalLostLabel.setText(String.valueOf(stats.getTotalLost()));
            totalFoundLabel.setText(String.valueOf(stats.getTotalFound()));
            totalReturnedLabel.setText(String.valueOf(stats.getTotalReturned()));

            ArrayList<Claim> pending = claimService.getPendingClaims();
            pendingClaimsTable.getItems().setAll(pending);
            pendingClaimsLabel.setText(String.valueOf(pending.size()));

            allItemsTable.getItems().setAll(itemService.getAllItems());
            claimDetailsArea.clear();

        } catch (LostFoundException e) {
            showMessage("Could not load data: " + e.getMessage(), true);
        }
    }

    // Shows the 3 questions of the item and the 3 answers given by the claimer.
    private void showClaimDetails(Claim claim) {
        if (claim == null) {
            claimDetailsArea.clear();
            return;
        }
        try {
            Item item = itemService.getItemById(claim.getItemId());
            StringBuilder text = new StringBuilder();
            text.append("Item: ").append(claim.getItemName()).append("\n");
            text.append("Claimed by: ").append(claim.getClaimerRegNo()).append("\n\n");

            if (item instanceof FoundItem) {
                String[] questions = ((FoundItem) item).getQuestions();
                String[] given = claim.getAnswersGiven();
                for (int i = 0; i < questions.length; i++) {
                    text.append("Q").append(i + 1).append(": ")
                            .append(questions[i]).append("\n");
                    text.append("Answer: ")
                            .append(given[i] == null ? "" : given[i]).append("\n\n");
                }
            }
            claimDetailsArea.setText(text.toString());

        } catch (LostFoundException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void handleApprove() {
        Claim selected = pendingClaimsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a claim first.", true);
            return;
        }
        if (!confirm("Approve this claim? The item will be marked RETURNED.")) {
            return;
        }
        try {
            claimService.approveClaim(selected.getId());
            showMessage("Claim approved. Item marked as RETURNED.", false);
            loadData();
        } catch (LostFoundException e) {
            showMessage(e.getMessage(), true);
        }
    }
    private void handleReject() {
        Claim selected = pendingClaimsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a claim first.", true);
            return;
        }
        if (!confirm("Reject this claim? The item will be available again.")) {
            return;
        }
        try {
            claimService.rejectClaim(selected.getId());
            showMessage("Claim rejected. Item is FOUND again.", false);
            loadData();
        } catch (LostFoundException e) {
            showMessage(e.getMessage(), true);
        }
    }
    private void handleMarkReturned() {
        Item selected = allItemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select an item first.", true);
            return;
        }
        try {
            itemService.markReturned(selected.getId());
            showMessage("Item marked as RETURNED.", false);
            loadData();
        } catch (LostFoundException e) {
            showMessage(e.getMessage(), true);
        }
    }
    private void handleDelete() {
        Item selected = allItemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select an item first.", true);
            return;
        }
        if (!confirm("Delete " + selected.getName() + " permanently?")) {
            return;
        }
        try {
            itemService.deleteItem(selected.getId());
            showMessage("Item deleted.", false);
            loadData();
        } catch (LostFoundException e) {
            showMessage(e.getMessage(), true);
        }
    }
    private boolean confirm(String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text,
                ButtonType.YES, ButtonType.NO);
        alert.setTitle("Please confirm");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
    private void showMessage(String text, boolean isError) {
        messageLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        messageLabel.setText(text);
    }
}