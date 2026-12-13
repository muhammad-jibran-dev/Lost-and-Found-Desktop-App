
package com.example.finialprojectcode;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class SIGNINPAGECONTROLLER {

    @FXML
    private AnchorPane ANCHORPANE;

    @FXML
    private ImageView BGSIGNUP;

    @FXML
    private PasswordField PASSWORD;

    @FXML
    private TextField VISIBLEPASSWORD;

    @FXML
    private TextField REGNO;

    @FXML
    private Button SIGNINBUTTON;
    @FXML
    private Button backbtn ;

    private boolean isPasswordVisible = false;

    @FXML
    public void initialize() {

        BGSIGNUP.fitHeightProperty().bind(ANCHORPANE.heightProperty());
        BGSIGNUP.fitWidthProperty().bind(ANCHORPANE.widthProperty());

        if (VISIBLEPASSWORD != null) {
            VISIBLEPASSWORD.textProperty()
                    .bindBidirectional(PASSWORD.textProperty());
        }

        // 1. SIGNINBUTTON Hover Effect
        String signInNormal = "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
        String signInHover  = "-fx-background-color: #1D4ED8; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(37,99,235,0.5), 10, 0, 0, 2);";

        if (SIGNINBUTTON != null) {
            SIGNINBUTTON.setStyle(signInNormal);
            SIGNINBUTTON.setOnMouseEntered(e -> SIGNINBUTTON.setStyle(signInHover));
            SIGNINBUTTON.setOnMouseExited(e -> SIGNINBUTTON.setStyle(signInNormal));
        }

        // 2. backbtn Hover Effect
        String backNormal = "-fx-background-color: rgba(15, 23, 42, 0.75); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 20; -fx-padding: 8 20 8 20; -fx-cursor: hand;";
        String backHover  = "-fx-background-color: #0F172A; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 20; -fx-padding: 8 20 8 20; -fx-cursor: hand;";

        if (backbtn != null) {
            backbtn.setStyle(backNormal);
            backbtn.setOnMouseEntered(e -> backbtn.setStyle(backHover));
            backbtn.setOnMouseExited(e -> backbtn.setStyle(backNormal));
        }

        SIGNINBUTTON.setOnAction(e -> {

            String regNo = REGNO.getText();
            String password = PASSWORD.getText();

            try {
                AuthService authService = new AuthService();
                User loggedInUser = authService.login(regNo, password);

                showAlert(Alert.AlertType.INFORMATION,
                        "Login Successful",
                        "Welcome, " + loggedInUser.getName() + "!");

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("dashboard.fxml")
                );

                Parent root = loader.load();

                Stage stage = (Stage) ((Node) e.getSource())
                        .getScene().getWindow();

                stage.setScene(new Scene(root));
                stage.setMaximized(true);
                stage.show();

            } catch (LostFoundException ex) {

                showAlert(Alert.AlertType.ERROR,
                        "Login Failed",
                        ex.getMessage());

            } catch (IOException ex) {

                showAlert(Alert.AlertType.ERROR,
                        "Navigation Error",
                        "Could not load Dashboard: " + ex.getMessage());
            }
        });
    }

    void switchpanel() {

    }

    private void showAlert(Alert.AlertType type,
                           String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void onBackClick(javafx.event.ActionEvent event)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("Firstpage.fxml")
        );

        Parent root = loader.load();

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }
}
