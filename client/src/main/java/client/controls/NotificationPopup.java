package client.controls;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

public class NotificationPopup {

    /**
     * Displays a popup notification with a message and a specific type. The notification
     * appears in the bottom-right of the screen with a slide-in/out animation.
     *
     * @param message the content to be displayed in the notification
     * @param type the type of notification, which determines the background color.
     * Accepted values are:
     * - "info" for informational messages (blue background)
     * - "error" for error messages (red background)
     * - "warning" for warning messages (orange background)
     * Any other value defaults to a gray background.
     */
    public static void showNotification(String message, String type) {
        Platform.runLater(() -> {
            VBox root = createStyledRoot(message, type);
            Popup popup = setupPopup(root);
            displayPopup(popup, root);
        });
    }

    private static VBox createStyledRoot(String message, String type) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(10));
        root.setSpacing(10);
        root.setOpacity(0);

        Text text = new Text(message);
        text.setFont(Font.font("Arial", 14));
        text.setFill(Color.WHITE);
        text.setWrappingWidth(200);
        root.getChildren().add(text);

        root.setStyle(getStyleByType(type));
        return root;
    }

    private static String getStyleByType(String type) {
        return switch (type.toLowerCase()) {
            case "info" -> "-fx-background-color: #2196F3;" +
                    "-fx-background-radius: 10; -fx-padding: 10;";
            case "error" -> "-fx-background-color: #f44336;" +
                    "-fx-background-radius: 10; -fx-padding: 10;";
            case "warning" -> "-fx-background-color: #FF9800;" +
                    "-fx-background-radius: 10; -fx-padding: 10;";
            default -> "-fx-background-color: #333;" +
                    "-fx-background-radius: 10; -fx-padding: 10;";
        };
    }

    private static Popup setupPopup(VBox root) {
        Popup popup = new Popup();
        popup.getContent().add(root);
        popup.setAutoHide(true);
        return popup;
    }

    private static void displayPopup(Popup popup, VBox root) {
        Stage primaryStage = (Stage) Stage.getWindows().filtered(Window::isShowing).getFirst();
        Scene primaryScene = primaryStage.getScene();

        popup.setX(primaryStage.getX() + primaryScene.getWidth() - 225);
        popup.setY(primaryStage.getY() + primaryScene.getHeight() - 25);
        popup.show(primaryStage);

        runAnimations(root, popup);
    }

    private static void runAnimations(VBox root, Popup popup) {
        Timeline fadeIn = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(root.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(0.5), new KeyValue(root.opacityProperty(), 1))
        );
        fadeIn.play();

        Timeline fadeOut = new Timeline(
                new KeyFrame(Duration.seconds(3), new KeyValue(root.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(3.5), new KeyValue(root.opacityProperty(), 0))
        );
        fadeOut.setOnFinished(event -> popup.hide());
        fadeOut.play();
    }
}