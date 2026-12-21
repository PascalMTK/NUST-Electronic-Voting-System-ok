package Implementation.views.auth;

import Implementation.data.AccountSecurityDAO;
import Implementation.data.AccountType;
import Implementation.data.PasswordUtil;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import Implementation.views.candidate.CandidateLoginView;
import Implementation.views.student.StudentLoginView;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Three-step password recovery for students and candidates:
 * 1. identify the account by student number,
 * 2. answer the recovery question chosen at registration,
 * 3. choose a new password.
 * Too many wrong answers lock recovery for that account for a while.
 */
public class ForgotPasswordView {

    private static final double FIELD_WIDTH = 320;
    private static final int MAX_ATTEMPTS = 3;
    private static final Duration LOCKOUT = Duration.ofMinutes(10);

    /** Wrong-answer tracking per account, kept for the lifetime of the app. */
    private static final Map<String, Integer> FAILED_ATTEMPTS = new HashMap<>();
    private static final Map<String, Instant> LOCKED_UNTIL = new HashMap<>();

    private final AccountType type;
    private final AccountSecurityDAO dao;
    private final BorderPane root = new BorderPane();
    private final VBox card = new VBox(14);
    private final HBox stepper = new HBox(8);
    private final VBox body = new VBox(12);

    private String studentNumber;

    public ForgotPasswordView(AccountType type) {
        this.type = type;
        this.dao = new AccountSecurityDAO(type);

        root.setTop(Components.header("Reset Your Password", type.displayName() + " account recovery"));

        Components.styleFormCard(card);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(28, 40, 26, 40));
        card.setMaxWidth(FIELD_WIDTH + 80);
        stepper.setAlignment(Pos.CENTER);
        body.setAlignment(Pos.CENTER);
        card.getChildren().addAll(Components.iconBadge("🔑", 60), stepper, Components.divider(), body);

        StackPane centerer = new StackPane(card);
        centerer.setPadding(new Insets(30, 16, 30, 16));
        centerer.setMinHeight(Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(centerer);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        showIdentifyStep();
    }

    public Parent getRoot() {
        String bg = type == AccountType.STUDENT
                ? "/Prototype/backgrounds/student-commons.png"
                : "/Prototype/backgrounds/candidate-building.png";
        return Components.withBackground(root, bg, 0.16);
    }

    // ----- Step 1: who are you? -------------------------------------------

    private void showIdentifyStep() {
        setStep(1);
        TextField numberField = new TextField();
        Components.digitsOnly(numberField);
        sized(numberField, "e.g. 224012345");

        Runnable next = () -> identify(numberField.getText().trim());
        numberField.setOnAction(e -> next.run());

        body.getChildren().setAll(
                title("Forgot your password?"),
                subtitle("Enter the student number you use to log in. We'll ask your recovery question next."),
                fieldLabel("Student Number"), numberField,
                buttons(backToLoginButton("BACK TO LOGIN"), primary("CONTINUE", next)));
        numberField.requestFocus();
    }

    private void identify(String number) {
        if (number.isEmpty()) {
            Dialogs.info("Please enter your student number.");
            return;
        }
        if (isLocked(number)) {
            return;
        }
        try {
            if (!dao.exists(number)) {
                Dialogs.info("We couldn't find a " + type.displayName().toLowerCase()
                        + " account with that student number.");
                return;
            }
            Optional<String> question = dao.findSecurityQuestion(number);
            if (question.isEmpty()) {
                showNoQuestionStep();
                return;
            }
            studentNumber = number;
            showAnswerStep(question.get());
        } catch (SQLException e) {
            Dialogs.error("Could not reach the database: " + e.getMessage());
        }
    }

    private void showNoQuestionStep() {
        setStep(2);
        body.getChildren().setAll(
                title("No recovery question on file"),
                subtitle("This account was created before password recovery was available, so it has no "
                        + "recovery question. Please visit the election office: an administrator can issue you "
                        + "a temporary password. After logging in, set a recovery question from your account "
                        + "settings so you can reset it yourself next time."),
                buttons(backToLoginButton("BACK TO LOGIN")));
    }

