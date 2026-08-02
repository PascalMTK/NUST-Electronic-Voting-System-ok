package Implementation.views.student;

import Implementation.data.Election;
import Implementation.data.ElectionDAO;
import Implementation.data.StudentDAO;
import Implementation.ui.Components;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.sql.SQLException;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Shown to a logged-in student when more than one election is currently
 * active, so they can pick which one to vote in.
 */
public class ElectionChooserView {

    private final String studentNumber;
    private final BorderPane root = new BorderPane();
    private final FlowPane cardGrid = new FlowPane(24, 24);

    /**
     * Routes a freshly authenticated student into the voting flow: straight to
     * the ballot if there's exactly one active election, a chooser if there
     * are several, or a friendly message if there are none.
     */
    public static void enterVoting(String studentNumber) {
        List<Election> active;
        try {
            active = new ElectionDAO().listActive();
        } catch (SQLException e) {
            Dialogs.info("Could not load elections: " + e.getMessage());
            return;
        }

        if (active.isEmpty()) {
            Dialogs.info("There are no active elections right now. Please check back later.");
            Nav.show(new HomeView().getRoot());
        } else if (active.size() == 1) {
            Election only = active.get(0);
            try {
                if (new StudentDAO().hasVotedIn(studentNumber, only.getId())) {
                    Dialogs.info("You have already voted in \"" + only.getName() + "\".");
                    Nav.show(new HomeView().getRoot());
                    return;
                }
            } catch (SQLException e) {
                Dialogs.info("Could not reach the database: " + e.getMessage());
                return;
            }
            Nav.show(new VotingView(studentNumber, only.getId()).getRoot());
        } else {
            Nav.show(new ElectionChooserView(studentNumber).getRoot());
        }
    }

    public ElectionChooserView(String studentNumber) {
        this.studentNumber = studentNumber;

        root.setTop(Components.header("Choose an Election", "Select which election you'd like to vote in"));

        cardGrid.setAlignment(Pos.CENTER);
        cardGrid.setPadding(new Insets(30));
        cardGrid.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(cardGrid);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        root.setBottom(buildButtonBar());
        loadElections();
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/student-commons.png", 0.18);
    }

    private void loadElections() {
        cardGrid.getChildren().clear();

        List<Election> elections;
        try {
            elections = new ElectionDAO().listActive();
        } catch (SQLException e) {
            Dialogs.info("Could not load elections: " + e.getMessage());
            elections = List.of();
        }

        if (elections.isEmpty()) {
            Label empty = new Label("There are no active elections right now. Please check back later.");
            Components.applyMuted(empty);
            cardGrid.getChildren().add(empty);
        }

        StudentDAO studentDAO = new StudentDAO();
        for (Election election : elections) {
            cardGrid.getChildren().add(electionCard(election, studentDAO));
        }
    }

    private VBox electionCard(Election election, StudentDAO studentDAO) {
        VBox card = new VBox(10);
        Components.styleCard(card);
        card.setPrefWidth(260);
        card.setMaxWidth(260);
        card.setAlignment(Pos.TOP_CENTER);

        Label name = new Label(election.getName());
        Components.applyCardTitle(name);
        name.setWrapText(true);

        Label desc = new Label(election.getDescription() == null || election.getDescription().isBlank()
                ? "No description." : election.getDescription());
        Components.applyCardBio(desc);
        desc.setWrapText(true);

        card.getChildren().addAll(name, desc);

        boolean alreadyVoted;
        try {
            alreadyVoted = studentDAO.hasVotedIn(studentNumber, election.getId());
        } catch (SQLException e) {
            alreadyVoted = false;
        }

        if (alreadyVoted) {
            Label votedBadge = new Label("✔ You already voted here");
            Components.applyLeadingBadge(votedBadge);
            card.getChildren().add(votedBadge);
        } else {
            var voteButton = Components.successButton("VOTE HERE");
            voteButton.setOnAction(e -> Nav.show(new VotingView(studentNumber, election.getId()).getRoot()));
            card.getChildren().add(voteButton);
        }

        return card;
    }

    private HBox buildButtonBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 30, 0));

        var homeButton = Components.neutralButton("HOME PAGE");
        homeButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));

        bar.getChildren().add(homeButton);
        return bar;
    }
}
