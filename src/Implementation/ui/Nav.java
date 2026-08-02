package Implementation.ui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Keeps a single Stage/Scene for the whole app and swaps the root node to
 * move between screens, instead of opening a new window per screen.
 */
public final class Nav {

    private static Stage stage;

    private Nav() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void show(Parent root) {
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1100, 760);
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }
}
