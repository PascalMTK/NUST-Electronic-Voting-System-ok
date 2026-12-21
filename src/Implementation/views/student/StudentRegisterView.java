package Implementation.views.student;

import Implementation.data.StudentDAO;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/** New student account sign-up screen. */
public class StudentRegisterView {

    private static final double FIELD_WIDTH = 320;

    private final BorderPane root = new BorderPane();
    private final TextField fullNameField = new TextField();
    private final TextField studentNumberField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final PasswordField confirmPasswordField = new PasswordField();
    private final javafx.scene.control.ComboBox<String> questionCombo = new javafx.scene.control.ComboBox<>();
    private final PasswordField answerField = new PasswordField();

    public StudentRegisterView() {
        Components.digitsOnly(studentNumberField);
        root.setTop(Components.header("Student Registration", "Create your account to vote"));

        VBox card = buildCard();
        StackPane centerer = new StackPane(card);
        centerer.setMinHeight(Region.USE_PREF_SIZE);
        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(centerer);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/student-commons.png", 0.18);
    }

    private VBox buildCard() {
        VBox card = new VBox(12);
        Components.styleFormCard(card);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(24, 40, 20, 40));
        card.setMaxWidth(FIELD_WIDTH + 80);

        StackPane badge = Components.iconBadge("🎓", 58);

        Label title = new Label("Create Your Student Account");
        Components.applyFormCardTitle(title);

        Label subtitle = new Label("Register once, then vote in any open election.");
        Components.applyMuted(subtitle);
        subtitle.setWrapText(true);
        subtitle.setTextAlignment(TextAlignment.CENTER);
        subtitle.setMaxWidth(FIELD_WIDTH);

        VBox identitySection = new VBox(4,
                sectionLabel("STUDENT DETAILS"),
                fieldLabel("Full Name"), sizedField(fullNameField, "e.g. Maria Amutenya"),
                fieldLabel("Student Number"), sizedField(studentNumberField, "e.g. 224012345"));
        identitySection.setAlignment(Pos.CENTER);

        VBox securitySection = new VBox(4,
                sectionLabel("SECURITY"),
                fieldLabel("Password"), sizedField(passwordField, "Choose a password"),
                Components.passwordStrengthMeter(passwordField, FIELD_WIDTH),
                fieldLabel("Confirm Password"), sizedField(confirmPasswordField, "Repeat your password"));
        securitySection.setAlignment(Pos.CENTER);

        questionCombo.getItems().setAll(Implementation.data.PasswordUtil.SECURITY_QUESTIONS);
        questionCombo.setPromptText("Choose a recovery question");
        questionCombo.setPrefWidth(FIELD_WIDTH);
        questionCombo.setMaxWidth(FIELD_WIDTH);
        Components.styleInput(questionCombo);
        Label recoveryHint = new Label("Used to reset your password if you forget it. Answers are not case-sensitive.");
        Components.applyMuted(recoveryHint);
        recoveryHint.setWrapText(true);
        recoveryHint.setMaxWidth(FIELD_WIDTH);
        VBox recoverySection = new VBox(4,
                sectionLabel("PASSWORD RECOVERY"), recoveryHint,
                fieldLabel("Recovery Question"), questionCombo,
                fieldLabel("Answer"), sizedField(answerField, "Your answer"));
        recoverySection.setAlignment(Pos.CENTER);
        answerField.setOnAction(e -> submit());

        HBox buttons = new HBox(14);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(4, 0, 0, 0));
        var backButton = Components.neutralButton("BACK");
        backButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));
        var submitButton = Components.primaryButton("CREATE ACCOUNT");
        submitButton.setOnAction(e -> submit());
        buttons.getChildren().addAll(backButton, submitButton);

        card.getChildren().addAll(badge, title, subtitle, divider(), identitySection, divider(),
                securitySection, divider(), recoverySection, buttons, divider(), buildLoginPrompt());
        return card;
    }

    private VBox buildLoginPrompt() {
        Label prompt = new Label("Already registered?");
        Components.applyMuted(prompt);

        Hyperlink loginLink = new Hyperlink("Log in here");
        loginLink.setOnAction(e -> Nav.show(new StudentLoginView().getRoot()));

        VBox box = new VBox(2, prompt, loginLink);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(9, 20, 9, 20));
        box.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                javafx.scene.paint.Color.web("#F1F3F7"), new javafx.scene.layout.CornerRadii(10), Insets.EMPTY)));
        return box;
    }

    private Region divider() {
        return Components.divider();
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        Components.applySectionLabel(label);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    private <T extends javafx.scene.control.TextInputControl> T sizedField(T field, String prompt) {
        field.setPromptText(prompt);
        field.setPrefWidth(FIELD_WIDTH);
        Components.styleInput(field);
        return field;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        Components.applyFieldLabel(label);
        label.setMaxWidth(FIELD_WIDTH);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    private void submit() {
        String fullName = fullNameField.getText().trim();
        String studentNumber = studentNumberField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (fullName.isEmpty() || studentNumber.isEmpty()) {
            Dialogs.info("Please enter your full name and student number.");
            return;
        }
        String[] nameParts = fullName.split("\\s+", 2);
        if (nameParts.length < 2) {
            Dialogs.info("Please enter your full name (first name and last name).");
            return;
        }
        if (password.isEmpty() || confirmPassword.isEmpty()) {
            Dialogs.info("Please choose and confirm a password.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            Dialogs.info("The passwords do not match. Please try again.");
            confirmPasswordField.clear();
            return;
        }

        String passwordProblem = Implementation.data.PasswordUtil.validate(password);
        if (passwordProblem != null) {
            Dialogs.info(passwordProblem);
            return;
        }
        if (questionCombo.getValue() == null || answerField.getText().trim().length() < 2) {
            Dialogs.info("Please choose a recovery question and type an answer (at least 2 characters).");
            return;
        }

        StudentDAO studentDAO = new StudentDAO();
        try {
            if (studentDAO.exists(studentNumber)) {
                Dialogs.info("An account already exists for this student number. Please log in instead.");
                return;
            }
            studentDAO.register(studentNumber, nameParts[0], nameParts[1], password,
                    questionCombo.getValue(), answerField.getText());
        } catch (SQLException e) {
            Dialogs.info("Could not reach the database: " + e.getMessage());
            return;
        }

        Nav.show(new StudentDashboardView(studentNumber).getRoot());
    }
}
