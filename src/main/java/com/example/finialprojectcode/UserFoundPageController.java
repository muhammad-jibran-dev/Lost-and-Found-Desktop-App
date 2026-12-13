package com.example.finialprojectcode;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.time.LocalDate;

public class UserFoundPageController {

    @FXML
    private TextField answer1Field;

    @FXML
    private TextField answer2Field;

    @FXML
    private TextField answer3Field;

    @FXML
    private Button cancelButton;

    @FXML
    private ComboBox<String> categoryBox;

    @FXML
    private DatePicker datePicker;

    @FXML private Button chooseImageButton;
    @FXML private ImageView imagePreview;
    @FXML private Label imageNameLabel;

    private byte[] selectedImage;

    @FXML
    private TextField keptAtField;

    @FXML
    private Label messageLabel;

    @FXML
    private TextField nameField;

    @FXML
    private TextField placeField;

    @FXML
    private TextField question1Field;

    @FXML
    private TextField question2Field;

    @FXML
    private TextField question3Field;

    @FXML
    private Button submitButton;

    // the service does all the rules and saves the item in the database
    private ItemService itemService = new ItemService();

    // JavaFX calls initialize() by itself, one time, after the FXML is loaded
    // and all the controls above are ready. This is the place for setOnAction.
    @FXML
    public void initialize() {

        categoryBox.getItems().clear();

        for (String category : Item.getCategories()) {
            if (category != null && !category.isBlank()) {
                categoryBox.getItems().add(category);
            }
        }

        if (categoryBox.getItems().contains("Other")) {
            categoryBox.setValue("Other");
        } else if (!categoryBox.getItems().isEmpty()) {
            categoryBox.setValue(categoryBox.getItems().get(0));
        }

        datePicker.setValue(LocalDate.now());
        messageLabel.setText("");
        chooseImageButton.setOnAction(event -> handleChooseImage());
        submitButton.setOnAction(event -> handleSubmit());
        cancelButton.setOnAction(event -> handleCancel());

        // Buttons par smooth hover effects lagane ke liye
        applyHoverEffects();
    }

    private void applyHoverEffects() {
        addHoverEffect(chooseImageButton,
                "-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #1D4ED8; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addHoverEffect(submitButton,
                "-fx-background-color: #10B981; -fx-text-fill: #FFFFFF; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #059669; -fx-text-fill: #FFFFFF; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");

        addHoverEffect(cancelButton,
                "-fx-background-color: #64748B; -fx-text-fill: #FFFFFF; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;",
                "-fx-background-color: #475569; -fx-text-fill: #FFFFFF; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
    }

    private void addHoverEffect(Button btn, String normalStyle, String hoverStyle) {
        if (btn != null) {
            btn.setStyle(normalStyle);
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

    private void handleChooseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a picture of the item");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));

        File file = chooser.showOpenDialog(chooseImageButton.getScene().getWindow());
        if (file == null) {
            return;                                   // user closed the window
        }
        if (file.length() > 2 * 1024 * 1024) {
            showMessage("The picture is too big. Please choose one under 2 MB.", true);
            return;
        }
        try {
            selectedImage = Files.readAllBytes(file.toPath());
            imagePreview.setImage(new Image(new ByteArrayInputStream(selectedImage)));
            imageNameLabel.setText(file.getName());
            messageLabel.setText("");
        } catch (IOException e) {
            showMessage("Could not read the picture: " + e.getMessage(), true);
        }
    }

    // Submit button: collects the data and saves the found item.
    private void handleSubmit() {
        String[] questions = {
                question1Field.getText(),
                question2Field.getText(),
                question3Field.getText()
        };
        String[] answers = {
                answer1Field.getText(),
                answer2Field.getText(),
                answer3Field.getText()
        };

        try {
            FoundItem item = itemService.reportFoundWithImage(
                    nameField.getText(),
                    categoryBox.getValue(),
                    selectedImage,
                    placeField.getText(),
                    datePicker.getValue(),
                    keptAtField.getText(),
                    questions,
                    answers
            );
            clearForm();
            showMessage("Found item posted successfully. Item ID: " + item.getId(), false);

        } catch (LostFoundException e) {
            // wrong or empty data, not logged in, or a database problem
            showMessage(e.getMessage(), true);
        }
    }

    // Cancel button: goes back to the previous page.
    private void handleCancel() {
        MainApp.switchTo("dashboard.fxml");
    }

    // shows a red message for an error or a green message for success
    private void showMessage(String text, boolean isError) {
        messageLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        messageLabel.setText(text);
    }

    // empties the form so that another item can be posted
    private void clearForm() {
        nameField.clear();
        categoryBox.setValue(null);
        // descriptionArea.clear();
        selectedImage = null;
        imagePreview.setImage(null);
        imageNameLabel.setText("No image chosen");
        placeField.clear();
        datePicker.setValue(LocalDate.now());
        keptAtField.clear();
        question1Field.clear();
        answer1Field.clear();
        question2Field.clear();
        answer2Field.clear();
        question3Field.clear();
        answer3Field.clear();
    }
}