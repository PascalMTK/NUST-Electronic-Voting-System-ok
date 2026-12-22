package Implementation.ui;

import Implementation.data.Candidate;
import java.io.File;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/**
 * Reusable, theme-aware building blocks shared by every screen: the NUST
 * header banner, styled buttons, form cards and the candidate photo card.
 * Pure Java/JavaFX styling (no external stylesheet).
 */
public final class Components {

    private Components() {
    }

    // ----- Palette -----------------------------------------------------
    public static final Color NAVY = Color.web("#1F4E8C");
    public static final Color NAVY_DARK = Color.web("#263858");
    public static final Color SLATE = Color.web("#344B75");
    public static final Color SLATE_BORDER = Color.web("#52698F");
    public static final Color GOLD = Color.web("#D9AD52");
    public static final Color GOLD_HOVER = Color.web("#E4BE6E");
    public static final Color GOLD_DARK = Color.web("#A97A24");
    public static final Color GOLD_PALE = Color.web("#F5EBD4");
    public static final Color GREEN = Color.web("#438264");
    public static final Color GREEN_HOVER = Color.web("#529273");
    public static final Color RED = Color.web("#B65A63");
    public static final Color RED_HOVER = Color.web("#C66B74");
    public static final Color BACKGROUND = Color.web("#F7F8FA");
    public static final Color CARD_BORDER = Color.web("#DDE1E8");
    public static final Color FIELD_BORDER = Color.web("#D5DAE3");
    public static final Color TEXT_DARK = Color.web("#303541");
    public static final Color TEXT_MUTED = Color.web("#697386");
    public static final Color NEUTRAL_HOVER = Color.web("#EEF2F7");

    private static final String FONT_FAMILY = "Segoe UI";

    // ----- Text field / area chrome -------------------------------------

