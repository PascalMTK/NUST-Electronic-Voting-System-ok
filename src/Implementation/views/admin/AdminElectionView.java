package Implementation.views.admin;

import Implementation.data.Election;
import Implementation.data.ElectionDAO;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import java.sql.SQLException;
import java.util.List;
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
import javafx.scene.layout.VBox;

/**
 * Lets an admin create new election / vote types (e.g. "SRC Election",
 * "Class Representative") and open or close existing ones.
 */
public class AdminElectionView {

    private static final double FIELD_WIDTH = 420;

    private final BorderPane root = new BorderPane();
    private final TextField nameField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final VBox electionList = new VBox(14);

    public AdminElectionView() {
        root.setTop(Components.header("Manage Elections", "Create SRC, Class Representative or any other vote type"));

        VBox content = new VBox(24, buildCreateForm(), buildListSection());
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setMinHeight(Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        root.setBottom(buildButtonBar());
        loadElections();
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.15);
    }

    private VBox buildCreateForm() {
        VBox form = new VBox(10);
        Components.styleFormCard(form);
        form.setPadding(new Insets(24));
        form.setMaxWidth(FIELD_WIDTH + 60);

        Label title = new Label("Create New Election");
        Components.applyFormCardTitle(title);

        nameField.setPromptText("e.g. SRC Election, Class Representative, Sports Council...");
        nameField.setPrefWidth(FIELD_WIDTH);
        Components.styleInput(nameField);

        descriptionArea.setPromptText("Describe this vote type (optional)");
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setPrefWidth(FIELD_WIDTH);
        Components.styleInput(descriptionArea);

        var createButton = Components.primaryButton("CREATE ELECTION");
        createButton.setOnAction(e -> createElection());

        form.getChildren().addAll(title,
                fieldLabel("Election / Vote Type Name"), nameField,
                fieldLabel("Description"), descriptionArea,
                createButton);
        return form;
    }

    private VBox buildListSection() {
        VBox section = new VBox(14);
        Label title = new Label("Existing Elections");
        Components.applyFormCardTitle(title);
        section.getChildren().addAll(title, electionList);
        return section;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        Components.applyFieldLabel(label);
        return label;
    }

    private void loadElections() {
        electionList.getChildren().clear();

        List<Election> elections;
        try {
            elections = new ElectionDAO().listAll();
        } catch (SQLException e) {
            Dialogs.info("Could not load elections: " + e.getMessage());
            elections = List.of();
        }

        if (elections.isEmpty()) {
            Label empty = new Label("No elections created yet.");
            Components.applyMuted(empty);
            electionList.getChildren().add(empty);
        }

        for (Election election : elections) {
            electionList.getChildren().add(electionRow(election));
        }
    }

    private HBox electionRow(Election election) {
        HBox row = new HBox(16);
        Components.styleFormCard(row);
        row.setPadding(new Insets(16, 20, 16, 20));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        VBox info = new VBox(4);
        Label name = new Label(election.getName());
        Components.applyCardTitle(name);
        Label desc = new Label(election.getDescription() == null || election.getDescription().isBlank()
                ? "No description." : election.getDescription());
        Components.applyMuted(desc);
        desc.setWrapText(true);
        info.getChildren().addAll(name, desc);
        HBox.setHgrow(info, javafx.scene.layout.Priority.ALWAYS);

        Label statusBadge = new Label(election.getStatus());
        statusBadge.setStyle("-fx-text-fill: " + (election.isActive() ? "#438264" : "#B65A63")
                + "; -fx-font-weight: bold; -fx-font-size: 11px;");

        var toggleButton = election.isActive()
                ? Components.dangerButton("CLOSE")
                : Components.successButton("REOPEN");
        toggleButton.setOnAction(e -> toggleStatus(election));

        row.getChildren().addAll(info, statusBadge, toggleButton);
        return row;
    }

    private void toggleStatus(Election election) {
        try {
            new ElectionDAO().setStatus(election.getId(), election.isActive() ? "CLOSED" : "ACTIVE");
        } catch (SQLException e) {
            Dialogs.info("Could not update election status: " + e.getMessage());
            return;
        }
        loadElections();
    }

    private void createElection() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (name.isEmpty()) {
            Dialogs.info("Please enter a name for this election.");
            return;
        }

        try {
            new ElectionDAO().create(name, description);
        } catch (SQLException e) {
            Dialogs.info("Could not create election: " + e.getMessage());
            return;
        }

        nameField.clear();
        descriptionArea.clear();
        Dialogs.info("Election created successfully!");
        loadElections();
    }

    private Region buildButtonBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 30, 0));

        var backButton = Components.neutralButton("BACK");
        backButton.setOnAction(e -> Nav.show(new AdminDashboardView().getRoot()));

        bar.getChildren().add(backButton);
        return bar;
    }
}
