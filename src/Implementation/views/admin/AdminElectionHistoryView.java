package Implementation.views.admin;

import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
import Implementation.data.Election;
import Implementation.data.ElectionDAO;
import Implementation.data.StudentDAO;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Read-only summary of every closed election: candidate count, total votes, turnout and the winner. */
public class AdminElectionHistoryView {

    private static final double CARD_WIDTH = 340;

    private final BorderPane root = new BorderPane();
    private final FlowPane cardGrid = new FlowPane(24, 24);

    public AdminElectionHistoryView() {
        root.setTop(Components.header("Election History", "Past elections, turnout and winners"));

        cardGrid.setAlignment(Pos.CENTER);
        cardGrid.setPadding(new Insets(30));
        cardGrid.setMinHeight(Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(cardGrid);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        root.setBottom(buildButtonBar());
        loadHistory();
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.15);
    }

    private void loadHistory() {
        cardGrid.getChildren().clear();

        List<Election> closed;
        try {
            closed = new ElectionDAO().listClosed();
        } catch (SQLException e) {
            Dialogs.info("Could not load election history: " + e.getMessage());
            closed = List.of();
        }

        if (closed.isEmpty()) {
            Label empty = new Label("No elections have been closed yet. Closed elections will appear here with their final results.");
            Components.applyMuted(empty);
            empty.setWrapText(true);
            empty.setTextAlignment(TextAlignment.CENTER);
            empty.setMaxWidth(420);
            cardGrid.getChildren().add(empty);
            return;
        }

        int totalStudents = 0;
        try {
            totalStudents = new StudentDAO().countAll();
        } catch (SQLException ignored) {
            // Turnout is a nice-to-have; fall back to showing raw vote counts only.
        }

        CandidateDAO candidateDAO = new CandidateDAO();
        for (Election election : closed) {
            cardGrid.getChildren().add(historyCard(election, candidateDAO, totalStudents));
        }
    }

    private VBox historyCard(Election election, CandidateDAO candidateDAO, int totalStudents) {
        VBox card = new VBox(14);
        Components.styleFormCard(card);
        card.setPadding(new Insets(24));
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxWidth(CARD_WIDTH);
        card.setAlignment(Pos.TOP_CENTER);

        Label name = new Label(election.getName());
        Components.applyFormCardTitle(name);
        name.setWrapText(true);
        name.setTextAlignment(TextAlignment.CENTER);

        Label desc = new Label(election.getDescription() == null || election.getDescription().isBlank()
                ? "No description." : election.getDescription());
        Components.applyMuted(desc);
        desc.setWrapText(true);
        desc.setTextAlignment(TextAlignment.CENTER);

        card.getChildren().addAll(name, desc, Components.divider());

        List<Candidate> candidates;
        try {
            candidates = candidateDAO.listApprovedForElection(election.getId());
        } catch (SQLException e) {
            candidates = List.of();
        }
        int totalVotes = candidates.stream().mapToInt(Candidate::getVoteCount).sum();
        String turnout = totalStudents > 0
                ? Math.round(totalVotes * 100f / totalStudents) + "%"
                : "N/A";

        HBox stats = new HBox(0,
                statBlock("CANDIDATES", String.valueOf(candidates.size())),
                statBlock("VOTES", String.valueOf(totalVotes)),
                statBlock("TURNOUT", turnout));
        stats.setAlignment(Pos.CENTER);
        card.getChildren().addAll(stats, Components.divider());

        card.getChildren().add(winnerBlock(candidates, totalVotes));

        return card;
    }

    private VBox statBlock(String label, String value) {
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        valueLabel.setTextFill(Components.SLATE);

        Label captionLabel = new Label(label);
        Components.applySectionLabel(captionLabel);
        captionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));

        VBox block = new VBox(2, valueLabel, captionLabel);
        block.setAlignment(Pos.CENTER);
        block.setPrefWidth(CARD_WIDTH / 3);
        return block;
    }

    private VBox winnerBlock(List<Candidate> candidates, int totalVotes) {
        VBox block = new VBox(8);
        block.setAlignment(Pos.CENTER);

        if (candidates.isEmpty()) {
            Label none = new Label("No candidates were registered for this election.");
            Components.applyMuted(none);
            none.setWrapText(true);
            none.setTextAlignment(TextAlignment.CENTER);
            block.getChildren().add(none);
            return block;
        }

        if (totalVotes == 0) {
            Label none = new Label("No votes were cast in this election.");
            Components.applyMuted(none);
            none.setWrapText(true);
            none.setTextAlignment(TextAlignment.CENTER);
            block.getChildren().add(none);
            return block;
        }

        Optional<Candidate> winner = candidates.stream()
                .max(Comparator.comparingInt(Candidate::getVoteCount));
        if (winner.isEmpty()) {
            return block;
        }
        Candidate w = winner.get();
        int pct = Math.round(w.getVoteCount() * 100f / totalVotes);

        Label badge = new Label("🏆 WINNER");
        badge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        badge.setTextFill(Components.GOLD_DARK);

        Components.PhotoView photo = new Components.PhotoView(72);
        photo.update(w.getPhotoPath(), w.getName());

        Label winnerName = new Label(w.getName());
        winnerName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        winnerName.setTextFill(Components.TEXT_DARK);
        winnerName.setWrapText(true);
        winnerName.setTextAlignment(TextAlignment.CENTER);

        Label voteLine = new Label(w.getVoteCount() + " vote(s) - " + pct + "%");
        Components.applyCardFooter(voteLine);

        block.getChildren().addAll(badge, photo, winnerName, voteLine);
        return block;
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
