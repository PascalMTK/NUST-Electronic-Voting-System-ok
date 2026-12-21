package Implementation.views.student;

import Implementation.data.Candidate;
import Implementation.data.VoteDAO;
import Implementation.ui.Components;
import Implementation.ui.Nav;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import Implementation.ui.Dialogs;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/** Final "are you sure" step before a vote is committed via {@link Implementation.data.VoteDAO}. */
public class VoteConfirmView {

    private final String studentNumber;
    private final Candidate candidate;
    private final int electionId;
    private final BorderPane root = new BorderPane();

    public VoteConfirmView(String studentNumber, Candidate candidate, int electionId) {
        this.studentNumber = studentNumber;
        this.candidate = candidate;
        this.electionId = electionId;

        root.setTop(Components.header("Confirm Your Vote"));
        root.setCenter(buildContent());
        root.setBottom(buildButtonBar());
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/campus-gate.png", 0.18);
    }

    private VBox buildContent() {
        VBox content = new VBox(12);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));

        Components.PhotoView photo = new Components.PhotoView(200);
        photo.update(candidate.getPhotoPath(), candidate.getName());

        Label question = new Label("Are you sure you want to vote for:");
        Components.applyMuted(question);

        Label name = new Label(candidate.getName());
        Components.applyPageTitle(name);

        Text bio = new Text(candidate.getBio() == null || candidate.getBio().isBlank()
                ? "No bio provided." : candidate.getBio());
        bio.setTextAlignment(TextAlignment.CENTER);
        bio.setWrappingWidth(440);

        Label warning = new Label("This action cannot be undone.");
        Components.applyWarningText(warning);

        content.getChildren().addAll(photo, question, name, bio, warning);
        return content;
    }

    private HBox buildButtonBar() {
        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 30, 0));

        var noButton = Components.dangerButton("NO, GO BACK");
        noButton.setOnAction(e -> Nav.show(new VotingView(studentNumber, electionId).getRoot()));

        var yesButton = Components.successButton("YES, CAST MY VOTE");
        yesButton.setOnAction(e -> confirmVote());

        bar.getChildren().addAll(noButton, yesButton);
        return bar;
    }

    private void confirmVote() {
        if (studentNumber == null) {
            alert("No student session found. Please start from the Home Page.");
            return;
        }

        boolean recorded;
        try {
            recorded = new VoteDAO().castVote(studentNumber, candidate.getId(), electionId);
        } catch (SQLException e) {
            alert("Could not record your vote: " + e.getMessage());
            return;
        }

        if (!recorded) {
            alert("You have already voted in this election. Only one vote per student is allowed.");
            Nav.show(new StudentDashboardView(studentNumber).getRoot());
            return;
        }

        Nav.show(new VoteRecordedView(studentNumber).getRoot());
    }

    private void alert(String message) {
        Dialogs.info(message);
    }
}
