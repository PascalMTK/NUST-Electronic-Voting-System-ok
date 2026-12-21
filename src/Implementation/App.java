package Implementation;

import Implementation.data.SchemaUpdater;
import Implementation.ui.Dialogs;
import Implementation.ui.Nav;
import java.sql.SQLException;
import Implementation.views.HomeView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point for the NUST Electronic Voting System JavaFX application.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("NUST Electronic Voting System");
        primaryStage.setMinWidth(360);
        primaryStage.setMinHeight(600);
        Nav.init(primaryStage);
        Nav.show(new HomeView().getRoot());
        primaryStage.show();

        try {
            SchemaUpdater.apply();
        } catch (SQLException e) {
            Dialogs.error("Could not connect to the voting database. Make sure MySQL (XAMPP) is running.\n\n"
                    + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
