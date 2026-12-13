package com.example.finialprojectcode;

import java.util.Set;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MainApp extends Application {

    // Size in which the first page, sign in page and sign up page were designed.
    private static final double DESIGN_WIDTH = 1280;
    private static final double DESIGN_HEIGHT = 720;

    // These pages use fixed positions (layoutX / layoutY), so they are scaled
    // to the window. All other pages stretch with the window by themselves.
    private static final Set<String> FIXED_SIZE_PAGES =
            Set.of("Firstpage.fxml", "Signinpage.fxml", "SIGNUP.fxml");

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {

        primaryStage = stage;

        try {
            // Connect to database and create tables.
            DatabaseManager.initialize();

            // Apply 30-day rule.
            new ItemService().expireOldItems();

            stage.setTitle("Campus Lost & Found");
            stage.setMinWidth(900);
            stage.setMinHeight(600);

            // Give the window the size of the screen by hand. A window with a
            // size set by hand is not resized again when the page changes.
            Rectangle2D screen = screenBounds();
            stage.setX(screen.getMinX());
            stage.setY(screen.getMinY());
            stage.setWidth(screen.getWidth());
            stage.setHeight(screen.getHeight());
            stage.getIcons().add(new javafx.scene.image.Image(
                    getClass().getResourceAsStream("/images/autorlogo.jpeg")
            ));

            // The application always starts from the first page.
            switchTo("Firstpage.fxml");

            stage.setMaximized(true);
            stage.show();

        } catch (Exception e) {
            showError("Application Error", e.getMessage());
        }
    }

    // The only method used to change a page. Every controller calls this one,
    // so every page opens in the same window and fits the screen.
    public static void switchTo(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource(fxmlFile)
            );

            if (loader.getLocation() == null) {
                throw new Exception("FXML file not found: " + fxmlFile);
            }

            Parent page = loader.load();

            Parent root;
            if (FIXED_SIZE_PAGES.contains(fxmlFile)) {
                root = scaleToFit(page);
            } else {
                root = stretchToFit(page);
            }

            if (primaryStage.getScene() == null) {
                primaryStage.setScene(new Scene(root, DESIGN_WIDTH, DESIGN_HEIGHT));
            } else {
                // only the page is replaced, so the window keeps its size
                primaryStage.getScene().setRoot(root);
            }

            // make sure the window still covers the whole screen after the change
            // (runLater twice, so it runs after JavaFX has finished its own resizing)
            Platform.runLater(() -> Platform.runLater(MainApp::fillScreen));

        } catch (Exception e) {
            showError("Page Loading Error", e.getMessage());
            e.printStackTrace();
        }
    }

    // Keeps the window as big as the screen. Sometimes the window becomes
    // smaller after a dialog or a page change, so this puts it back.
    private static void fillScreen() {
        Rectangle2D screen = screenBounds();

        if (coversScreen(screen)) {
            return;
        }

        primaryStage.setMaximized(false);
        primaryStage.setMaximized(true);

        if (!coversScreen(screen)) {
            // last option: set the size by hand
            primaryStage.setMaximized(false);
            primaryStage.setX(screen.getMinX());
            primaryStage.setY(screen.getMinY());
            primaryStage.setWidth(screen.getWidth());
            primaryStage.setHeight(screen.getHeight());
        }
    }

    private static Rectangle2D screenBounds() {
        return Screen.getPrimary().getVisualBounds();
    }

    private static boolean coversScreen(Rectangle2D screen) {
        return primaryStage.getWidth() >= screen.getWidth() - 2
                && primaryStage.getHeight() >= screen.getHeight() - 2;
    }

    // Lets a normal page (BorderPane) grow to the full size of the window.
    private static Parent stretchToFit(Parent page) {
        if (page instanceof Region) {
            Region region = (Region) page;
            Rectangle2D screen = screenBounds();
            region.setMinSize(0, 0);
            // the page asks for the size of the screen, not for its own small size
            region.setPrefSize(screen.getWidth(), screen.getHeight());
            region.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        }
        return page;
    }

    // Keeps a fixed-size page in the middle of the window and makes it
    // bigger or smaller (same ratio) so that all of it is always visible.
    private static Parent scaleToFit(Parent page) {
        Region content = (Region) page;
        content.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        content.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        content.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);

        StackPane holder = new StackPane(new Group(content));
        Rectangle2D screen = screenBounds();
        holder.setMinSize(0, 0);
        holder.setPrefSize(screen.getWidth(), screen.getHeight());
        holder.setStyle("-fx-background-color: #0F172A;");

        DoubleBinding scale = Bindings.createDoubleBinding(
                () -> Math.max(0.1, Math.min(
                        holder.getWidth() / DESIGN_WIDTH,
                        holder.getHeight() / DESIGN_HEIGHT)),
                holder.widthProperty(), holder.heightProperty());

        content.scaleXProperty().bind(scale);
        content.scaleYProperty().bind(scale);

        return holder;
    }

    private static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}