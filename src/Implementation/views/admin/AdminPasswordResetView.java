package Implementation.views.admin;

import Implementation.data.AccountSecurityDAO;
import Implementation.data.AccountType;
import Implementation.data.PasswordUtil;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Admin tool for accounts that can't use self-service recovery (no recovery
 * question set): issues a one-off temporary password the admin hands to the
 * student in person, who should then change it from Account Settings.
 */
public class AdminPasswordResetView {

    private static final double FIELD_WIDTH = 340;

    private final BorderPane root = new BorderPane();
    private final ToggleGroup typeGroup = new ToggleGroup();
    private final TextField numberField = new TextField();
    private final VBox resultBox = new VBox(8);

    public AdminPasswordResetView() {
        root.setTop(Components.header("Reset a Password", "Issue a temporary password to a student or candidate"));

        VBox card = new VBox(12);
        Components.styleFormCard(card);
        card.setPadding(new Insets(28, 36, 28, 36));
        card.setMaxWidth(FIELD_WIDTH + 72);
        card.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Temporary password");
        Components.applyFormCardTitle(title);
        Label subtitle = new Label("Verify the person's identity (student card) before resetting. "
                + "Their old password stops working immediately.");
        Components.applyMuted(subtitle);
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(FIELD_WIDTH);
        HBox heading = new HBox(12, Components.iconBadge("🔑", 46), new VBox(2, title, subtitle));
        heading.setAlignment(Pos.CENTER_LEFT);

        Components.digitsOnly(numberField);
        numberField.setPromptText("e.g. 224012345");
        numberField.setPrefWidth(FIELD_WIDTH);
        numberField.setMaxWidth(FIELD_WIDTH);
        Components.styleInput(numberField);
        numberField.setOnAction(e -> reset());

        var resetButton = Components.primaryButton("GENERATE TEMPORARY PASSWORD");
        resetButton.setMaxWidth(FIELD_WIDTH);
        resetButton.setOnAction(e -> reset());

        resultBox.setManaged(false);
        resultBox.setVisible(false);

        card.getChildren().addAll(heading, Components.divider(),
                label("Account Type"), typeSelector(),
                label("Student Number"), numberField,
                resetButton, resultBox);

        StackPane centerer = new StackPane(card);
        centerer.setPadding(new Insets(36, 16, 24, 16));
        StackPane.setAlignment(card, Pos.TOP_CENTER);
        centerer.setMinHeight(Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(centerer);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        var back = Components.neutralButton("BACK TO DASHBOARD");
        back.setOnAction(e -> Nav.show(new AdminDashboardView().getRoot()));
        HBox bar = new HBox(back);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 28, 0));
        root.setBottom(bar);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.15);
    }

    private HBox typeSelector() {
        HBox row = new HBox(0);
        for (AccountType type : AccountType.values()) {
            ToggleButton button = new ToggleButton(type.displayName());
            button.setUserData(type);
            button.setToggleGroup(typeGroup);
            button.setPrefWidth(FIELD_WIDTH / 2);
            button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            button.setPadding(new Insets(9, 10, 9, 10));
            button.setCursor(javafx.scene.Cursor.HAND);
            button.selectedProperty().addListener((obs, o, selected) -> styleToggle(button, selected));
            styleToggle(button, false);
            row.getChildren().add(button);
        }
        typeGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) {
                old.setSelected(true); // always keep one selected
            }
        });
        typeGroup.getToggles().get(0).setSelected(true);
        return row;
    }

    private void styleToggle(ToggleButton button, boolean selected) {
        boolean first = button.getUserData() == AccountType.values()[0];
        CornerRadii radii = first ? new CornerRadii(8, 0, 0, 8, false) : new CornerRadii(0, 8, 8, 0, false);
        button.setBackground(new Background(new BackgroundFill(selected ? Components.SLATE : Color.WHITE, radii, Insets.EMPTY)));
        button.setTextFill(selected ? Color.WHITE : Components.SLATE);
        button.setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(Components.SLATE_BORDER,
                javafx.scene.layout.BorderStrokeStyle.SOLID, radii, new javafx.scene.layout.BorderWidths(1.5))));
    }

    private void reset() {
        AccountType type = (AccountType) typeGroup.getSelectedToggle().getUserData();
        String number = numberField.getText().trim();
        if (number.isEmpty()) {
            Dialogs.info("Please enter the student number of the account to reset.");
            return;
        }
        AccountSecurityDAO dao = new AccountSecurityDAO(type);
        try {
            if (!dao.exists(number)) {
                Dialogs.info("No " + type.displayName().toLowerCase() + " account exists for " + number + ".");
                return;
            }
            if (!Dialogs.confirm("Reset password?", "Reset the password for " + type.displayName().toLowerCase()
                    + " account " + number + "? Their current password will stop working.")) {
                return;
            }
            String temporary = PasswordUtil.generateTemporary();
            dao.updatePassword(number, temporary);
            showResult(type, number, temporary);
        } catch (SQLException e) {
            Dialogs.error("Could not reset the password: " + e.getMessage());
        }
    }

    private void showResult(AccountType type, String number, String temporary) {
        Label heading = new Label("✔  Password reset for " + type.displayName().toLowerCase() + " " + number);
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        heading.setTextFill(Components.GREEN);

        TextField value = new TextField(temporary);
        value.setEditable(false);
        value.setFont(Font.font("Consolas", FontWeight.BOLD, 20));
        value.setAlignment(Pos.CENTER);
        Components.styleInput(value);
        value.setFont(Font.font("Consolas", FontWeight.BOLD, 20));
        HBox.setHgrow(value, javafx.scene.layout.Priority.ALWAYS);

        var copy = Components.smallButton(Components.infoButton("COPY"));
        copy.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(temporary);
            Clipboard.getSystemClipboard().setContent(content);
            copy.setText("COPIED");
        });
        HBox valueRow = new HBox(8, value, copy);
        valueRow.setAlignment(Pos.CENTER_LEFT);
        valueRow.setMaxWidth(FIELD_WIDTH);

        Label note = new Label("Give this to the account holder privately. Ask them to log in and change it "
                + "under Account Settings, and to add a recovery question.");
        Components.applyMuted(note);
        note.setWrapText(true);
        note.setMaxWidth(FIELD_WIDTH);

        resultBox.getChildren().setAll(heading, valueRow, note);
        resultBox.setPadding(new Insets(14));
        resultBox.setBackground(new Background(new BackgroundFill(Color.web("#EEF6F1"), new CornerRadii(10), Insets.EMPTY)));
        resultBox.setManaged(true);
        resultBox.setVisible(true);
        numberField.clear();
    }

    private Label label(String text) {
        Label label = new Label(text);
        Components.applyFieldLabel(label);
        return label;
    }
}
