package com.example.finialprojectcode;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class firstpageController
    {

    @FXML
    private Button Loginin;

    @FXML
    private Button Signin;

    @FXML
    private ImageView bg;

    @FXML
    private Button exit;

    @FXML
    private ImageView ivcomsatslogo;

    @FXML
    private Label message;

    @FXML
    private AnchorPane pane;

    @FXML
    void onExitClick(ActionEvent event) {
Platform.exit();

    }
        @FXML
        public void initialize() {
            String btnNormal = "-fx-background-color: rgba(255, 255, 255, 0.15); -fx-border-color: white; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-background-radius: 20; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;";
            String btnHover  = "-fx-background-color: white; -fx-border-color: white; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-background-radius: 20; -fx-text-fill: #0F4C5C; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;";

            if (Signin != null) {
                Signin.setStyle(btnNormal);
                Signin.setOnMouseEntered(e -> Signin.setStyle(btnHover));
                Signin.setOnMouseExited(e -> Signin.setStyle(btnNormal));
            }

            if (Loginin != null) {
                Loginin.setStyle(btnNormal);
                Loginin.setOnMouseEntered(e -> Loginin.setStyle(btnHover));
                Loginin.setOnMouseExited(e -> Loginin.setStyle(btnNormal));
            }

            String exitNormal = "-fx-background-color: rgba(239, 68, 68, 0.25); -fx-border-color: #EF4444; -fx-border-radius: 15; -fx-background-radius: 15; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-cursor: hand;";
            String exitHover  = "-fx-background-color: #EF4444; -fx-border-color: #EF4444; -fx-border-radius: 15; -fx-background-radius: 15; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-cursor: hand;";

            if (exit != null) {
                exit.setStyle(exitNormal);
                exit.setOnMouseEntered(e -> exit.setStyle(exitHover));
                exit.setOnMouseExited(e -> exit.setStyle(exitNormal));
            }
        }



        @FXML
    void onSignInClick(ActionEvent event) {
switchevent(event,"Signinpage.fxml");

    }

    @FXML
    void onSignUpClick(ActionEvent event) {
switchevent(event,"SIGNUP.fxml");
    }
    private void switchevent(ActionEvent event, String fxmlPath)
    {try{

        FXMLLoader loader=new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root=loader.load();
        Stage stage=(Stage)((Node)event.getSource()).getScene().getWindow();
      //  bg.fitWidthProperty().bind(pane.widthProperty());
     //   bg.fitHeightProperty().bind(pane.heightProperty());
stage.setScene(new Scene(root));
stage.setMaximized(true);
stage.show();
    }catch (IOException i)
    {i.printStackTrace();

    }
    }

}
