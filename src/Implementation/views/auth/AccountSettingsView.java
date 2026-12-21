package Implementation.views.auth;

import Implementation.data.AccountSecurityDAO;
import Implementation.data.AccountType;
import Implementation.data.PasswordUtil;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import java.sql.SQLException;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Account security for a logged-in student or candidate: change the
 * password, and set or update the recovery question used by
 * {@link ForgotPasswordView}. Both actions require the current password.
 */
public class AccountSettingsView {

    private static final double FIELD_WIDTH = 300;

    private final AccountType type;
    private final String studentNumber;
    private final Runnable onBack;
    private final AccountSecurityDAO dao;
    private final BorderPane root = new BorderPane();
    private final Label recoveryStatus = new Label();

    public AccountSettingsView(AccountType type, String studentNumber, Runnable onBack) {
        this.type = type;
        this.studentNumber = studentNumber;
        this.onBack = onBack;
        this.dao = new AccountSecurityDAO(type);

        root.setTop(Components.header("Account Settings", type.displayName() + " " + studentNumber));

        FlowPane grid = new FlowPane(28, 28, buildPasswordCard(), buildRecoveryCard());
        grid.setAlignment(Pos.TOP_CENTER);
        grid.setPadding(new Insets(36, 24, 24, 24));
        grid.setMinHeight(Region.USE_PREF_SIZE);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        var back = Components.neutralButton("BACK");
        back.setOnAction(e -> onBack.run());
        HBox bar = new HBox(back);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 28, 0));
        root.setBottom(bar);

        refreshRecoveryStatus();
    }

    public Parent getRoot() {
        String bg = type == AccountType.STUDENT
                ? "/Prototype/backgrounds/student-commons.png"
                : "/Prototype/backgrounds/candidate-building.png";
        return Components.withBackground(root, bg, 0.16);
    }

    private VBox buildPasswordCard() {
        PasswordField current = field(new PasswordField(), "Current password");
        PasswordField fresh = field(new PasswordField(), "New password");
        PasswordField confirm = field(new PasswordField(), "Repeat new password");

        var save = Components.primaryButton("UPDATE PASSWORD");
        save.setOnAction(e -> {
            String problem = PasswordUtil.validate(fresh.getText());
            if (current.getText().isEmpty()) {
                Dialogs.info("Please enter your current password.");
            } else if (problem != null) {
                Dialogs.info(problem);
            } else if (!fresh.getText().equals(confirm.getText())) {
                Dialogs.info("The new passwords do not match.");
                confirm.clear();
            } else if (fresh.getText().equals(current.getText())) {
                Dialogs.info("Your new password must be different from your current one.");
            } else {
                try {
                    if (!dao.verifyPassword(studentNumber, current.getText())) {
                        Dialogs.info("Your current password is incorrect.");
                        current.clear();
                        return;
                    }
                    dao.updatePassword(studentNumber, fresh.getText());
                    current.clear();
                    fresh.clear();
                    confirm.clear();
                    Dialogs.info("Your password has been updated.");
                } catch (SQLException ex) {
                    Dialogs.error("Could not update your password: " + ex.getMessage());
                }
            }
        });

        return card("🔒", "Change Password", "Use a strong password you don't use anywhere else.",
                label("Current Password"), current,
                label("New Password"), fresh,
                Components.passwordStrengthMeter(fresh, FIELD_WIDTH),
                label("Confirm New Password"), confirm,
                save);
    }

    private VBox buildRecoveryCard() {
        ComboBox<String> question = new ComboBox<>();
        question.getItems().setAll(PasswordUtil.SECURITY_QUESTIONS);
        question.setPromptText("Choose a question");
        question.setPrefWidth(FIELD_WIDTH);
        question.setMaxWidth(FIELD_WIDTH);
        Components.styleInput(question);
        try {
            dao.findSecurityQuestion(studentNumber).ifPresent(q -> {
                if (!question.getItems().contains(q)) {
                    question.getItems().add(q);
                }
                question.setValue(q);
            });
        } catch (SQLException ignored) {
            // Status label below reports the problem.
        }

        PasswordField answer = field(new PasswordField(), "Your answer");
        PasswordField password = field(new PasswordField(), "Current password");

        var save = Components.successButton("SAVE RECOVERY QUESTION");
        save.setOnAction(e -> {
            if (question.getValue() == null) {
                Dialogs.info("Please choose a recovery question.");
            } else if (answer.getText().trim().length() < 2) {
                Dialogs.info("Please type an answer you'll remember (at least 2 characters).");
            } else if (password.getText().isEmpty()) {
                Dialogs.info("Please confirm with your current password.");
            } else {
                try {
                    if (!dao.verifyPassword(studentNumber, password.getText())) {
                        Dialogs.info("Your current password is incorrect.");
                        password.clear();
                        return;
                    }
                    dao.setSecurityQuestion(studentNumber, question.getValue(), answer.getText());
                    answer.clear();
                    password.clear();
                    refreshRecoveryStatus();
                    Dialogs.info("Your recovery question has been saved. You can now reset your password yourself "
                            + "with \"Forgot password?\" on the login screen.");
                } catch (SQLException ex) {
                    Dialogs.error("Could not save your recovery question: " + ex.getMessage());
                }
            }
        });

        recoveryStatus.setWrapText(true);
        recoveryStatus.setMaxWidth(FIELD_WIDTH);

        return card("🛡", "Password Recovery", "Used to reset your password if you ever forget it.",
                recoveryStatus,
                label("Recovery Question"), question,
                label("Answer"), answer,
                label("Confirm With Current Password"), password,
                save);
    }

    private void refreshRecoveryStatus() {
        Optional<String> q;
        try {
            q = dao.findSecurityQuestion(studentNumber);
        } catch (SQLException e) {
            q = Optional.empty();
        }
        if (q.isPresent()) {
            recoveryStatus.setText("✔ Recovery question is set");
            recoveryStatus.setTextFill(Components.GREEN);
        } else {
            recoveryStatus.setText("⚠ No recovery question yet: set one so you can reset a forgotten password.");
            recoveryStatus.setTextFill(Components.GOLD_DARK);
        }
        recoveryStatus.setFont(javafx.scene.text.Font.font("Segoe UI", javafx.scene.text.FontWeight.BOLD, 12));
    }

    private VBox card(String glyph, String titleText, String subtitleText, javafx.scene.Node... content) {
        Label title = new Label(titleText);
        Components.applyFormCardTitle(title);
        Label subtitle = new Label(subtitleText);
        Components.applyMuted(subtitle);
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(FIELD_WIDTH);

        HBox heading = new HBox(12, Components.iconBadge(glyph, 44), new VBox(2, title, subtitle));
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(8);
        card.getChildren().addAll(heading, Components.divider());
        card.getChildren().addAll(content);
        Components.styleFormCard(card);
        card.setPadding(new Insets(24, 28, 26, 28));
        card.setPrefWidth(FIELD_WIDTH + 56);
        card.setMaxWidth(FIELD_WIDTH + 56);
        for (javafx.scene.Node node : content) {
            if (node instanceof javafx.scene.control.Button) {
                VBox.setMargin(node, new Insets(10, 0, 0, 0));
            }
        }
        return card;
    }

    private Label label(String text) {
        Label label = new Label(text);
        Components.applyFieldLabel(label);
        return label;
    }

    private <T extends javafx.scene.control.TextInputControl> T field(T field, String prompt) {
        field.setPromptText(prompt);
        field.setPrefWidth(FIELD_WIDTH);
        field.setMaxWidth(FIELD_WIDTH);
        Components.styleInput(field);
        return field;
    }
}
