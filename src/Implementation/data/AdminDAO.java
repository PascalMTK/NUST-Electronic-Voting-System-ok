package Implementation.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Checks admin login credentials against the {@code admins} table. */
public final class AdminDAO {

    public boolean authenticate(String firstName, String lastName, String password) throws SQLException {
        String sql = "SELECT password_hash FROM admins WHERE first_name = ? AND last_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                return rs.getString("password_hash").equals(PasswordUtil.hash(password));
            }
        }
    }
}
