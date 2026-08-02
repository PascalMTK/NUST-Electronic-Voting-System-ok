package Implementation.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Registers/authenticates students and checks per-election voting status. */
public final class StudentDAO {

    public boolean exists(String studentNumber) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void register(String studentNumber, String firstName, String lastName, String plainPassword) throws SQLException {
        String sql = "INSERT INTO students (student_number, first_name, last_name, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.setString(4, PasswordUtil.hash(plainPassword));
            stmt.executeUpdate();
        }
    }

    public boolean authenticate(String studentNumber, String plainPassword) throws SQLException {
        String sql = "SELECT password_hash FROM students WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                return rs.getString("password_hash").equals(PasswordUtil.hash(plainPassword));
            }
        }
    }

    /** Whether this student has already voted in the given election specifically. */
    public boolean hasVotedIn(String studentNumber, int electionId) throws SQLException {
        String sql = "SELECT 1 FROM votes WHERE student_number = ? AND election_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            stmt.setInt(2, electionId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Total number of registered students, used to estimate turnout in election statistics. */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