    // ----- Step 2: answer the recovery question ----------------------------

    private void showAnswerStep(String question) {
        setStep(2);
        Label questionLabel = new Label(question);
        questionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        questionLabel.setTextFill(Components.SLATE);
        questionLabel.setWrapText(true);
        questionLabel.setTextAlignment(TextAlignment.CENTER);
        questionLabel.setMaxWidth(FIELD_WIDTH);
        questionLabel.setPadding(new Insets(10, 14, 10, 14));
        questionLabel.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                Color.web("#F1F3F7"), new javafx.scene.layout.CornerRadii(8), Insets.EMPTY)));

        PasswordField answerField = new PasswordField();
        sized(answerField, "Your answer (not case-sensitive)");

        Runnable next = () -> checkAnswer(answerField);
        answerField.setOnAction(e -> next.run());

        body.getChildren().setAll(
                title("Answer your recovery question"),
                subtitle("Account " + studentNumber),
                questionLabel,
                fieldLabel("Answer"), answerField,
                buttons(neutral("BACK", this::showIdentifyStep), primary("VERIFY", next)));
        answerField.requestFocus();
    }

    private void checkAnswer(PasswordField answerField) {
        String answer = answerField.getText();
        if (answer.isBlank()) {
            Dialogs.info("Please type your answer.");
            return;
        }
        if (isLocked(studentNumber)) {
            Nav.show(loginView());
            return;
        }
        try {
            if (dao.verifySecurityAnswer(studentNumber, answer)) {
                FAILED_ATTEMPTS.remove(key(studentNumber));
                showNewPasswordStep();
                return;
            }
        } catch (SQLException e) {
            Dialogs.error("Could not reach the database: " + e.getMessage());
            return;
        }

        int failures = FAILED_ATTEMPTS.merge(key(studentNumber), 1, Integer::sum);
        answerField.clear();
        if (failures >= MAX_ATTEMPTS) {
            LOCKED_UNTIL.put(key(studentNumber), Instant.now().plus(LOCKOUT));
            FAILED_ATTEMPTS.remove(key(studentNumber));
            Dialogs.info("Too many incorrect answers. Password recovery for this account is locked for "
                    + LOCKOUT.toMinutes() + " minutes.");
            Nav.show(loginView());
        } else {
            int left = MAX_ATTEMPTS - failures;
            Dialogs.info("That answer is incorrect. You have " + left + " attempt" + (left == 1 ? "" : "s") + " left.");
        }
    }

    // ----- Step 3: choose a new password -----------------------------------

    private void showNewPasswordStep() {
        setStep(3);
        PasswordField newField = new PasswordField();
        PasswordField confirmField = new PasswordField();
        sized(newField, "New password");
        sized(confirmField, "Repeat new password");

        Runnable save = () -> savePassword(newField.getText(), confirmField);
        confirmField.setOnAction(e -> save.run());

        body.getChildren().setAll(
                title("Choose a new password"),
                subtitle("Pick something you haven't used here before."),
                fieldLabel("New Password"), newField,
                Components.passwordStrengthMeter(newField, FIELD_WIDTH),
                fieldLabel("Confirm New Password"), confirmField,
                buttons(primary("RESET PASSWORD", save)));
        newField.requestFocus();
    }

    private void savePassword(String password, PasswordField confirmField) {
        String problem = PasswordUtil.validate(password);
        if (problem != null) {
            Dialogs.info(problem);
            return;
        }
        if (!password.equals(confirmField.getText())) {
            Dialogs.info("The passwords do not match. Please try again.");
            confirmField.clear();
            return;
        }
        try {
            dao.updatePassword(studentNumber, password);
        } catch (SQLException e) {
            Dialogs.error("Could not save your new password: " + e.getMessage());
            return;
        }
        showDoneStep();
    }

    private void showDoneStep() {
        setStep(4);
        Label check = new Label("✔");
        check.setFont(Font.font(48));
        check.setTextFill(Components.GREEN);
        body.getChildren().setAll(
                check,
                title("Password updated"),
                subtitle("Your password has been reset. You can now log in with your new password."),
                buttons(backToLoginButton("GO TO LOGIN")));
    }

    // ----- Lockout ------------------------------------------------------------

    private String key(String number) {
        return type.name() + ":" + number;
    }

    private boolean isLocked(String number) {
        Instant until = LOCKED_UNTIL.get(key(number));
        if (until == null) {
            return false;
        }
        if (Instant.now().isAfter(until)) {
            LOCKED_UNTIL.remove(key(number));
            return false;
        }
        long minutes = Math.max(1, Duration.between(Instant.now(), until).toMinutes() + 1);
        Dialogs.info("Password recovery for this account is temporarily locked after too many incorrect "
                + "answers. Please try again in about " + minutes + " minute" + (minutes == 1 ? "" : "s") + ".");
        return true;
    }

    // ----- Building blocks ---------------------------------------------------

    /** Renders "1 Account — 2 Verify — 3 New password", highlighting the current step. */
    private void setStep(int current) {
        stepper.getChildren().clear();
        String[] names = {"Account", "Verify", "New password"};
        for (int i = 0; i < names.length; i++) {
            int number = i + 1;
            boolean done = number < current;
            boolean active = number == current;
            Circle dot = new Circle(12, done ? Components.GREEN : active ? Components.GOLD : Components.CARD_BORDER);
            Label digit = new Label(done ? "✔" : String.valueOf(number));
            digit.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            digit.setTextFill(done || active ? Color.WHITE : Components.TEXT_MUTED);
            StackPane bubble = new StackPane(dot, digit);

            Label name = new Label(names[i]);
            name.setFont(Font.font("Segoe UI", active ? FontWeight.BOLD : FontWeight.NORMAL, 11));
            name.setTextFill(active ? Components.SLATE : Components.TEXT_MUTED);

            VBox step = new VBox(3, bubble, name);
            step.setAlignment(Pos.CENTER);
            stepper.getChildren().add(step);

            if (i < names.length - 1) {
                Region line = new Region();
                line.setPrefSize(28, 2);
                line.setMaxHeight(2);
                line.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                        done ? Components.GREEN : Components.CARD_BORDER, null, Insets.EMPTY)));
                HBox.setMargin(line, new Insets(0, 0, 14, 0));
                stepper.getChildren().add(line);
            }
        }
        stepper.setAlignment(Pos.CENTER);
    }

    private Parent loginView() {
        return type == AccountType.STUDENT ? new StudentLoginView().getRoot() : new CandidateLoginView().getRoot();
    }

    private Node backToLoginButton(String text) {
        return neutral(text, () -> Nav.show(loginView()));
    }

    private Node primary(String text, Runnable action) {
        var button = Components.primaryButton(text);
        button.setOnAction(e -> action.run());
        return button;
    }

    private Node neutral(String text, Runnable action) {
        var button = Components.neutralButton(text);
        button.setOnAction(e -> action.run());
        return button;
    }

    private HBox buttons(Node... nodes) {
        HBox bar = new HBox(14, nodes);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(8, 0, 0, 0));
        return bar;
    }

    private Label title(String text) {
        Label label = new Label(text);
        Components.applyFormCardTitle(label);
        label.setWrapText(true);
        label.setTextAlignment(TextAlignment.CENTER);
        return label;
    }

    private Label subtitle(String text) {
        Label label = new Label(text);
        Components.applyMuted(label);
        label.setWrapText(true);
        label.setTextAlignment(TextAlignment.CENTER);
        label.setMaxWidth(FIELD_WIDTH);
        return label;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        Components.applyFieldLabel(label);
        label.setMaxWidth(FIELD_WIDTH);
        return label;
    }

    private void sized(javafx.scene.control.TextInputControl field, String prompt) {
        field.setPromptText(prompt);
        field.setPrefWidth(FIELD_WIDTH);
        field.setMaxWidth(FIELD_WIDTH);
        Components.styleInput(field);
    }
}
