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
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class DashboardController {

    private final ItemService itemService = new ItemService();
    private final ClaimService claimService = new ClaimService();
    private final NotificationService notificationService =
            new NotificationService();

    @FXML private Label welcomeLabel;
    @FXML private Button adminButton;
    @FXML private Button claimButton;
    @FXML private Button logoutButton;
    @FXML private Button notificationsButton;
    //@FXML private Button reportLostButton;
    @FXML private Button reportFoundButton;
    @FXML private Button searchButton;

    @FXML private TabPane tabsPane;
    @FXML private Tab notificationsTab;

   /* @FXML private TableView<Item> lostTable;
    @FXML private TableColumn<Item, String> lostNameCol;
    @FXML private TableColumn<Item, String> lostCategoryCol;
    @FXML private TableColumn<Item, String> lostPlaceCol;
    @FXML private TableColumn<Item, String> lostDateCol;
    @FXML private TableColumn<Item, String> lostStatusCol;*/

    @FXML private TableView<Item> foundTable;
    @FXML private TableColumn<Item, String> foundNameCol;
    @FXML private TableColumn<Item, String> foundCategoryCol;
    @FXML private TableColumn<Item, String> foundPlaceCol;
    @FXML private TableColumn<Item, String> foundDateCol;
    @FXML private TableColumn<Item, String> foundStatusCol;

    @FXML private TableView<Item> myPostsTable;
    @FXML private TableColumn<Item, String> postNameCol;
    @FXML private TableColumn<Item, String> postCategoryCol;
    @FXML private TableColumn<Item, String> postDateCol;
    @FXML private TableColumn<Item, String> postStatusCol;

    @FXML private TableView<Claim> myClaimsTable;
    @FXML private TableColumn<Claim, String> claimItemCol;
    @FXML private TableColumn<Claim, String> claimDateCol;
    @FXML private TableColumn<Claim, String> claimStatusCol;

    @FXML private ListView<String> notificationsList;

    @FXML
    public void initialize() {
        User currentUser = Session.getCurrentUser();
        reportFoundButton.setOnAction(event -> {
            System.out.println("Report Found button clicked!");
            MainApp.switchTo("userfoundpage.fxml");
        });

        if (currentUser == null) {
            showError("Session expired. Please log in again.");
            MainApp.switchTo("Firstpage.fxml");
            return;
        }

        welcomeLabel.setText("Welcome, " + currentUser.getName());
        notificationsButton.setOnAction(e -> openNotifications());
        // Admin panel is visible only to the administrator.
        //reportLostButton.setOnAction(event -> openReportLost());
        adminButton.setVisible(currentUser.isAdmin());
        adminButton.setManaged(currentUser.isAdmin());
        adminButton.setOnAction(event -> openAdmin());
        searchButton.setOnAction(event -> openSearch());
        logoutButton.setOnAction(event -> logout());

        claimButton.setOnAction(event -> claimSelectedItem());

        // Saare buttons par smooth hover effects lagane ke liye
        applyHoverEffects();

        configureItemColumns();
        configureClaimColumns();
        notificationsList.setCellFactory(list -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                setText(empty ? null : text);
                setWrapText(true);      // long message goes to the next line
                setPrefWidth(0);        // makes the cell follow the list width
            }
        });

        loadDashboardData();
    }

    private void applyHoverEffects() {
        Button[] sidebarButtons = { reportFoundButton, searchButton, adminButton};
        String normalSidebar = "-fx-text-fill: #1B2A4E; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #EEF2F6; -fx-background-radius: 8; -fx-cursor: hand;";
        String hoverSidebar  = "-fx-text-fill: #FFFFFF; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #2563EB; -fx-background-radius: 8; -fx-cursor: hand;";

        for (Button btn : sidebarButtons) {
            addSimpleHover(btn, normalSidebar, hoverSidebar);
        }

        addSimpleHover(notificationsButton,
                "-fx-text-fill: WHITE; -fx-font-weight: bold; -fx-background-color: #2E4374; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-text-fill: WHITE; -fx-font-weight: bold; -fx-background-color: #3B5998; -fx-background-radius: 6; -fx-cursor: hand;");

        addSimpleHover(logoutButton,
                "-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #C0392B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addSimpleHover(claimButton,
                "-fx-text-fill: WHITE; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #10B981; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-text-fill: WHITE; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-color: #059669; -fx-background-radius: 6; -fx-cursor: hand;");
    }

    private void addSimpleHover(Button btn, String normalStyle, String hoverStyle) {
        if (btn != null) {
            btn.setOnMouseEntered(e -> {
                btn.setStyle(hoverStyle);
                btn.setScaleX(1.03);
                btn.setScaleY(1.03);
            });
            btn.setOnMouseExited(e -> {
                btn.setStyle(normalStyle);
                btn.setScaleX(1.0);
                btn.setScaleY(1.0);
            });
        }
    }

    private void configureItemColumns() {
       /* lostNameCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getName()));
        lostCategoryCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getCategory()));
        lostPlaceCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getLocation()));
        lostDateCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getDate().toString()));
        lostStatusCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getStatus()));*/

        foundNameCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getName()));
        foundCategoryCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getCategory()));
        foundPlaceCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getLocation()));
        foundDateCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getDate().toString()));
        foundStatusCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getStatus()));

        postNameCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getName()));
        postCategoryCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getCategory()));
        postDateCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getDate().toString()));
        postStatusCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getStatus()));
    }

    private void configureClaimColumns() {
        claimItemCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getItemName()));
        claimDateCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getClaimDate().toString()));
        claimStatusCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getStatus()));
    }

    private void loadDashboardData() {
        try {
            ArrayList<Item> lostItems =
                    itemService.getItemsByType("LOST");

            ArrayList<Item> foundItems =
                    itemService.getItemsByType("FOUND");

           // lostTable.getItems().setAll(lostItems);
            foundTable.getItems().setAll(foundItems);

            User user = Session.getCurrentUser();

            ArrayList<Item> myPosts =
                    itemService.getMyPosts(user.getRegNo());

            myPostsTable.getItems().setAll(myPosts);

            if (user.isAdmin()) {
                myClaimsTable.getItems().setAll(
                        claimService.getPendingClaims()
                );
            } else {
                myClaimsTable.getItems().setAll(
                        claimService.getMyClaims(user.getRegNo())
                );
            }

            loadNotifications();

        } catch (LostFoundException e) {
            showError("Could not load dashboard data:\n" + e.getMessage());
        }
    }

    private void loadNotifications() {
        try {
            User user = Session.getCurrentUser();

            ArrayList<Notification> notifications =
                    notificationService.getNotifications(user.getRegNo());

            notificationsList.getItems().clear();

            for (Notification notification : notifications) {
                notificationsList.getItems().add(
                        notification.getDate() + " - "
                                + notification.getMessage()
                );
            }

            if (notifications.isEmpty()) {
                notificationsList.getItems().add(
                        "You have no new notifications."
                );

            }
        } catch (LostFoundException e) {
            showError("Could not load notifications:\n" + e.getMessage());
        }
    }
    @FXML
    private void claimSelectedItem() {
        Item selected = foundTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a found item first.");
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
        Dialog dialog = new Dialog<>();
        dialog.setTitle("Verify Item Ownership");
        dialog.setHeaderText(
                "Answer at least two of the three questions correctly."
        );
        ButtonType submitButton =
                new ButtonType("Submit Claim", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(
                submitButton, ButtonType.CANCEL
        );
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
//dialog.getDialogPane().setContent(grid);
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
                        answer1.getText(),
                        answer2.getText(),
                        answer3.getText()
                });
            }
        });
    }
    private void submitClaim(int itemId, String[] answers) {
        try {
            Claim claim = claimService.submitClaim(itemId, answers);
            if (Claim.STATUS_PENDING.equals(claim.getStatus())) {
                showInfo(
                        "Your answers were accepted.\n"
                                + "Your claim is now PENDING admin approval."
                );
            } else {
                showWarning(
                        "Your answers did not match.\n"
                                + "Your claim has been REJECTED."
                );
            }
            loadDashboardData();
        } catch (LostFoundException e) {
            showError("Claim could not be submitted:\n" + e.getMessage());
        }
    }
    @FXML
    private void openNotifications() {
        loadNotifications();
        tabsPane.getSelectionModel().select(notificationsTab);
    }
// Report Found Item button
/*FXML
    private void openReportFound() {
        System.out.println("REPORT FOUND BUTTON CLICKED");
        MainApp.switchTo("userfoundpage.fxml");
    }*/
    // Report Lost Item button
    @FXML
    private void openReportLost() {
        MainApp.switchTo("lost.fxml");

    }
    @FXML
    private void openSearch() {
        MainApp.switchTo("search.fxml");
    }
    @FXML
    private void openAdmin() {
        if (!Session.isAdmin()) {
            showWarning("Only the administrator can open this page.");
            return;
        }
        MainApp.switchTo("admin-panel.fxml");
    }
    @FXML
    private void logout() {
        new AuthService().logout();
        MainApp.switchTo("Firstpage.fxml");
    }
    private void showInfo(String message) {
        showAlert(Alert.AlertType.INFORMATION, "Information", message);
    }
    private void showWarning(String message) {
        showAlert(Alert.AlertType.WARNING, "Warning", message);
    }
    private void showError(String message) {
        showAlert(Alert.AlertType.ERROR, "Error", message);
    }
    private void showAlert(Alert.AlertType type,
                           String title,
                           String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}