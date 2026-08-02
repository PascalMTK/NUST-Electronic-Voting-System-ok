package Implementation.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a JDBC connection to the local {@code voting_system} MySQL/MariaDB database (XAMPP, no password). */
public final class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/voting_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
