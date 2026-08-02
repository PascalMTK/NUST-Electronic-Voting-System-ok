package Implementation.views.admin;

import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
import Implementation.data.Election;
import Implementation.data.ElectionDAO;
import Implementation.ui.Components;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import Implementation.ui.Dialogs;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Shows live vote tallies per candidate, filterable by election. */
public class ResultsView {

    private final BorderPane root = new BorderPane();
    private final ComboBox<Election> electionCombo = new ComboBox<>();
    private final Label totalsLabel = new Label();
    private final FlowPane cardGrid = new FlowPane(24, 24);

    public ResultsView() {
        root.setTop(Components.header("Election Results", "Live vote tally"));

        Components.styleInput(electionCombo);
        electionCombo.setPrefWidth(300);
        VBox center = new VBox(10);
        center.setAlignment(Pos.CENTER);
        HBox comboWrap = new HBox(electionCombo);
        comboWrap.setAlignment(Pos.CENTER);
        comboWrap.setPadding(new Insets(20, 0, 0, 0));

        Components.applyFieldLabel(totalsLabel);
        HBox totalsWrap = new HBox(totalsLabel);
        totalsWrap.setAlignment(Pos.CENTER);
        totalsWrap.setPadding(new Insets(10, 0, 0, 0));

        cardGrid.setAlignment(Pos.CENTER);
        cardGrid.setPadding(new Insets(20, 30, 30, 30));

        center.getChildren().addAll(comboWrap, totalsWrap, cardGrid);
        center.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(center);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        root.setBottom(buildButtonBar());
        electionCombo.valueProperty().addListener((obs, was, isNow) -> loadResults());
        loadElections();
    }

    private void loadElections() {
        List<Election> elections;
        try {
            elections = new ElectionDAO().listAll();
        } catch (SQLException e) {
            Dialogs.info("Could not load elections: " + e.getMessage());
            elections = List.of();
        }
        electionCombo.getItems().setAll(elections);
        if (!elections.isEmpty()) {
            electionCombo.getSelectionModel().selectFirst();
        } else {
            loadResults();
        }
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.15);
    }

    private void loadResults() {
        cardGrid.getChildren().clear();

        Election election = electionCombo.getValue();
        if (election == null) {
            totalsLabel.setText("No elections have been created yet.");
            return;
        }

        List<Candidate> candidates;
        try {
            candidates = new CandidateDAO().listApprovedForElection(election.getId());
        } catch (SQLException e) {
            alert("Could not load results: " + e.getMessage());
            candidates = List.of();
        }

        candidates = candidates.stream()
                .sorted(Comparator.comparingInt(Candidate::getVoteCount).reversed())
                .toList();

        int totalVotes = candidates.stream().mapToInt(Candidate::getVoteCount).sum();
        totalsLabel.setText("Total votes cast: " + totalVotes);

        if (candidates.isEmpty()) {
            Label empty = new Label("No approved candidates in this election yet.");
            Components.applyMuted(empty);
            cardGrid.getChildren().add(empty);
        }

        boolean firstShown = true;
        for (Candidate candidate : candidates) {
            VBox footer = new VBox(6);
            footer.setAlignment(Pos.CENTER);

            int percent = totalVotes == 0 ? 0 : Math.round(candidate.getVoteCount() * 100f / totalVotes);
            Label voteLabel = new Label(candidate.getVoteCount() + " vote(s) - " + percent + "%");
            Components.applyCardFooter(voteLabel);

            ProgressBar bar = new ProgressBar(totalVotes == 0 ? 0 : candidate.getVoteCount() / (double) totalVotes);
            bar.setPrefWidth(160);
            bar.setStyle("-fx-accent: #D9AD52;");

            footer.getChildren().addAll(voteLabel, bar);

            if (firstShown && candidate.getVoteCount() > 0) {
                Label leading = new Label("LEADING");
                Components.applyLeadingBadge(leading);
                footer.getChildren().add(leading);
            }
            firstShown = false;

            cardGrid.getChildren().add(Components.candidateCard(candidate, footer));
        }
    }

    private HBox buildButtonBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 30, 0));

        var homeButton = Components.primaryButton("HOME PAGE");
        homeButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));

        bar.getChildren().add(homeButton);
        return bar;
    }

    private void alert(String message) {
        Dialogs.info(message);
    }
}
