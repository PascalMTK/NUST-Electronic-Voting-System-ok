package Implementation.views.student;

import Implementation.data.AccountSecurityDAO;
import Implementation.data.AccountType;
import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
import Implementation.data.Election;
import Implementation.data.ElectionDAO;
import Implementation.data.StudentDAO;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import Implementation.views.auth.AccountSettingsView;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * The student's home after logging in: a greeting, voting statistics, every
 * open election (with "vote now" or "already voted"), and the results of
 * recently closed elections.
 */
public class StudentDashboardView {

    private static final double CONTENT_MAX_WIDTH = 1120;
    private static final int RECENT_RESULTS_LIMIT = 3;

    private final String studentNumber;
    private final BorderPane root = new BorderPane();
    private final StudentDAO studentDAO = new StudentDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();

    public StudentDashboardView(String studentNumber) {
        this.studentNumber = studentNumber;
        root.setTop(Components.header("Student Dashboard", "Signed in as " + studentNumber));

        VBox content = new VBox(26);
        content.setPadding(new Insets(28, 32, 40, 32));
        content.setMaxWidth(CONTENT_MAX_WIDTH);

        List<Election> active;
        List<Election> closed;
        try {
            active = new ElectionDAO().listActive();
            closed = new ElectionDAO().listClosed();
        } catch (SQLException e) {
            Dialogs.error("Could not load elections: " + e.getMessage());
            active = List.of();
            closed = List.of();
        }

        List<Election> pending = new ArrayList<>();
        int votedCount = 0;
        for (Election election : active) {
            if (hasVoted(election)) {
                votedCount++;
            } else {
                pending.add(election);
            }
        }

        content.getChildren().add(buildWelcome());
        addRecoveryBannerIfNeeded(content);
        content.getChildren().add(buildStats(active.size(), votedCount, pending.size()));
        List<Election> votable = pending.stream().filter(e -> !approvedCandidates(e).isEmpty()).toList();
        if (!votable.isEmpty()) {
            content.getChildren().add(buildCallToAction(votable));
        }
        content.getChildren().add(buildOpenElections(active));
        if (!closed.isEmpty()) {
            content.getChildren().add(buildRecentResults(closed));
        }

        StackPane centerer = new StackPane(content);
        StackPane.setAlignment(content, Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(centerer);
        scroll.setFitToWidth(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/student-commons.png", 0.12);
    }

    // ----- Sections ------------------------------------------------------------

    private HBox buildWelcome() {
        String firstName;
        try {
            firstName = studentDAO.findFirstName(studentNumber).orElse("Student");
        } catch (SQLException e) {
            firstName = "Student";
        }

        Label greeting = new Label("Welcome back, " + firstName);
        greeting.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        greeting.setTextFill(Components.SLATE);
        greeting.setWrapText(true);
        Label date = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        Components.applyMuted(date);
        VBox text = new VBox(2, greeting, date);
        HBox.setHgrow(text, Priority.ALWAYS);

        Button settings = Components.smallButton(Components.neutralButton("⚙  Account Settings"));
        settings.setOnAction(e -> Nav.show(new AccountSettingsView(AccountType.STUDENT, studentNumber,
                () -> Nav.show(new StudentDashboardView(studentNumber).getRoot())).getRoot()));
        Button logout = Components.smallButton(Components.dangerButton("Log Out"));
        logout.setOnAction(e -> Nav.show(new HomeView().getRoot()));

        HBox actions = new HBox(10, settings, logout);
        actions.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(16, text, actions);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void addRecoveryBannerIfNeeded(VBox content) {
        try {
            if (new AccountSecurityDAO(AccountType.STUDENT).hasSecurityQuestion(studentNumber)) {
                return;
            }
        } catch (SQLException e) {
            return;
        }
        Button setUp = Components.smallButton(Components.primaryButton("Set Up Now"));
        setUp.setOnAction(e -> Nav.show(new AccountSettingsView(AccountType.STUDENT, studentNumber,
                () -> Nav.show(new StudentDashboardView(studentNumber).getRoot())).getRoot()));
        content.getChildren().add(Components.banner("🛡",
                "Protect your account: add a recovery question so you can reset your password if you forget it.",
                setUp));
    }

    private Region buildStats(int open, int voted, int remaining) {
        List<Region> tiles = List.of(
                Components.statTile("🗳", String.valueOf(open), "Open elections", Components.NAVY),
                Components.statTile("✔", String.valueOf(voted), "Votes you've cast", Components.GREEN),
                Components.statTile("⏳", String.valueOf(remaining), "Still waiting for your vote",
                        remaining > 0 ? Components.GOLD : Components.CARD_BORDER));
        return Components.responsiveGrid(tiles, 240, 18);
    }

    private HBox buildCallToAction(List<Election> pending) {
        String message = pending.size() == 1
                ? "\"" + pending.get(0).getName() + "\" is open and you haven't voted yet."
                : "You have " + pending.size() + " elections waiting for your vote.";
        Button go = Components.smallButton(Components.successButton("Vote Now →"));
        go.setOnAction(e -> openBallot(pending.get(0)));
        return Components.banner("📣", message, go);
    }

    private VBox buildOpenElections(List<Election> active) {
        VBox section = new VBox(14, Components.sectionHeading("Open Elections",
                active.isEmpty() ? null : "Pick an election to see the candidates and cast your vote."));

        if (active.isEmpty()) {
            section.getChildren().add(emptyState());
            return section;
        }

        List<Region> cards = new ArrayList<>();
        for (Election election : active) {
            cards.add(electionCard(election));
        }
        section.getChildren().add(Components.responsiveGrid(cards, 300, 20, 3));
        return section;
    }

    private VBox buildRecentResults(List<Election> closed) {
        VBox section = new VBox(14, Components.sectionHeading("Recent Results",
                "Final outcomes of elections that have closed."));
        List<Region> cards = new ArrayList<>();
        for (Election election : closed.subList(0, Math.min(RECENT_RESULTS_LIMIT, closed.size()))) {
            cards.add(resultCard(election));
        }
        section.getChildren().add(Components.responsiveGrid(cards, 300, 20, 3));
        return section;
    }

    // ----- Cards ---------------------------------------------------------------

    private VBox electionCard(Election election) {
        boolean voted = hasVoted(election);
        int candidates = approvedCandidates(election).size();

        VBox card = Components.accentCard(voted ? Components.GREEN : Components.GOLD);

        Label name = new Label(election.getName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        name.setTextFill(Components.TEXT_DARK);
        name.setWrapText(true);
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setMaxWidth(Double.MAX_VALUE);

        Label status = voted
                ? Components.pill("VOTED", Color.WHITE, Components.GREEN)
                : Components.pill("OPEN", Components.NAVY_DARK, Components.GOLD);
        HBox top = new HBox(10, name, status);
        top.setAlignment(Pos.TOP_LEFT);

        String descText = election.getDescription() == null || election.getDescription().isBlank()
                ? "No description provided." : election.getDescription();
        Label desc = new Label(descText);
        desc.setFont(Font.font("Segoe UI", 13));
        desc.setTextFill(Components.TEXT_MUTED);
        desc.setWrapText(true);

        Label meta = new Label("👥  " + candidates + " candidate" + (candidates == 1 ? "" : "s") + " on the ballot");
        meta.setFont(Font.font("Segoe UI", 12));
        meta.setTextFill(Components.SLATE);

        Region grow = new Region();
        VBox.setVgrow(grow, Priority.ALWAYS);

        Button action;
        if (voted) {
            action = Components.neutralButton("✔  Your vote is recorded");
            action.setDisable(true);
            action.setOpacity(0.85);
        } else if (candidates == 0) {
            action = Components.neutralButton("Ballot not ready yet");
            action.setDisable(true);
        } else {
            action = Components.successButton("VOTE NOW");
            action.setOnAction(e -> openBallot(election));
        }
        action.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(top, desc, meta, grow, action);
        return card;
    }

    private VBox resultCard(Election election) {
        List<Candidate> candidates = new ArrayList<>(approvedCandidates(election));
        candidates.sort(Comparator.comparingInt(Candidate::getVoteCount).reversed());
        int total = candidates.stream().mapToInt(Candidate::getVoteCount).sum();

        VBox card = Components.accentCard(Components.SLATE);

        Label name = new Label(election.getName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        name.setTextFill(Components.TEXT_DARK);
        name.setWrapText(true);
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox top = new HBox(10, name, Components.pill("CLOSED", Color.WHITE, Components.SLATE));

        card.getChildren().add(top);

        if (candidates.isEmpty() || total == 0) {
            Label none = new Label("No votes were cast in this election.");
            Components.applyMuted(none);
            card.getChildren().add(none);
            return card;
        }

        Candidate winner = candidates.get(0);
        boolean tie = candidates.size() > 1 && candidates.get(1).getVoteCount() == winner.getVoteCount();
        Label winnerLabel = new Label((tie ? "🤝  Tie: " : "🏆  ") + winner.getName());
        winnerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        winnerLabel.setTextFill(Components.GOLD_DARK);
        winnerLabel.setWrapText(true);
        card.getChildren().add(winnerLabel);

        for (Candidate c : candidates.subList(0, Math.min(3, candidates.size()))) {
            card.getChildren().add(resultBar(c, total));
        }
        Label totalLabel = new Label(total + " vote" + (total == 1 ? "" : "s") + " cast");
        Components.applyMuted(totalLabel);
        card.getChildren().add(totalLabel);
        return card;
    }

    private VBox resultBar(Candidate candidate, int total) {
        double share = total == 0 ? 0 : (double) candidate.getVoteCount() / total;
        Label name = new Label(candidate.getName());
        name.setFont(Font.font("Segoe UI", 12));
        name.setTextFill(Components.TEXT_DARK);
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setMaxWidth(Double.MAX_VALUE);
        Label pct = new Label(String.format("%d  (%.0f%%)", candidate.getVoteCount(), share * 100));
        pct.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        pct.setTextFill(Components.SLATE);

        Region track = new Region();
        track.setPrefHeight(6);
        track.setMaxWidth(Double.MAX_VALUE);
        track.setBackground(bg(Components.NEUTRAL_HOVER));
        Region fill = new Region();
        fill.setPrefHeight(6);
        fill.setBackground(bg(Components.GOLD));
        StackPane bar = new StackPane(track, fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        fill.maxWidthProperty().bind(bar.widthProperty().multiply(share));

        return new VBox(3, new HBox(8, name, pct), bar);
    }

    private VBox emptyState() {
        Label icon = new Label("🗳");
        icon.setFont(Font.font(44));
        Label title = new Label("No elections are open right now");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        title.setTextFill(Components.SLATE);
        Label text = new Label("When the election office opens a vote, it will appear here as soon as you log in.");
        Components.applyMuted(text);
        text.setWrapText(true);
        text.setTextAlignment(TextAlignment.CENTER);

        VBox card = Components.accentCard(Components.CARD_BORDER);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(36, 24, 36, 24));
        card.getChildren().addAll(icon, title, text);
        return card;
    }

    // ----- Helpers -------------------------------------------------------------

    private void openBallot(Election election) {
        Nav.show(new VotingView(studentNumber, election.getId()).getRoot());
    }

    private boolean hasVoted(Election election) {
        try {
            return studentDAO.hasVotedIn(studentNumber, election.getId());
        } catch (SQLException e) {
            return false;
        }
    }

    private List<Candidate> approvedCandidates(Election election) {
        try {
            return candidateDAO.listApprovedForElection(election.getId());
        } catch (SQLException e) {
            return List.of();
        }
    }

    private static javafx.scene.layout.Background bg(Color color) {
        return new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                color, new javafx.scene.layout.CornerRadii(3), Insets.EMPTY));
    }
}
