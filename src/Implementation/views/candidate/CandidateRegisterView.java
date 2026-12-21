package Implementation.views.candidate;

import Implementation.data.CandidateDAO;
import Implementation.data.Election;
import Implementation.data.ElectionDAO;
import Implementation.data.PhotoStorage;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.io.File;
import java.sql.SQLException;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/** Candidate application form: personal, campaign and login details for a chosen election. */
public class CandidateRegisterView {

    private static final double FIELD_WIDTH = 320;

    private final BorderPane root = new BorderPane();
    private final Components.PhotoView photoPreview = new Components.PhotoView(140);
    private final TextField studentNumberField = new TextField();
    private final TextField fullNameField = new TextField();
    private final TextField positionField = new TextField();
    private final TextField courseField = new TextField();
    private final TextField yearField = new TextField();
    private final TextField sloganField = new TextField();
    private final TextArea bioArea = new TextArea();
    private final PasswordField passwordField = new PasswordField();
    private final PasswordField confirmPasswordField = new PasswordField();
    private final javafx.scene.control.ComboBox<String> questionCombo = new javafx.scene.control.ComboBox<>();
    private final PasswordField answerField = new PasswordField();
    private final ComboBox<Election> electionCombo = new ComboBox<>();
    private File selectedPhoto;

    public CandidateRegisterView() {
        Components.digitsOnly(studentNumberField);
        root.setTop(Components.header("Candidate Registration", "Run for office and submit your details for admin approval"));

        VBox card = buildCard();
        javafx.scene.layout.StackPane centerer = new javafx.scene.layout.StackPane(card);
        // Without this, ScrollPane.fitToHeight can shrink the wrapper below its
        // natural content height (its min-height is smaller than its pref-height),
        // which makes the StackPane center-clip the card and hide its top and
        // bottom instead of scrolling to reveal them.
        centerer.setMinHeight(Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(centerer);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        scroll.setVvalue(0);
        root.setCenter(scroll);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/candidate-building.png", 0.15);
    }

    private VBox buildCard() {
        VBox card = new VBox(18);
        Components.styleFormCard(card);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30, 40, 30, 40));
        card.setMaxWidth(600);
        VBox.setMargin(card, new Insets(30, 0, 30, 0));

        Label title = new Label("Candidate Application");
        Components.applyFormCardTitle(title);

        Label subtitle = new Label("Fill in your details below and add a photo so voters recognize you on the ballot.");
        Components.applyMuted(subtitle);
        subtitle.setWrapText(true);
        subtitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // 1. Photo — the first thing voters will see on your card.
        VBox photoSection = new VBox(10, sectionLabel("PROFILE PHOTO"), buildPhotoPicker());
        photoSection.setAlignment(Pos.CENTER);

        // 2. Who you are.
        electionCombo.setPrefWidth(FIELD_WIDTH);
        electionCombo.setPromptText("Select an election");
        Components.styleInput(electionCombo);
        loadElections();
        VBox identitySection = new VBox(6,
                sectionLabel("CANDIDATE DETAILS"),
                fieldLabel("Full Name"), sizedField(fullNameField, "e.g. Maria Amutenya"),
                fieldLabel("Student Number"), sizedField(studentNumberField, "e.g. 224012345"),
                fieldLabel("Election / Vote Type"), electionCombo);
        identitySection.setAlignment(Pos.CENTER);

        // 3. What you're campaigning on. A FlowPane (not a GridPane) so the two
        // columns stack vertically instead of overflowing on a phone-width window.
        javafx.scene.layout.FlowPane campaignGrid = new javafx.scene.layout.FlowPane(24, 10);
        campaignGrid.setAlignment(Pos.CENTER);
        VBox campaignLeft = new VBox(6,
                fieldLabel("Position / Portfolio"), sizedField(positionField, "e.g. President"),
                fieldLabel("Course / Faculty"), sizedField(courseField, "e.g. BEng Computer Science"));
        campaignLeft.setAlignment(Pos.CENTER);
        VBox campaignRight = new VBox(6,
                fieldLabel("Year of Study"), sizedField(yearField, "e.g. 3rd Year"),
                fieldLabel("Campaign Slogan"), sizedField(sloganField, "A short pitch to voters"));
        campaignRight.setAlignment(Pos.CENTER);
        campaignGrid.getChildren().addAll(campaignLeft, campaignRight);

