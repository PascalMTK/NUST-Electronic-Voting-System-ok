package Implementation.views.student;

import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
import Implementation.ui.Components;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import Implementation.ui.Dialogs;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** The ballot: shows one election's approved candidates as selectable cards. */
public class VotingView {

    private final String studentNumber;
    private final int electionId;
    private final BorderPane root = new BorderPane();
    private final FlowPane cardGrid = new FlowPane(24, 24);
    private final ToggleGroup selectionGroup = new ToggleGroup();
    private final Map<RadioButton, Candidate> radioCandidates = new HashMap<>();
    private final Label selectionSummary = new Label("No candidate selected");
    private final Button voteButton = Components.successButton("CONTINUE TO CONFIRM");

    public VotingView(String studentNumber, int electionId) {
        this.studentNumber = studentNumber;
        this.electionId = electionId;

        root.setTop(Components.header("Cast Your Vote", "Select a candidate, then confirm your vote"));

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
        return Components.withBackground(root, "/Prototype/backgrounds/campus-gate.png", 0.15);
    }

    private void loadCandidates() {
        cardGrid.getChildren().clear();
        radioCandidates.clear();

        List<Candidate> candidates;
        try {
            candidates = new CandidateDAO().listApprovedForElection(electionId);
        } catch (SQLException e) {
            alert("Could not load candidates: " + e.getMessage());
            candidates = List.of();
        }

        if (candidates.isEmpty()) {
            Label empty = new Label("No candidates have been approved for this election yet. Please check back later.");
            Components.applyMuted(empty);
            cardGrid.getChildren().add(empty);
        }

        for (Candidate candidate : candidates) {
            RadioButton select = new RadioButton("SELECT CANDIDATE");
            select.setToggleGroup(selectionGroup);
            select.setFont(javafx.scene.text.Font.font("Segoe UI", javafx.scene.text.FontWeight.BOLD, 12));
            select.setTextFill(Components.SLATE);
            select.setCursor(javafx.scene.Cursor.HAND);
            radioCandidates.put(select, candidate);

            VBox card = Components.candidateCard(candidate, select);
            select.selectedProperty().addListener((obs, was, isNow) -> {
                Components.setCardSelected(card, isNow);
                select.setText(isNow ? "SELECTED  ✓" : "SELECT CANDIDATE");
                select.setTextFill(isNow ? Components.GREEN : Components.SLATE);
                if (isNow) {
                    selectionSummary.setText("Selected: " + candidate.getName());
                    selectionSummary.setTextFill(Components.GREEN);
                    voteButton.setDisable(false);
                }
            });
            card.setOnMouseClicked(e -> select.setSelected(true));

            cardGrid.getChildren().add(card);
        }
    }

    private VBox buildButtonBar() {
        VBox section = new VBox(14);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(16, 30, 28, 30));

        Components.applyMuted(selectionSummary);

        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER);

        var cancelButton = Components.neutralButton("CANCEL AND RETURN");
        cancelButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));

        voteButton.setDisable(true);
        voteButton.setOnAction(e -> castVote());

        bar.getChildren().addAll(cancelButton, voteButton);
        section.getChildren().addAll(selectionSummary, bar);
        return section;
    }

    private void castVote() {
        Candidate selected = null;
        for (Map.Entry<RadioButton, Candidate> entry : radioCandidates.entrySet()) {
            if (entry.getKey().isSelected()) {
                selected = entry.getValue();
                break;
            }
        }

        if (selected == null) {
            alert("Please select a candidate before voting.");
            return;
        }

        Nav.show(new VoteConfirmView(studentNumber, selected, electionId).getRoot());
    }

    private void alert(String message) {
        Dialogs.info(message);
    }
}
