package Implementation.views;

import Implementation.ui.Components;
import Implementation.ui.Nav;
import Implementation.views.admin.AdminLoginView;
import Implementation.views.candidate.CandidateLoginView;
import Implementation.views.student.StudentLoginView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Landing page with three portal cards: Student, Candidate and Administrator. */
public class HomeView {

    private final BorderPane root = new BorderPane();

    public HomeView() {
        root.setTop(Components.header("Electronic Voting System", "Student Representative Council Elections"));

        VBox hero = buildHero();
        hero.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(hero);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        Components.transparentScrollPane(scroll);
        root.setCenter(scroll);
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/campus-home.png", 0.24);
    }

    private VBox buildHero() {
        VBox hero = new VBox(10);
        hero.setAlignment(Pos.TOP_CENTER);
        hero.setPadding(new Insets(70, 40, 70, 40));

        Label welcome = new Label("Welcome to the NUST Online Voting Portal");
        welcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        welcome.setTextFill(Color.web("#344B75"));
        welcome.setTextAlignment(TextAlignment.CENTER);
        welcome.setAlignment(Pos.CENTER);
        welcome.setWrapText(true);

        // Shrink the hero's padding/title on phone-width windows instead of
        // wasting a fixed 70px of vertical margin on a small screen.
        hero.widthProperty().addListener((obs, oldW, newW) -> {
            boolean compact = newW.doubleValue() > 0 && newW.doubleValue() < 650;
            hero.setPadding(compact ? new Insets(28, 20, 28, 20) : new Insets(70, 40, 70, 40));
            welcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, compact ? 22 : 32));
            welcome.setMaxWidth(compact ? newW.doubleValue() - 40 : Double.MAX_VALUE);
        });

        Label subtitle = new Label("Cast your vote securely, from anywhere on campus.");
        subtitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        subtitle.setTextFill(Color.web("#344B75"));
        subtitle.setAlignment(Pos.CENTER);

        FlowPane cards = new FlowPane(28, 28);
        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(50, 0, 0, 0));
        cards.getChildren().addAll(
                portalCard("🎓", "Student Portal", "Log in or register to cast your vote.",
                        Components.primaryButton("ENTER"), () -> Nav.show(new StudentLoginView().getRoot())),
                portalCard("🗳", "Candidate Portal", "Run for office and manage your campaign profile.",
                        Components.successButton("ENTER"), () -> Nav.show(new CandidateLoginView().getRoot())),
                portalCard("🔒", "Administrator", "Manage candidates, approvals and election results.",
                        Components.neutralButton("ENTER"), () -> Nav.show(new AdminLoginView().getRoot())));

        hero.getChildren().addAll(welcome, subtitle, cards);
        return hero;
    }

    private VBox portalCard(String glyph, String title, String description, Button actionButton, Runnable onEnter) {
        VBox card = new VBox(14);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPrefWidth(260);
        card.setMaxWidth(260);
        card.setPadding(new Insets(30, 22, 26, 22));
        card.setBackground(new Background(new BackgroundFill(
                Color.WHITE, new CornerRadii(18), Insets.EMPTY)));
        card.setBorder(new Border(new BorderStroke(
                Color.web("#DDE1E8"), BorderStrokeStyle.SOLID,
                new CornerRadii(18), BorderStroke.THIN)));
        card.setEffect(new DropShadow(22, 0, 8, Color.rgb(40, 59, 98, 0.12)));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web("#344B75"));

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Segoe UI", 12));
        descLabel.setTextFill(Color.web("#697386"));
        descLabel.setWrapText(true);
        descLabel.setTextAlignment(TextAlignment.CENTER);
        descLabel.setMaxWidth(210);

        actionButton.setMaxWidth(Double.MAX_VALUE);
        actionButton.setOnAction(e -> onEnter.run());

        card.getChildren().addAll(Components.iconBadge(glyph), titleLabel, descLabel, actionButton);
        return card;
    }
}
