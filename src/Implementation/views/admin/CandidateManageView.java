package Implementation.views.admin;

import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Admin screen for bulk-removing approved candidates from the ballot. */
public class CandidateManageView {

    private final BorderPane root = new BorderPane();
    private final FlowPane cardGrid = new FlowPane(24, 24);
    private final Map<CheckBox, Candidate> checkboxCandidates = new HashMap<>();

    public CandidateManageView() {
        root.setTop(Components.header("Manage Candidates", "Select candidates to remove from the ballot"));

        cardGrid.setAlignment(Pos.CENTER);
        cardGrid.setPadding(new Insets(30));
        cardGrid.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(cardGrid);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        root.setBottom(buildButtonBar());
        loadCandidates();
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.15);
    }

    private void loadCandidates() {
        cardGrid.getChildren().clear();
        checkboxCandidates.clear();

        List<Candidate> candidates;
        try {
            candidates = new CandidateDAO().listAll();
        } catch (SQLException e) {
            alert("Could not load candidates: " + e.getMessage());
            candidates = List.of();
        }

        if (candidates.isEmpty()) {
            Label empty = new Label("No candidates have been registered yet.");
            Components.applyMuted(empty);
            cardGrid.getChildren().add(empty);
        }

        for (Candidate candidate : candidates) {
            CheckBox select = new CheckBox("Select to delete");
            checkboxCandidates.put(select, candidate);

            Label status = new Label(candidate.getStatus());
            String color = candidate.isApproved() ? "#438264" : candidate.isPending() ? "#B38735" : "#B65A63";
            status.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 11px;");

            VBox footer = new VBox(6, status, select);
            footer.setAlignment(Pos.CENTER);

            VBox card = Components.candidateCard(candidate, footer);
            select.selectedProperty().addListener((obs, was, isNow) -> Components.setCardSelected(card, isNow));
            card.setOnMouseClicked(e -> select.setSelected(!select.isSelected()));

            cardGrid.getChildren().add(card);
        }
    }

    private HBox buildButtonBar() {
        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 30, 0));

        var backButton = Components.neutralButton("BACK");
        backButton.setOnAction(e -> Nav.show(new AdminDashboardView().getRoot()));

        var deleteButton = Components.dangerButton("DELETE SELECTED");
        deleteButton.setOnAction(e -> deleteSelected());

        bar.getChildren().addAll(backButton, deleteButton);
        return bar;
    }

    private void deleteSelected() {
        List<Integer> toDelete = new ArrayList<>();
        for (Map.Entry<CheckBox, Candidate> entry : checkboxCandidates.entrySet()) {
            if (entry.getKey().isSelected()) {
                toDelete.add(entry.getValue().getId());
            }
        }

        if (toDelete.isEmpty()) {
            alert("Please select at least one candidate to delete.");
            return;
        }

        boolean confirmed = Dialogs.confirm("Confirm deletion",
                "Delete " + toDelete.size() + " candidate(s)? This also removes any votes already cast for them.");
        if (!confirmed) {
            return;
        }

        try {
            new CandidateDAO().deleteCandidates(toDelete);
        } catch (SQLException e) {
            alert("Could not delete candidate(s): " + e.getMessage());
            return;
        }

        alert("Candidate(s) deleted successfully!");
        loadCandidates();
    }

    private void alert(String message) {
        Dialogs.info(message);
    }
}
