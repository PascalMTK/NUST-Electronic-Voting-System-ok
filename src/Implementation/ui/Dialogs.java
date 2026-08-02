package Implementation.ui;

import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Themed replacement for the plain, OS-default javafx.scene.control.Alert
 * popups, so message boxes match the rest of the app's navy/gold look
 * instead of the stock Windows dialog chrome. Styled entirely in Java —
 * no stylesheet involved.
 */
public final class Dialogs {

    private Dialogs() {
    }

    public static void info(String message) {
        show("Notice", message, ButtonType.OK);
    }

    public static void error(String message) {
        show("Something went wrong", message, ButtonType.OK);
    }

    public static boolean confirm(String title, String message) {
        Alert alert = build(title, message, ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }

    private static void show(String title, String message, ButtonType... buttons) {
        build(title, message, buttons).showAndWait();
    }

    private static Alert build(String title, String message, ButtonType... buttons) {
        Alert alert = new Alert(AlertType.NONE, message, buttons);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setGraphic(null);

        DialogPane pane = alert.getDialogPane();
        pane.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));
        pane.setStyle("-fx-font-family: 'Segoe UI';");

        // The header/content labels only exist once the skin is realized.
        pane.applyCss();
        pane.layout();

        Node headerPanel = pane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #283B62; -fx-padding: 18 24 18 24;");
            Node headerLabel = headerPanel.lookup(".label");
            if (headerLabel instanceof Label label) {
                label.setTextFill(Color.WHITE);
                label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
                label.setWrapText(true);
            }
        }

        Node contentLabel = pane.lookup(".content.label");
        if (contentLabel instanceof Label label) {
            label.setFont(Font.font("Segoe UI", 13));
            label.setTextFill(Components.TEXT_DARK);
            label.setPadding(new Insets(18, 24, 6, 24));
        }

        for (ButtonType buttonType : buttons) {
            Node node = pane.lookupButton(buttonType);
            if (!(node instanceof Button button)) {
                continue;
            }
            boolean primary = buttonType == ButtonType.OK || buttonType == ButtonType.YES;
            button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            button.setPadding(new Insets(8, 20, 8, 20));
            if (primary) {
                button.setBackground(new Background(new BackgroundFill(Components.GOLD, new CornerRadii(6), Insets.EMPTY)));
                button.setTextFill(Components.NAVY_DARK);
            } else {
                button.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(6), Insets.EMPTY)));
                button.setTextFill(Components.SLATE);
            }
        }

        return alert;
    }
}
