package Implementation.views.student;

import Implementation.ui.Components;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Simple "thank you, your vote was recorded" confirmation screen. */
public class VoteRecordedView {

    private final BorderPane root = new BorderPane();
    private final String studentNumber;

    public VoteRecordedView(String studentNumber) {
        this.studentNumber = studentNumber;
        root.setTop(Components.header("Thank You for Voting"));
        root.setCenter(buildContent());
        root.setBottom(buildButtonBar());
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/campus-gate.png", 0.20);
    }

    private VBox buildContent() {
        VBox content = new VBox(14);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(100, 40, 40, 40));

        Label check = new Label("✔");
        check.setStyle("-fx-font-size: 72px; -fx-text-fill: #438264;");

        Label message = new Label("Your vote has been recorded successfully!");
        Components.applyPageTitle(message);

        Label subtitle = new Label("All the best to your candidate!");
        Components.applyPageSubtitle(subtitle);

        content.getChildren().addAll(check, message, subtitle);
        return content;
    }

    private HBox buildButtonBar() {
        HBox bar = new HBox(16);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 30, 0));

        var logoutButton = Components.neutralButton("LOG OUT");
        logoutButton.setOnAction(e -> Nav.show(new HomeView().getRoot()));

        var dashboardButton = Components.primaryButton("BACK TO DASHBOARD");
        dashboardButton.setOnAction(e -> Nav.show(new StudentDashboardView(studentNumber).getRoot()));

        bar.getChildren().addAll(logoutButton, dashboardButton);
        return bar;
    }
}
