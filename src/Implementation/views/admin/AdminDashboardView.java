package Implementation.views.admin;

import Implementation.data.CandidateDAO;
import Implementation.data.ElectionDAO;
import Implementation.data.StudentDAO;
import Implementation.data.VoteDAO;
import Implementation.ui.Components;
import Implementation.ui.Nav;
import Implementation.views.HomeView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Admin landing page: live statistics and a grid of management tools. */
public class AdminDashboardView {

    private static final double CONTENT_MAX_WIDTH = 1120;

    private final BorderPane root = new BorderPane();

    public AdminDashboardView() {
        root.setTop(Components.header("Admin Dashboard", "Run elections, approve candidates and track results"));

        VBox content = new VBox(26);
        content.setPadding(new Insets(28, 32, 40, 32));
        content.setMaxWidth(CONTENT_MAX_WIDTH);

        int pending = count(() -> new CandidateDAO().listPending().size());
        content.getChildren().addAll(
                buildTitleRow(),
                buildStats(pending));
        if (pending > 0) {
            Button review = Components.smallButton(Components.primaryButton("Review Now"));
            review.setOnAction(e -> Nav.show(new AdminCandidateApprovalView().getRoot()));
            content.getChildren().add(Components.banner("📝",
                    pending + " candidate application" + (pending == 1 ? " is" : "s are") + " waiting for your approval.",
                    review));
        }
        content.getChildren().add(buildTools(pending));

        StackPane centerer = new StackPane(content);
        StackPane.setAlignment(content, Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(centerer);
        scroll.setFitToWidth(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/admin-technology.png", 0.12);
    }

    private HBox buildTitleRow() {
        Label title = new Label("Election Control Centre");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        title.setTextFill(Components.SLATE);
        Label caption = new Label("Everything you need to run a fair, transparent vote.");
        Components.applyMuted(caption);
        VBox text = new VBox(2, title, caption);
        HBox.setHgrow(text, Priority.ALWAYS);

        Button logout = Components.smallButton(Components.dangerButton("Log Out"));
        logout.setOnAction(e -> Nav.show(new HomeView().getRoot()));

        HBox row = new HBox(16, text, logout);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Region buildStats(int pending) {
        List<Region> tiles = List.of(
                Components.statTile("🗳", String.valueOf(count(() -> new ElectionDAO().listActive().size())),
                        "Active elections", Components.NAVY),
                Components.statTile("📝", String.valueOf(pending), "Pending applications",
                        pending > 0 ? Components.GOLD : Components.CARD_BORDER),
                Components.statTile("🎓", String.valueOf(count(() -> new StudentDAO().countAll())),
                        "Registered students", Components.SLATE),
                Components.statTile("✔", String.valueOf(count(() -> new VoteDAO().countAll())),
                        "Votes cast (all time)", Components.GREEN));
        return Components.responsiveGrid(tiles, 220, 18);
    }

    private VBox buildTools(int pending) {
        List<Region> cards = new ArrayList<>();
        cards.add(tool("🗳", "Manage Elections", "Create elections, open and close voting.",
                Components.NAVY, () -> new AdminElectionView().getRoot()));
        cards.add(tool("📝", "Candidate Approvals",
                pending > 0 ? pending + " waiting for review." : "Approve or reject applications.",
                Components.GOLD, () -> new AdminCandidateApprovalView().getRoot()));
        cards.add(tool("👥", "Manage Candidates", "Remove candidates from a ballot.",
                Components.RED, () -> new CandidateManageView().getRoot()));
        cards.add(tool("📊", "Live Results", "Real-time vote tallies per election.",
                Components.GREEN, () -> new ResultsView().getRoot()));
        cards.add(tool("🗂", "Election History", "Winners, turnout and totals of closed elections.",
                Components.SLATE, () -> new AdminElectionHistoryView().getRoot()));
        cards.add(tool("🔑", "Reset a Password", "Issue a temporary password to a student or candidate.",
                Components.GOLD_DARK, () -> new AdminPasswordResetView().getRoot()));

        return new VBox(14,
                Components.sectionHeading("Management", "Choose a tool to get started."),
                Components.responsiveGrid(cards, 300, 20, 3));
    }

    /** A clickable tool card: tinted icon, title, description and an arrow, lifting on hover. */
    private VBox tool(String glyph, String titleText, String description, Color accent, Supplier<Parent> target) {
        Label icon = new Label(glyph);
        icon.setFont(Font.font(24));
        StackPane iconBox = new StackPane(icon);
        iconBox.setMinSize(52, 52);
        iconBox.setMaxSize(52, 52);
        iconBox.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                accent.deriveColor(0, 1, 1, 0.14), new javafx.scene.layout.CornerRadii(14), Insets.EMPTY)));

        Label arrow = new Label("→");
        arrow.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        arrow.setTextFill(accent);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(iconBox, spacer, arrow);
        top.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(titleText);
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        title.setTextFill(Components.TEXT_DARK);
        Label desc = new Label(description);
        desc.setFont(Font.font("Segoe UI", 13));
        desc.setTextFill(Components.TEXT_MUTED);
        desc.setWrapText(true);

        VBox card = Components.accentCard(accent);
        card.setSpacing(12);
        card.getChildren().addAll(top, title, desc);
        card.setCursor(Cursor.HAND);
        DropShadow rest = new DropShadow(12, 0, 4, Color.rgb(20, 20, 60, 0.08));
        DropShadow hover = new DropShadow(22, 0, 8, Color.rgb(20, 20, 60, 0.18));
        card.setOnMouseEntered(e -> {
            card.setEffect(hover);
            card.setTranslateY(-3);
        });
        card.setOnMouseExited(e -> {
            card.setEffect(rest);
            card.setTranslateY(0);
        });
        card.setOnMouseClicked(e -> Nav.show(target.get()));
        return card;
    }

    private static int count(Callable<Integer> query) {
        try {
            return query.call();
        } catch (Exception e) {
            return 0;
        }
    }
}