        bioArea.setPromptText("Tell voters about yourself...");
        bioArea.setWrapText(true);
        bioArea.setPrefRowCount(4);
        bioArea.setPrefWidth(FIELD_WIDTH * 2 + 24);
        Components.styleInput(bioArea);
        VBox campaignSection = new VBox(6, sectionLabel("CAMPAIGN DETAILS"), campaignGrid,
                fieldLabel("Biography"), bioArea);
        campaignSection.setAlignment(Pos.CENTER);

        // 4. Login credentials — last, like any normal registration form.
        VBox securitySection = new VBox(6,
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
        VBox recoverySection = new VBox(6,
                sectionLabel("PASSWORD RECOVERY"), recoveryHint,
                fieldLabel("Recovery Question"), questionCombo,
                fieldLabel("Answer"), sizedField(answerField, "Your answer"));
        recoverySection.setAlignment(Pos.CENTER);

        HBox buttons = new HBox(14);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(6, 0, 0, 0));
        var backButton = Components.neutralButton("BACK");
        backButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));
        var submitButton = Components.primaryButton("SUBMIT APPLICATION");
        submitButton.setOnAction(e -> submit());
        buttons.getChildren().addAll(backButton, submitButton);

        card.getChildren().addAll(title, subtitle, divider(), photoSection, divider(),
                identitySection, divider(), campaignSection, divider(), securitySection, divider(), recoverySection, buttons);
        return card;
    }

    private VBox buildPhotoPicker() {
        photoPreview.update(null, "");
        photoPreview.makeEditable(this::choosePhoto);

        Label hint = new Label("Click the photo to upload");
        Components.applyMuted(hint);

        VBox picker = new VBox(8, photoPreview, hint);
        picker.setAlignment(Pos.CENTER);
        return picker;
    }

    private void loadElections() {
        List<Election> elections;
        try {
            elections = new ElectionDAO().listActive();
        } catch (SQLException e) {
            Dialogs.info("Could not load elections: " + e.getMessage());
            elections = List.of();
        }
        electionCombo.getItems().setAll(elections);
        if (elections.size() == 1) {
            electionCombo.getSelectionModel().selectFirst();
        }
    }

    private void choosePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose your candidate photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image files", "*.jpg", "*.jpeg", "*.png", "*.gif"));
        File file = chooser.showOpenDialog(root.getScene().getWindow());
        if (file != null) {
            selectedPhoto = file;
            photoPreview.update(file.getAbsolutePath(), fullNameField.getText());
        }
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
        String studentNumber = studentNumberField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String position = positionField.getText().trim();
        String course = courseField.getText().trim();
        String year = yearField.getText().trim();
        String slogan = sloganField.getText().trim();
        String bio = bioArea.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        Election election = electionCombo.getValue();

        if (studentNumber.isEmpty() || fullName.isEmpty()) {
            Dialogs.info("Please enter your student number and full name.");
            return;
        }
        if (election == null) {
            Dialogs.info("Please select which election you're registering for.");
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

        CandidateDAO candidateDAO = new CandidateDAO();
        try {
            if (candidateDAO.exists(studentNumber)) {
                Dialogs.info("A candidate application already exists for this student number.");
                return;
            }
            String photoPath = selectedPhoto != null ? PhotoStorage.saveCandidatePhoto(selectedPhoto) : null;
            candidateDAO.register(studentNumber, password, fullName, position, course, year, slogan, bio, photoPath,
                    election.getId(), questionCombo.getValue(), answerField.getText());
        } catch (SQLException | java.io.IOException e) {
            Dialogs.info("Could not submit your application: " + e.getMessage());
            return;
        }

        Dialogs.info("Your candidate application has been submitted!\nAn admin will review it before you appear on the voting dashboard.");
        Nav.show(new HomeView().getRoot());
    }
}