    /** Restricts a text field to digits only (e.g. student numbers) — non-digit input is rejected as it's typed. */
    public static void digitsOnly(TextField field) {
        field.setTextFormatter(new javafx.scene.control.TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d*") ? change : null));
    }

    private static final CornerRadii FIELD_RADII = new CornerRadii(8);
    private static final Color FIELD_BACKGROUND = Color.web("#FBFCFD");

    private static Border fieldBorder(boolean focused) {
        Color color = focused ? GOLD : FIELD_BORDER;
        double width = focused ? 2 : 1.3;
        return new Border(new BorderStroke(color, BorderStrokeStyle.SOLID, FIELD_RADII, new BorderWidths(width)));
    }

    private static void applyInputChrome(javafx.scene.control.Control control) {
        control.setBackground(new Background(new BackgroundFill(FIELD_BACKGROUND, FIELD_RADII, Insets.EMPTY)));
        control.setBorder(fieldBorder(false));
        control.setPadding(new Insets(9, 10, 9, 10));
        control.setMinHeight(38);
        control.focusedProperty().addListener((obs, was, isNow) -> control.setBorder(fieldBorder(isNow)));
    }

    /**
     * Gives a text field/area a clearly visible border, comfortable padding,
     * a matching font and a gold highlight while focused, so it stands out
     * as an editable field rather than blending into the page.
     */
    public static <T extends javafx.scene.control.TextInputControl> T styleInput(T control) {
        control.setFont(Font.font(FONT_FAMILY, 14));
        applyInputChrome(control);
        return control;
    }

    /** Same visible chrome as {@link #styleInput(javafx.scene.control.TextInputControl)}, for non-text controls like ComboBox. */
    public static <T extends javafx.scene.control.Control> T styleInput(T control) {
        applyInputChrome(control);
        return control;
    }

    public static TextField styled(TextField field) {
        return styleInput(field);
    }

    public static PasswordField styled(PasswordField field) {
        return styleInput(field);
    }

    public static TextArea styled(TextArea area) {
        return styleInput(area);
    }

    // ----- Labels --------------------------------------------------------
    // Each role has both a factory (build a new styled Label) and an "apply"
    // mutator (style an existing Label in place) for convenience.

    public static void applyPageTitle(Label label) {
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 28));
        label.setTextFill(SLATE);
    }

    public static Label pageTitle(String text) {
        Label label = new Label(text);
        applyPageTitle(label);
        return label;
    }

    public static void applyPageSubtitle(Label label) {
        label.setFont(Font.font(FONT_FAMILY, 14));
        label.setTextFill(TEXT_MUTED);
    }

    public static Label pageSubtitle(String text) {
        Label label = new Label(text);
        applyPageSubtitle(label);
        return label;
    }

    public static void applyMuted(Label label) {
        label.setFont(Font.font(FONT_FAMILY, 12));
        label.setTextFill(TEXT_MUTED);
    }

    public static Label muted(String text) {
        Label label = new Label(text);
        applyMuted(label);
        return label;
    }

    public static void applyFieldLabel(Label label) {
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 13));
        label.setTextFill(TEXT_DARK);
    }

    public static Label fieldLabel(String text) {
        Label label = new Label(text);
        applyFieldLabel(label);
        return label;
    }

    public static void applySectionLabel(Label label) {
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 15));
        label.setTextFill(GOLD_DARK);
    }

    public static Label sectionLabel(String text) {
        Label label = new Label(text);
        applySectionLabel(label);
        return label;
    }

    public static void applyFormCardTitle(Label label) {
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 20));
        label.setTextFill(SLATE);
    }

    public static Label formCardTitle(String text) {
        Label label = new Label(text);
        applyFormCardTitle(label);
        return label;
    }

    public static void applyCardTitle(Label label) {
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 16));
        label.setTextFill(TEXT_DARK);
    }

    public static void applyCardBio(Label label) {
        label.setFont(Font.font(FONT_FAMILY, 11));
        label.setTextFill(TEXT_MUTED);
    }

    public static void applyLeadingBadge(Label label) {
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
        label.setTextFill(GREEN);
    }

    public static Label leadingBadge(String text) {
        Label label = new Label(text);
        applyLeadingBadge(label);
        return label;
    }

    public static void applyWarningText(Label label) {
        label.setFont(Font.font(FONT_FAMILY, 12));
        label.setTextFill(RED);
    }

    public static Label warningText(String text) {
        Label label = new Label(text);
        applyWarningText(label);
        return label;
    }

    public static void applyCardFooter(Label label) {
        label.setFont(Font.font(FONT_FAMILY, 12));
        label.setTextFill(TEXT_DARK);
    }

    public static Label statusLabel(String text, Color color) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
        label.setTextFill(color);
        return label;
    }

    /** A thin horizontal rule used to separate form sections. */
    public static Region divider() {
        Region line = new Region();
        line.setBackground(new Background(new BackgroundFill(CARD_BORDER, CornerRadii.EMPTY, Insets.EMPTY)));
        line.setPrefHeight(1);
        line.setMaxWidth(Double.MAX_VALUE);
        return line;
    }

    // ----- Header ----------------------------------------------------------

    public static Node header(String title) {
        return header(title, null);
    }

    private static final double HEADER_COMPACT_BREAKPOINT = 650;

    public static Node header(String title, String subtitle) {
        BorderPane bar = new BorderPane();
        bar.setBackground(new Background(new BackgroundFill(NAVY, CornerRadii.EMPTY, Insets.EMPTY)));

        ImageView logo = new ImageView();
        var resource = Components.class.getResource("/Prototype/nust_logo.png");
        if (resource != null) {
            logo.setImage(new Image(resource.toExternalForm()));
            logo.setPreserveRatio(true);
        }
        bar.setLeft(logo);

        Label titleLabel = new Label(title);
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setWrapText(true);
        titleLabel.setTextAlignment(TextAlignment.RIGHT);

        Label subtitleLabel = null;
        VBox titleBlock = new VBox(4, titleLabel);
        titleBlock.setAlignment(Pos.CENTER_RIGHT);
        if (subtitle != null) {
            subtitleLabel = new Label(subtitle);
            subtitleLabel.setTextFill(Color.web("#E2BB68"));
            subtitleLabel.setWrapText(true);
            subtitleLabel.setTextAlignment(TextAlignment.RIGHT);
            titleBlock.getChildren().add(subtitleLabel);
        }
        bar.setRight(titleBlock);
        BorderPane.setAlignment(titleBlock, Pos.CENTER_RIGHT);

        // Pure-Java equivalent of a CSS media query: re-derive sizes whenever the
        // header's actual width changes, so it degrades gracefully down to phone
        // widths instead of the fixed-size logo/title overflowing the window.
        Label finalSubtitleLabel = subtitleLabel;
        Runnable applySizing = () -> {
            boolean compact = bar.getWidth() > 0 && bar.getWidth() < HEADER_COMPACT_BREAKPOINT;
            double logoHeight = compact ? 34 : 56;
            double titleSize = compact ? 17 : 26;
            double subtitleSize = compact ? 10 : 13;
            double padH = compact ? 14 : 30;
            double padV = compact ? 10 : 18;

            logo.setFitHeight(logoHeight);
            titleLabel.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, titleSize));
            bar.setPadding(new Insets(padV, padH, padV, padH));

            double available = bar.getWidth() > 0
                    ? Math.max(110, bar.getWidth() - logoHeight - padH * 2 - 20)
                    : 600;
            titleLabel.setMaxWidth(available);
            if (finalSubtitleLabel != null) {
                finalSubtitleLabel.setFont(Font.font(FONT_FAMILY, subtitleSize));
                finalSubtitleLabel.setMaxWidth(available);
                boolean showSubtitle = bar.getWidth() == 0 || bar.getWidth() >= 340;
                finalSubtitleLabel.setVisible(showSubtitle);
                finalSubtitleLabel.setManaged(showSubtitle);
            }
        };
        bar.widthProperty().addListener((obs, oldW, newW) -> applySizing.run());
        applySizing.run();

        return bar;
    }

    // ----- Buttons -----------------------------------------------------

    public static Button primaryButton(String text) {
        return button(text, GOLD, GOLD_HOVER, NAVY_DARK, null);
    }

    public static Button successButton(String text) {
        return button(text, GREEN, GREEN_HOVER, Color.WHITE, null);
    }

    public static Button dangerButton(String text) {
        return button(text, RED, RED_HOVER, Color.WHITE, null);
    }

    public static Button neutralButton(String text) {
        return button(text, Color.WHITE, NEUTRAL_HOVER, SLATE, SLATE_BORDER);
    }

    public static Button infoButton(String text) {
        return button(text, SLATE, NAVY, Color.WHITE, null);
    }

    private static Button button(String text, Color background, Color hoverBackground, Color textFill, Color borderColor) {
        Button button = new Button(text);
        button.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 14));
        button.setTextFill(textFill);
        button.setPadding(new Insets(12, 30, 12, 30));
        button.setCursor(Cursor.HAND);
        CornerRadii radii = new CornerRadii(6);
        button.setBackground(new Background(new BackgroundFill(background, radii, Insets.EMPTY)));
        if (borderColor != null) {
            button.setBorder(new Border(new BorderStroke(borderColor, BorderStrokeStyle.SOLID, radii, new BorderWidths(2))));
        }
        button.setOnMouseEntered(e -> button.setBackground(new Background(new BackgroundFill(hoverBackground, radii, Insets.EMPTY))));
        button.setOnMouseExited(e -> button.setBackground(new Background(new BackgroundFill(background, radii, Insets.EMPTY))));
        return button;
    }

    // ----- Cards / form panels -------------------------------------------

    private static final CornerRadii CARD_RADII = new CornerRadii(14);
    private static final CornerRadii FORM_CARD_RADII = new CornerRadii(16);

    /** Applies the standard white "card" chrome (background, border, shadow) to any region. */
    public static void styleCard(Region region) {
        region.setBackground(new Background(new BackgroundFill(Color.WHITE, CARD_RADII, Insets.EMPTY)));
        region.setBorder(new Border(new BorderStroke(CARD_BORDER, BorderStrokeStyle.SOLID, CARD_RADII, BorderWidths.DEFAULT)));
        region.setEffect(new DropShadow(10, 0, 3, Color.rgb(20, 20, 60, 0.08)));
        region.setCursor(Cursor.HAND);
    }

    /** Applies the standard white "form card" chrome (larger radius/shadow) used by login and registration screens. */
    public static void styleFormCard(Region region) {
        region.setBackground(new Background(new BackgroundFill(Color.WHITE, FORM_CARD_RADII, Insets.EMPTY)));
        region.setBorder(new Border(new BorderStroke(CARD_BORDER, BorderStrokeStyle.SOLID, FORM_CARD_RADII, BorderWidths.DEFAULT)));
        region.setEffect(new DropShadow(18, 0, 6, Color.rgb(20, 20, 60, 0.10)));
        // A StackPane otherwise stretches form cards to the full screen height.
        // Keep each panel at the natural height required by its content.
        region.setMaxHeight(Region.USE_PREF_SIZE);
    }

    /** Highlights or un-highlights a card built with {@link #styleCard}, e.g. when selected for voting/deletion. */
    public static void setCardSelected(Region region, boolean selected) {
        Color border = selected ? GOLD : CARD_BORDER;
        double width = selected ? 3 : 1;
        region.setBorder(new Border(new BorderStroke(border, BorderStrokeStyle.SOLID, CARD_RADII, new BorderWidths(width))));
        region.setBackground(new Background(new BackgroundFill(
                selected ? Color.web("#FFFCF5") : Color.WHITE, CARD_RADII, Insets.EMPTY)));
        region.setEffect(new DropShadow(
                selected ? 18 : 10, 0, selected ? 5 : 3,
                selected ? Color.rgb(169, 122, 36, 0.20) : Color.rgb(20, 20, 60, 0.08)));
    }

    /** A round navy badge with a white icon/emoji, used atop login and registration cards. */
    public static StackPane iconBadge(String glyph) {
        return iconBadge(glyph, 72);
    }

    /** Same badge, at a caller-chosen size (e.g. a smaller one on compact login panels). */
    public static StackPane iconBadge(String glyph, double size) {
        Circle circle = new Circle(size / 2, SLATE);
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(3);
        circle.setEffect(new DropShadow(8, Color.rgb(20, 20, 60, 0.25)));
        Label icon = new Label(glyph);
        icon.setFont(Font.font(size * 0.42));
        icon.setTextFill(Color.WHITE);
        StackPane badge = new StackPane(circle, icon);
        badge.setMaxSize(size, size);
        return badge;
    }

    /** A circular portrait that falls back to a monogram avatar, optionally clickable to edit. */
    public static final class PhotoView extends StackPane {

        private final double size;
        private final Circle background = new Circle();
        private final Label initials = new Label();
        private final ImageView imageView = new ImageView();
        private final Circle ring = new Circle();
        private StackPane editBadge;

        public PhotoView(double size) {
            this.size = size;
            setPrefSize(size, size);
            setMinSize(size, size);
            setMaxSize(size, size);
            setEffect(new DropShadow(10, Color.rgb(20, 20, 60, 0.25)));

            background.setRadius(size / 2);
            background.setFill(SLATE);

            initials.setTextFill(GOLD);
            initials.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, size * 0.32));

            imageView.setFitWidth(size);
            imageView.setFitHeight(size);
            imageView.setPreserveRatio(false);
            Circle clip = new Circle(size / 2, size / 2, size / 2);
            imageView.setClip(clip);

            ring.setRadius(size / 2 - 1.5);
            ring.setFill(Color.TRANSPARENT);
            ring.setStroke(Color.WHITE);
            ring.setStrokeWidth(3);
            ring.setMouseTransparent(true);

            getChildren().addAll(background, initials, ring);
        }

        public void update(String photoPath, String name) {
            getChildren().setAll(background, initials);
            initials.setText(computeInitials(name));

            if (photoPath != null && !photoPath.isBlank()) {
                File file = new File(photoPath);
                if (file.exists()) {
                    try {
                        Image image = new Image(file.toURI().toString(), size, size, false, true, false);
                        if (!image.isError()) {
                            imageView.setImage(image);
                            getChildren().setAll(imageView);
                        }
                    } catch (Exception ignored) {
                        // fall back to initials avatar
                    }
                }
            }
            getChildren().add(ring);
            if (editBadge != null) {
                getChildren().add(editBadge);
            }
        }

        /** Turns this portrait into a clickable control with a small "edit" badge, running {@code onClick} on click. */
        public PhotoView makeEditable(Runnable onClick) {
            setCursor(Cursor.HAND);
            setOnMouseClicked(e -> onClick.run());

            double badgeSize = Math.max(28, size * 0.3);
            Circle badgeBg = new Circle(badgeSize / 2, GOLD);
            badgeBg.setStroke(Color.WHITE);
            badgeBg.setStrokeWidth(2);
            Label icon = new Label("✎");
            icon.setFont(Font.font(badgeSize * 0.5));
            icon.setTextFill(NAVY_DARK);
            editBadge = new StackPane(badgeBg, icon);
            editBadge.setMaxSize(badgeSize, badgeSize);
            editBadge.setMouseTransparent(true);
            StackPane.setAlignment(editBadge, Pos.BOTTOM_RIGHT);
            editBadge.setTranslateX(-2);
            editBadge.setTranslateY(-2);

            getChildren().add(editBadge);
            return this;
        }

        private String computeInitials(String name) {
            if (name == null || name.isBlank()) {
                return "?";
            }
            String[] parts = name.trim().split("\\s+");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(2, parts.length); i++) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
            return sb.toString();
        }
    }

    private static final double CANDIDATE_CARD_WIDTH = 300;

    /** A candidate photo card; `footer` is whatever control the caller needs (select, checkbox, results bar...). */
    public static VBox candidateCard(Candidate candidate, Node footer) {
        VBox card = new VBox(10);
        styleCard(card);
        card.setPadding(new Insets(22, 22, 20, 22));
        card.setAlignment(Pos.TOP_CENTER);
        card.setPrefWidth(CANDIDATE_CARD_WIDTH);
        card.setMaxWidth(CANDIDATE_CARD_WIDTH);
        card.setMinHeight(410);

        if (isFilled(candidate.getPosition())) {
            Label position = new Label(candidate.getPosition().toUpperCase());
            position.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
            position.setTextFill(GOLD_DARK);
            position.setBackground(new Background(new BackgroundFill(GOLD_PALE, new CornerRadii(12), Insets.EMPTY)));
            position.setPadding(new Insets(5, 14, 5, 14));
            card.getChildren().add(position);
        }

        PhotoView photo = new PhotoView(128);
        photo.update(candidate.getPhotoPath(), candidate.getName());
        VBox.setMargin(photo, new Insets(3, 0, 2, 0));

        Label name = new Label(candidate.getName());
        name.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 18));
        name.setTextFill(TEXT_DARK);
        name.setWrapText(true);
        name.setTextAlignment(TextAlignment.CENTER);

        card.getChildren().addAll(photo, name);

        if (isFilled(candidate.getElectionName())) {
            Label election = cardMeta(candidate.getElectionName());
            card.getChildren().add(election);
        }

        if (isFilled(candidate.getCourse()) || isFilled(candidate.getYearOfStudy())) {
            String line = String.join(" • ",
                    java.util.stream.Stream.of(candidate.getCourse(), candidate.getYearOfStudy())
                            .filter(Components::isFilled).toList());
            Label academic = cardMeta(line);
            academic.setFont(Font.font(FONT_FAMILY, FontWeight.SEMI_BOLD, 12));
            card.getChildren().add(academic);
        }

        if (isFilled(candidate.getSlogan())) {
            Label slogan = new Label("“" + candidate.getSlogan() + "”");
            slogan.setFont(Font.font(FONT_FAMILY, javafx.scene.text.FontPosture.ITALIC, 12));
            slogan.setTextFill(SLATE);
            slogan.setWrapText(true);
            slogan.setTextAlignment(TextAlignment.CENTER);
            VBox.setMargin(slogan, new Insets(2, 0, 0, 0));
            card.getChildren().add(slogan);
        }

        Region detailsDivider = divider();
        VBox.setMargin(detailsDivider, new Insets(4, 0, 2, 0));
        card.getChildren().add(detailsDivider);

        Text bio = new Text(shorten(candidate.getBio()));
        bio.setFont(Font.font(FONT_FAMILY, 12));
        bio.setFill(TEXT_MUTED);
        bio.setTextAlignment(TextAlignment.CENTER);
        bio.setWrappingWidth(CANDIDATE_CARD_WIDTH - 2 * 22);
        card.getChildren().add(bio);

        String tooltipText = candidate.getBio() != null && !candidate.getBio().isBlank() ? candidate.getBio() : null;
        if (tooltipText != null) {
            javafx.scene.control.Tooltip.install(card, new javafx.scene.control.Tooltip(tooltipText));
        }

        if (footer != null) {
            Region flexibleSpace = new Region();
            VBox.setVgrow(flexibleSpace, javafx.scene.layout.Priority.ALWAYS);
            card.getChildren().add(flexibleSpace);
            Region footerDivider = divider();
            VBox.setMargin(footerDivider, new Insets(6, 0, 2, 0));
            card.getChildren().add(footerDivider);
            card.getChildren().add(footer);
        }
        return card;
    }

    private static Label cardMeta(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, 11));
        label.setTextFill(TEXT_MUTED);
        label.setWrapText(true);
        label.setTextAlignment(TextAlignment.CENTER);
        return label;
    }

    public static Label cardFooter(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, 12));
        label.setTextFill(TEXT_DARK);
        return label;
    }

    private static boolean isFilled(String value) {
        return value != null && !value.isBlank();
    }

    private static String shorten(String bio) {
        if (bio == null || bio.isBlank()) {
            return "No bio provided.";
        }
        return bio.length() > 90 ? bio.substring(0, 87) + "..." : bio;
    }

    public static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, javafx.scene.layout.Priority.ALWAYS);
        return region;
    }

    /**
     * Clears a ScrollPane's own background and its internal viewport
     * background so a page background image can show through it, using
     * Background.EMPTY rather than an inline stylesheet string.
     */
    public static void transparentScrollPane(javafx.scene.control.ScrollPane pane) {
        pane.setBackground(Background.EMPTY);
        Runnable clearViewport = () -> {
            Node viewport = pane.lookup(".viewport");
            if (viewport instanceof Region region) {
                region.setBackground(Background.EMPTY);
            }
        };
        // The viewport child does not exist until the skin is created, which
        // only happens once the pane is attached to a live scene, so a plain
        // lookup() right after construction always misses it.
        pane.skinProperty().addListener((obs, old, skin) -> {
            if (skin != null) {
                javafx.application.Platform.runLater(clearViewport);
            }
        });
        pane.applyCss();
        clearViewport.run();
    }

    /** Places a softly faded photograph behind a screen without reducing the opacity of its controls. */
    public static Parent withBackground(Parent content, String resourcePath, double opacity) {
        StackPane layer = new StackPane();
        layer.setBackground(new Background(new BackgroundFill(BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));

        var resource = Components.class.getResource(resourcePath);
        if (resource != null) {
            ImageView background = new ImageView(new Image(resource.toExternalForm(), true));
            background.setPreserveRatio(false);
            background.setOpacity(opacity);
            background.fitWidthProperty().bind(layer.widthProperty());
            background.fitHeightProperty().bind(layer.heightProperty());
            background.setMouseTransparent(true);
            layer.getChildren().add(background);
        }

        layer.getChildren().add(content);
        return layer;
    }

    // ----- Password strength / pills / banners ---------------------------

    /**
     * A four-segment strength bar with a "Weak / Fair / Good / Strong" label
     * that updates live as the user types into the given password field.
     */
    public static VBox passwordStrengthMeter(javafx.scene.control.TextInputControl field, double width) {
        HBox segments = new HBox(5);
        segments.setMaxWidth(width);
        Region[] bars = new Region[4];
        for (int i = 0; i < bars.length; i++) {
            Region bar = new Region();
            bar.setPrefHeight(6);
            bar.setPrefWidth((width - 15) / 4);
            HBox.setHgrow(bar, javafx.scene.layout.Priority.ALWAYS);
            bars[i] = bar;
            segments.getChildren().add(bar);
        }

        Label label = new Label();
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
        Label hint = new Label("Use " + Implementation.data.PasswordUtil.MIN_LENGTH
                + "+ characters with letters and numbers.");
        hint.setFont(Font.font(FONT_FAMILY, 11));
        hint.setTextFill(TEXT_MUTED);
        HBox caption = new HBox(6, label, spacer(), hint);
        caption.setMaxWidth(width);

        Runnable refresh = () -> {
            int score = Implementation.data.PasswordUtil.strength(field.getText());
            Color[] colors = {CARD_BORDER, RED, GOLD, Color.web("#6FA37F"), GREEN};
            String[] names = {"", "Weak", "Fair", "Good", "Strong"};
            for (int i = 0; i < bars.length; i++) {
                Color c = i < score ? colors[score] : CARD_BORDER;
                bars[i].setBackground(new Background(new BackgroundFill(c, new CornerRadii(3), Insets.EMPTY)));
            }
            label.setText(names[score]);
            label.setTextFill(colors[score]);
        };
        field.textProperty().addListener((obs, o, n) -> refresh.run());
        refresh.run();

        VBox box = new VBox(4, segments, caption);
        box.setMaxWidth(width);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /** A small rounded status pill, e.g. "OPEN" or "VOTED". */
    public static Label pill(String text, Color textColor, Color backgroundColor) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
        label.setTextFill(textColor);
        label.setPadding(new Insets(3, 10, 3, 10));
        label.setBackground(new Background(new BackgroundFill(backgroundColor, new CornerRadii(20), Insets.EMPTY)));
        return label;
    }

    /** A pale-gold notice strip with a message and an optional action on the right. */
    public static HBox banner(String glyph, String message, Node action) {
        Label icon = new Label(glyph);
        icon.setFont(Font.font(20));
        Label text = new Label(message);
        text.setFont(Font.font(FONT_FAMILY, 13));
        text.setTextFill(TEXT_DARK);
        text.setWrapText(true);
        HBox.setHgrow(text, javafx.scene.layout.Priority.ALWAYS);
        text.setMaxWidth(Double.MAX_VALUE);

        HBox box = new HBox(12, icon, text);
        if (action != null) {
            box.getChildren().add(action);
        }
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(12, 18, 12, 18));
        CornerRadii radii = new CornerRadii(10);
        box.setBackground(new Background(new BackgroundFill(GOLD_PALE, radii, Insets.EMPTY)));
        box.setBorder(new Border(new BorderStroke(GOLD, BorderStrokeStyle.SOLID, radii, BorderWidths.DEFAULT)));
        return box;
    }

    /** A compact button for use inside banners and cards. */
    public static Button smallButton(Button button) {
        button.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        button.setPadding(new Insets(7, 16, 7, 16));
        return button;
    }

    // ----- Responsive grid / dashboard cards ------------------------------

    /**
     * A GridPane that lays the given cards out in as many equal-width columns
     * as fit (each at least {@code minCardWidth} wide), re-flowing whenever
     * its width changes. Cards in a row stretch to the same height.
     */
    public static javafx.scene.layout.GridPane responsiveGrid(java.util.List<? extends Region> cards, double minCardWidth, double gap) {
        return responsiveGrid(cards, minCardWidth, gap, cards.size());
    }

    /**
     * Like {@link #responsiveGrid(java.util.List, double, double)} but never uses
     * more than {@code maxColumns} columns, and keeps that column width even when
     * there are fewer cards, so a lone card doesn't stretch across the page.
     */
    public static javafx.scene.layout.GridPane responsiveGrid(java.util.List<? extends Region> cards, double minCardWidth,
                                                              double gap, int maxColumns) {
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(gap);
        grid.setVgap(gap);
        grid.setMaxWidth(Double.MAX_VALUE);
        int[] lastColumns = {-1};
        Runnable relayout = () -> {
            double width = grid.getWidth() > 0 ? grid.getWidth() : minCardWidth * 3;
            int columns = Math.max(1, Math.min(maxColumns, (int) ((width + gap) / (minCardWidth + gap))));
            if (columns == lastColumns[0]) {
                return;
            }
            lastColumns[0] = columns;
            grid.getChildren().clear();
            grid.getColumnConstraints().clear();
            for (int c = 0; c < columns; c++) {
                javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
                cc.setPercentWidth(100.0 / columns);
                cc.setHgrow(javafx.scene.layout.Priority.ALWAYS);
                cc.setFillWidth(true);
                grid.getColumnConstraints().add(cc);
            }
            for (int i = 0; i < cards.size(); i++) {
                Region card = cards.get(i);
                card.setMaxWidth(Double.MAX_VALUE);
                card.setMaxHeight(Double.MAX_VALUE);
                grid.add(card, i % columns, i / columns);
            }
        };
        grid.widthProperty().addListener((obs, o, n) -> relayout.run());
        relayout.run();
        return grid;
    }

    /** A dashboard statistic tile: big number, caption, coloured accent on the left. */
    public static HBox statTile(String glyph, String value, String caption, Color accent) {
        Label icon = new Label(glyph);
        icon.setFont(Font.font(20));
        StackPane iconBox = new StackPane(icon);
        iconBox.setMinSize(46, 46);
        iconBox.setMaxSize(46, 46);
        iconBox.setBackground(new Background(new BackgroundFill(
                accent.deriveColor(0, 1, 1, 0.15), new CornerRadii(12), Insets.EMPTY)));

        Label number = new Label(value);
        number.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 26));
        number.setTextFill(TEXT_DARK);
        Label text = new Label(caption);
        text.setFont(Font.font(FONT_FAMILY, 12));
        text.setTextFill(TEXT_MUTED);
        text.setWrapText(true);

        HBox tile = new HBox(14, iconBox, new VBox(0, number, text));
        tile.setAlignment(Pos.CENTER_LEFT);
        tile.setPadding(new Insets(16, 20, 16, 20));
        CornerRadii radii = new CornerRadii(14);
        tile.setBackground(new Background(new BackgroundFill(Color.WHITE, radii, Insets.EMPTY)));
        tile.setBorder(new Border(new BorderStroke(
                CARD_BORDER, CARD_BORDER, CARD_BORDER, accent,
                BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID,
                radii, new BorderWidths(1, 1, 1, 5), Insets.EMPTY)));
        tile.setEffect(new DropShadow(10, 0, 3, Color.rgb(20, 20, 60, 0.07)));
        return tile;
    }

    /** A section heading for dashboards: bold title with a muted caption beneath. */
    public static VBox sectionHeading(String title, String caption) {
        Label t = new Label(title);
        t.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 19));
        t.setTextFill(SLATE);
        VBox box = new VBox(2, t);
        if (caption != null) {
            Label c = new Label(caption);
            applyMuted(c);
            c.setWrapText(true);
            box.getChildren().add(c);
        }
        return box;
    }

    /** White dashboard panel with a coloured top accent bar. */
    public static VBox accentCard(Color accent) {
        VBox card = new VBox(10);
        CornerRadii radii = new CornerRadii(14);
        card.setBackground(new Background(new BackgroundFill(Color.WHITE, radii, Insets.EMPTY)));
        card.setBorder(new Border(new BorderStroke(
                accent, CARD_BORDER, CARD_BORDER, CARD_BORDER,
                BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID,
                radii, new BorderWidths(5, 1, 1, 1), Insets.EMPTY)));
        card.setEffect(new DropShadow(12, 0, 4, Color.rgb(20, 20, 60, 0.08)));
        card.setPadding(new Insets(20, 22, 20, 22));
        return card;
    }
}
