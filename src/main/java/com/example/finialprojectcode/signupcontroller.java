package com.example.finialprojectcode;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLOutput;

public class signupcontroller {
    @FXML
    private Button backbtn;
    @FXML
    private ImageView bgimage;

    @FXML
    private Button signupbtn;

    @FXML
    private TextField tfname;

    @FXML
    private PasswordField tfpassword;

    @FXML
    private TextField tfphone;

    @FXML
    private TextField tfreg;

    @FXML
    private Label welcomelabel;
    @FXML
    private AnchorPane pane;
    @FXML
    public void initialize() {
        // Background image ko screen ke saath fit karna
        if (bgimage != null && pane != null) {
            bgimage.fitWidthProperty().bind(pane.widthProperty());
            bgimage.fitHeightProperty().bind(pane.heightProperty());
        }

        // 1. SIGN UP Button Hover Effect (Blue + Darker Blue Hover)
        String signUpNormal = "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
        String signUpHover  = "-fx-background-color: #1D4ED8; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(37,99,235,0.5), 10, 0, 0, 2);";

        if (signupbtn != null) {
            signupbtn.setStyle(signUpNormal);
            signupbtn.setOnMouseEntered(e -> signupbtn.setStyle(signUpHover));
            signupbtn.setOnMouseExited(e -> signupbtn.setStyle(signUpNormal));
        }

        // 2. Back Button Hover Effect (Dark Glass + Solid Dark Slate Hover)
        String backNormal = "-fx-background-color: rgba(15, 23, 42, 0.75); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 20; -fx-padding: 8 20 8 20; -fx-cursor: hand;";
        String backHover  = "-fx-background-color: #0F172A; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 20; -fx-padding: 8 20 8 20; -fx-cursor: hand;";

        if (backbtn != null) {
            backbtn.setStyle(backNormal);
            backbtn.setOnMouseEntered(e -> backbtn.setStyle(backHover));
            backbtn.setOnMouseExited(e -> backbtn.setStyle(backNormal));
        }
    }

    @FXML
    void Onsignupclick(ActionEvent event) throws LostFoundException {
try{
    bgimage.fitWidthProperty().bind(pane.widthProperty());
    bgimage.fitHeightProperty().bind(pane.heightProperty());
    /*FXMLLoader loader=new FXMLLoader(getClass().getResource("SIGNUP.fxml"));
    Parent parent=loader.load();
    Scene scene=new Scene(parent);

    Stage stage=new Stage();
stage.setScene(scene);
stage.sh*/
    String name=tfname.getText();
    String password=tfpassword.getText();
    String phone=tfphone.getText();
    String regno=tfreg.getText();
    AuthService authService=new AuthService();
    authService.register(name,regno,phone,password);
    showAlertmessage(Alert.AlertType.INFORMATION, "Success", "Account registered successfully!\nLogin please");
}catch (LostFoundException e)
{
e.printStackTrace();
showAlertmessage(Alert.AlertType.ERROR,"Failed",e.getMessage());
}
catch (Exception i)
{
    showAlertmessage(Alert.AlertType.ERROR,"SYSTEM ERROR",i.getMessage());
}
}
    private void showAlertmessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
   public void Onbackbtnclick(ActionEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader( getClass().getResource("Firstpage.fxml"   ) );
        javafx.scene.Parent root = loader.load();
        javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.setScene(new javafx.scene.Scene(root));
        stage.setMaximized(true);
        stage.show();
    }}
