package Implementation.views.admin;

import Implementation.data.Candidate;
import Implementation.data.CandidateDAO;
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
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Lets an admin approve or reject pending candidate applications. */
public class AdminCandidateApprovalView {

    private final BorderPane root = new BorderPane();
    private final FlowPane cardGrid = new FlowPane(24, 24);

    public AdminCandidateApprovalView() {
        root.setTop(Components.header("Candidate Approvals", "Review applications before they appear to voters"));

        cardGrid.setAlignment(Pos.CENTER);
        cardGrid.setPadding(new Insets(30));
        cardGrid.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        ScrollPane scroll = new ScrollPane(cardGrid);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);

        root.setBottom(buildButtonBar());
        loadPending();
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.15);
    }

    private void loadPending() {
        cardGrid.getChildren().clear();

        List<Candidate> pending;
        try {
            pending = new CandidateDAO().listPending();
        } catch (SQLException e) {
            Dialogs.info("Could not load candidate applications: " + e.getMessage());
            pending = List.of();
        }

        if (pending.isEmpty()) {
            Label empty = new Label("No pending candidate applications.");
            Components.applyMuted(empty);
            cardGrid.getChildren().add(empty);
        }

        for (Candidate candidate : pending) {
            HBox actions = new HBox(8);
            actions.setAlignment(Pos.CENTER);

            var approveButton = Components.successButton("Approve");
            approveButton.setStyle(approveButton.getStyle() + "-fx-padding: 6 14 6 14; -fx-font-size: 11px;");
            approveButton.setOnAction(e -> updateStatus(candidate, "APPROVED"));

            var rejectButton = Components.dangerButton("Reject");
            rejectButton.setStyle(rejectButton.getStyle() + "-fx-padding: 6 14 6 14; -fx-font-size: 11px;");
            rejectButton.setOnAction(e -> updateStatus(candidate, "REJECTED"));

            actions.getChildren().addAll(approveButton, rejectButton);
            cardGrid.getChildren().add(Components.candidateCard(candidate, actions));
        }
    }

    private void updateStatus(Candidate candidate, String status) {
        try {
            new CandidateDAO().setStatus(candidate.getId(), status);
        } catch (SQLException e) {
            Dialogs.info("Could not update this application: " + e.getMessage());
            return;
        }
        loadPending();
    }

    private HBox buildButtonBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 30, 0));

        var backButton = Components.neutralButton("BACK");
        backButton.setOnAction(e -> Nav.show(new AdminDashboardView().getRoot()));

        bar.getChildren().add(backButton);
        return bar;
    }
}
