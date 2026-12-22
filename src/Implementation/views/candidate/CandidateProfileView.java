package Implementation.views.candidate;

import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
import Implementation.data.PhotoStorage;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.io.File;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/** Lets a logged-in candidate edit their campaign profile and photo. */
public class CandidateProfileView {

    private static final double FIELD_WIDTH = 320;

    private Candidate candidate;
    private final BorderPane root = new BorderPane();
    private final Components.PhotoView photo = new Components.PhotoView(150);
    private final TextField positionField = new TextField();
    private final TextField courseField = new TextField();
    private final TextField yearField = new TextField();
    private final TextField sloganField = new TextField();
    private final TextArea bioArea = new TextArea();
    private String pendingPhotoPath;

    public CandidateProfileView(Candidate candidate) {
        this.candidate = candidate;
        this.pendingPhotoPath = candidate.getPhotoPath();

        root.setTop(Components.header("My Candidate Profile", "Keep your details and photo up to date"));

        VBox card = buildCard();
        StackPane holder = new StackPane(card);
        holder.setPadding(new Insets(24));
        ScrollPane scroll = new ScrollPane(holder);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/candidate-building.png", 0.15);
    }

    private VBox buildCard() {
        VBox card = new VBox(16);
        Components.styleFormCard(card);
        card.setPadding(new Insets(30, 40, 30, 40));
        card.setMaxWidth(640);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setAlignment(Pos.TOP_CENTER);

        photo.update(candidate.getPhotoPath(), candidate.getName());
        photo.makeEditable(this::choosePhoto);
        Label photoHint = new Label("Click the photo to change it");
        Components.applyMuted(photoHint);

        Label name = new Label(candidate.getName());
        Components.applyFormCardTitle(name);

        Label statusBadge = new Label(statusText(candidate));
        statusBadge.setStyle(statusStyle(candidate));

        VBox identityBlock = new VBox(8, photo, photoHint, name, statusBadge);
        identityBlock.setAlignment(Pos.CENTER);

        VBox fields = new VBox(6,
                fieldLabel("Position / Portfolio"), sizedField(positionField, candidate.getPosition()),
                fieldLabel("Course / Faculty"), sizedField(courseField, candidate.getCourse()),
                fieldLabel("Year of Study"), sizedField(yearField, candidate.getYearOfStudy()),
                fieldLabel("Campaign Slogan"), sizedField(sloganField, candidate.getSlogan()));
        fields.setAlignment(Pos.CENTER);

        VBox bioBlock = new VBox(6);
        bioArea.setText(candidate.getBio());
        bioArea.setWrapText(true);
        bioArea.setPrefRowCount(4);
        bioArea.setPrefWidth(FIELD_WIDTH);
        Components.styleInput(bioArea);
        bioBlock.setAlignment(Pos.CENTER);
        bioBlock.getChildren().addAll(fieldLabel("Biography"), bioArea);

        HBox buttons = new HBox(14);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(6, 0, 0, 0));
        var homeButton = Components.neutralButton("LOG OUT");
        homeButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));
        var saveButton = Components.primaryButton("SAVE CHANGES");
        saveButton.setOnAction(e -> save());
        var settingsButton = Components.neutralButton("ACCOUNT SETTINGS");
        settingsButton.setOnAction(e -> Nav.show(new Implementation.views.auth.AccountSettingsView(
                Implementation.data.AccountType.CANDIDATE, candidate.getStudentNumber(),
                () -> Nav.show(new CandidateProfileView(candidate).getRoot())).getRoot()));
        buttons.getChildren().addAll(homeButton, settingsButton, saveButton);
        buttons.getChildren().forEach(b -> ((Region) b).setMinWidth(Region.USE_PREF_SIZE));

        card.getChildren().addAll(identityBlock, divider(), fields, bioBlock, buttons);
        return card;
    }

    private String statusText(Candidate c) {
        if (c.isApproved()) {
            return "✔ Approved, visible to voters";
        }
        if (c.isPending()) {
            return "⏳ Pending admin approval";
        }
        return "✖ Application not approved";
    }

    private String statusStyle(Candidate c) {
        String color = c.isApproved() ? "#438264" : c.isPending() ? "#B38735" : "#B65A63";
        return "-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;";
    }

    private Region divider() {
        return Components.divider();
    }

    private TextField sizedField(TextField field, String initialValue) {
        field.setText(initialValue == null ? "" : initialValue);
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

    private void choosePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose your profile photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image files", "*.jpg", "*.jpeg", "*.png", "*.gif"));
        File file = chooser.showOpenDialog(root.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            pendingPhotoPath = PhotoStorage.saveCandidatePhoto(file);
            photo.update(pendingPhotoPath, candidate.getName());
        } catch (Exception e) {
            Dialogs.info("Could not save that photo: " + e.getMessage());
        }
    }

    private void save() {
        try {
            new CandidateDAO().updateProfile(
                    candidate.getId(),
                    bioArea.getText().trim(),
                    positionField.getText().trim(),
                    courseField.getText().trim(),
                    yearField.getText().trim(),
                    sloganField.getText().trim(),
                    pendingPhotoPath);
        } catch (Exception e) {
            Dialogs.info("Could not save your profile: " + e.getMessage());
            return;
        }
        Dialogs.info("Your profile has been updated.");
    }
}
