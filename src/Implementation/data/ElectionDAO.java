package Implementation.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Creates elections and toggles their ACTIVE/CLOSED status. */
public final class ElectionDAO {

    /** Admin creates a new election/vote type (e.g. "SRC Election", "Class Representative"). */
    public int create(String name, String description) throws SQLException {
        String sql = "INSERT INTO elections (name, description, status) VALUES (?, ?, 'ACTIVE')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void setStatus(int electionId, String status) throws SQLException {
        String sql = "UPDATE elections SET status = ? WHERE election_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, electionId);
            stmt.executeUpdate();
        }
    }

    public Optional<Election> findById(int electionId) throws SQLException {
        String sql = "SELECT election_id, name, description, status FROM elections WHERE election_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, electionId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Election> listActive() throws SQLException {
        return list("SELECT election_id, name, description, status FROM elections WHERE status = 'ACTIVE' ORDER BY election_id");
    }

    public List<Election> listAll() throws SQLException {
        return list("SELECT election_id, name, description, status FROM elections ORDER BY election_id");
    }

    /** Closed elections, most recently closed first, for the admin's election history screen. */
    public List<Election> listClosed() throws SQLException {
        return list("SELECT election_id, name, description, status FROM elections "
                + "WHERE status = 'CLOSED' ORDER BY election_id DESC");
    }

    private List<Election> list(String sql) throws SQLException {
        List<Election> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    private Election map(ResultSet rs) throws SQLException {
        return new Election(
                rs.getInt("election_id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("status"));
    }
}
