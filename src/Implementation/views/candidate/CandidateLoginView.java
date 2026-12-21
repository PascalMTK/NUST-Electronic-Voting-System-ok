package Implementation.views.candidate;

import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.sql.SQLException;
import java.util.Optional;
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

/** Candidate sign-in screen; leads into {@link CandidateProfileView} on success. */
public class CandidateLoginView {

    private static final double FIELD_WIDTH = 320;

    private final BorderPane root = new BorderPane();
    private final TextField studentNumberField = new TextField();
    private final PasswordField passwordField = new PasswordField();

    public CandidateLoginView() {
        Components.digitsOnly(studentNumberField);
        root.setTop(Components.header("Candidate Portal", "Log in to manage your candidate profile"));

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
        return Components.withBackground(root, "/Prototype/backgrounds/candidate-building.png", 0.18);
    }

    private VBox buildCard() {
        VBox card = new VBox(14);
        Components.styleFormCard(card);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28, 40, 22, 40));
        card.setMaxWidth(FIELD_WIDTH + 80);

        StackPane badge = Components.iconBadge("🗳", 64);

        Label title = new Label("Welcome Back, Candidate");
        Components.applyFormCardTitle(title);

        Label subtitle = new Label("Log in to check your approval status, update your bio and manage your photo.");
        Components.applyMuted(subtitle);
        subtitle.setWrapText(true);
        subtitle.setTextAlignment(TextAlignment.CENTER);
        subtitle.setMaxWidth(FIELD_WIDTH);

        VBox fields = new VBox(5,
                sectionLabel("LOGIN DETAILS"),
                fieldLabel("Student Number"), sizedField(studentNumberField, "e.g. 224012345"),
                fieldLabel("Password"), sizedField(passwordField, "Your password"),
                forgotPasswordLink());
        fields.setAlignment(Pos.CENTER);
        passwordField.setOnAction(e -> login());

        HBox buttons = new HBox(14);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(4, 0, 0, 0));
        var backButton = Components.neutralButton("BACK");
        backButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));
        var loginButton = Components.primaryButton("LOG IN");
        loginButton.setOnAction(e -> login());
        buttons.getChildren().addAll(backButton, loginButton);

        card.getChildren().addAll(badge, title, subtitle, divider(), fields, buttons, divider(), buildRegisterPrompt());
        return card;
    }

    private VBox buildRegisterPrompt() {
        Label prompt = new Label("New candidate?");
        Components.applyMuted(prompt);

        Hyperlink registerLink = new Hyperlink("Register here");
        registerLink.setOnAction(e -> Nav.show(new CandidateRegisterView().getRoot()));

        VBox box = new VBox(2, prompt, registerLink);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(9, 20, 9, 20));
        box.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                javafx.scene.paint.Color.web("#F1F3F7"), new javafx.scene.layout.CornerRadii(10), Insets.EMPTY)));
        return box;
    }

    private HBox forgotPasswordLink() {
        Hyperlink forgot = new Hyperlink("Forgot password?");
        forgot.setFont(javafx.scene.text.Font.font("Segoe UI", 12));
        forgot.setOnAction(e -> Nav.show(new Implementation.views.auth.ForgotPasswordView(
                Implementation.data.AccountType.CANDIDATE).getRoot()));
        HBox row = new HBox(forgot);
        row.setAlignment(Pos.CENTER_RIGHT);
        row.setMaxWidth(FIELD_WIDTH);
        return row;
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

    private TextField sizedField(TextField field, String prompt) {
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

    private void login() {
        String studentNumber = studentNumberField.getText().trim();
        String password = passwordField.getText();

        if (studentNumber.isEmpty() || password.isEmpty()) {
            Dialogs.info("Please enter your student number and password.");
            return;
        }

        CandidateDAO candidateDAO = new CandidateDAO();
        try {
            if (!candidateDAO.authenticate(studentNumber, password)) {
                Dialogs.info("Incorrect student number or password.");
                return;
            }
            Optional<Candidate> candidate = candidateDAO.findByStudentNumber(studentNumber);
            if (candidate.isEmpty()) {
                Dialogs.info("Could not find your candidate profile.");
                return;
            }
            if (candidate.get().isRejected()) {
                Dialogs.info("Your candidate application was not approved, so this account is inactive.");
                return;
            }
            Nav.show(new CandidateProfileView(candidate.get()).getRoot());
        } catch (SQLException e) {
            Dialogs.info("Could not reach the database: " + e.getMessage());
        }
    }
}
