package Implementation.views.admin;
import Implementation.data.AdminDAO;
import Implementation.views.HomeView;
import Implementation.ui.Components;
import Implementation.ui.Nav;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import Implementation.ui.Dialogs;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Admin sign-in screen; leads into {@link AdminDashboardView} on success. */
public class AdminLoginView {

    private final BorderPane root = new BorderPane();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final PasswordField passwordField = new PasswordField();

    public AdminLoginView() {
        root.setTop(Components.header("Administrator Portal", "Secure access for election officials"));
        VBox form = buildForm();
        javafx.scene.layout.StackPane centerer = new javafx.scene.layout.StackPane(form);
        centerer.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(centerer);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.20);
    }

    private VBox buildForm() {
        VBox form = new VBox(11);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(24, 38, 20, 38));
        form.setBackground(new Background(new BackgroundFill(
                Color.WHITE, new CornerRadii(16), Insets.EMPTY)));
        form.setBorder(new Border(new BorderStroke(
                Color.web("#DDE1E8"), BorderStrokeStyle.SOLID,
                new CornerRadii(16), BorderStroke.THIN)));
        form.setEffect(new DropShadow(28, 0, 10, Color.rgb(40, 59, 98, 0.13)));
        form.setMaxWidth(430);
        form.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

        firstNameField.setPromptText("Enter your first name");
        lastNameField.setPromptText("Enter your last name");
        passwordField.setPromptText("Enter your password");
        passwordField.setOnAction(e -> login());
        configureField(firstNameField);
        configureField(lastNameField);
        configureField(passwordField);

        Label title = new Label("Welcome back");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 25));
        title.setTextFill(Color.web("#344B75"));

        Label subtitle = new Label("Sign in to manage candidates, oversee the election and view results.");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setTextFill(Color.web("#697386"));
        subtitle.setPadding(new Insets(0, 12, 4, 12));
        subtitle.setWrapText(true);
        subtitle.setTextAlignment(TextAlignment.CENTER);

        VBox fields = new VBox(6,
                fieldLabel("First Name"), firstNameField,
                fieldLabel("Last Name"), lastNameField,
                fieldLabel("Password"), passwordField);
        fields.setAlignment(Pos.CENTER_LEFT);
        fields.setMaxWidth(Double.MAX_VALUE);

        form.getChildren().addAll(
                Components.iconBadge("🔒", 62), title, subtitle, fields, buildButtonBar());
        return form;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        label.setTextFill(Color.web("#303541"));
        return label;
    }

    private void configureField(TextField field) {
        field.setPrefHeight(38);
        Components.styleInput(field);
    }

    private HBox buildButtonBar() {
        HBox bar = new HBox(16);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(8, 0, 0, 0));

        Button backButton = Components.neutralButton("BACK");
        backButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));

        Button submitButton = Components.primaryButton("SIGN IN SECURELY");
        submitButton.setDefaultButton(true);
        submitButton.setOnAction(e -> login());

        bar.getChildren().addAll(backButton, submitButton);
        return bar;
    }

    private void login() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String password = passwordField.getText();

        if (firstName.isEmpty() || lastName.isEmpty() || password.isEmpty()) {
            alert("Please enter your first name, last name and password.");
            if (firstName.isEmpty()) {
                firstNameField.requestFocus();
            } else if (lastName.isEmpty()) {
                lastNameField.requestFocus();
            } else {
                passwordField.requestFocus();
            }
            return;
        }

        try {
            if (!new AdminDAO().authenticate(firstName, lastName, password)) {
                alert("The administrator details you entered are incorrect.");
                passwordField.clear();
                passwordField.requestFocus();
                return;
            }
        } catch (SQLException e) {
            alert("Could not reach the database: " + e.getMessage());
            return;
        }

        Nav.show(new AdminDashboardView().getRoot());
    }

    private void alert(String message) {
        Dialogs.info(message);
    }
}
