package Implementation.views.admin;

import Implementation.ui.Components;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

/** Admin landing page: tiles linking to elections, approvals, candidate management and results. */
public class AdminDashboardView {

    private final BorderPane root = new BorderPane();

    public AdminDashboardView() {
        root.setTop(Components.header("Admin Dashboard", "Manage candidates and view results"));
        root.setCenter(buildMenu());
        root.setBottom(buildButtonBar());
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.17);
    }

    private FlowPane buildMenu() {
        FlowPane menu = new FlowPane(30, 30);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(60, 60, 60, 60));

        Button elections = tile(Components.primaryButton("Manage\nElections"));
        elections.setOnAction(e -> Nav.show(new AdminElectionView().getRoot()));

        Button approvals = tile(Components.successButton("Candidate\nApprovals"));
        approvals.setOnAction(e -> Nav.show(new AdminCandidateApprovalView().getRoot()));

        Button manageCandidates = tile(Components.dangerButton("Manage\nCandidates"));
        manageCandidates.setOnAction(e -> Nav.show(new CandidateManageView().getRoot()));

        Button results = tile(Components.neutralButton("Election\nResults"));
        results.setOnAction(e -> Nav.show(new ResultsView().getRoot()));

        Button history = tile(Components.infoButton("Election\nHistory"));
        history.setOnAction(e -> Nav.show(new AdminElectionHistoryView().getRoot()));

        menu.getChildren().addAll(elections, approvals, manageCandidates, results, history);
        return menu;
    }

    private Button tile(Button button) {
        button.setPrefSize(220, 140);
        button.setWrapText(true);
        button.setFont(javafx.scene.text.Font.font("Segoe UI", javafx.scene.text.FontWeight.BOLD, 16));
        return button;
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
