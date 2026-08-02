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

/** Student sign-in screen; routes into the voting flow via {@link ElectionChooserView#enterVoting}. */
public class StudentLoginView {

    private static final double FIELD_WIDTH = 320;

    private final BorderPane root = new BorderPane();
    private final TextField studentNumberField = new TextField();
    private final PasswordField passwordField = new PasswordField();

    public StudentLoginView() {
        Components.digitsOnly(studentNumberField);
        root.setTop(Components.header("Student Portal", "Log in to cast your vote"));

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
        VBox card = new VBox(14);
        Components.styleFormCard(card);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28, 40, 22, 40));
        card.setMaxWidth(FIELD_WIDTH + 80);

        StackPane badge = Components.iconBadge("🎓", 64);

        Label title = new Label("Welcome Back, Student");
        Components.applyFormCardTitle(title);

        Label subtitle = new Label("Log in with your student number and password to vote.");
        Components.applyMuted(subtitle);
        subtitle.setWrapText(true);
        subtitle.setTextAlignment(TextAlignment.CENTER);
        subtitle.setMaxWidth(FIELD_WIDTH);

        VBox fields = new VBox(5,
                sectionLabel("LOGIN DETAILS"),
                fieldLabel("Student Number"), sizedField(studentNumberField, "e.g. 224012345"),
                fieldLabel("Password"), sizedField(passwordField, "Your password"));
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
        Label prompt = new Label("New student?");
        Components.applyMuted(prompt);

        Hyperlink registerLink = new Hyperlink("Register here");
        registerLink.setOnAction(e -> Nav.show(new StudentRegisterView().getRoot()));

        VBox box = new VBox(2, prompt, registerLink);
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

    private void login() {
        String studentNumber = studentNumberField.getText().trim();
        String password = passwordField.getText();

        if (studentNumber.isEmpty() || password.isEmpty()) {
            Dialogs.info("Please enter your student number and password.");
            return;
        }

        StudentDAO studentDAO = new StudentDAO();
        try {
            if (!studentDAO.exists(studentNumber)) {
                Dialogs.info("No account found for this student number. Please register first.");
                return;
            }
            if (!studentDAO.authenticate(studentNumber, password)) {
                Dialogs.info("Incorrect password for this student number.");
                return;
            }
        } catch (SQLException e) {
            Dialogs.info("Could not reach the database: " + e.getMessage());
            return;
        }

        ElectionChooserView.enterVoting(studentNumber);
    }
}
