package Implementation.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Records votes transactionally, enforcing one vote per student per election. */
public final class VoteDAO {

    /**
     * Casts a vote for the given student in the given election, enforcing one
     * vote per student per election. Returns false (no vote recorded) if the
     * student has already voted in this election.
     */
    public boolean castVote(String studentNumber, int candidateId, int electionId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement check = conn.prepareStatement(
                        "SELECT 1 FROM votes WHERE student_number = ? AND election_id = ? FOR UPDATE")) {
                    check.setString(1, studentNumber);
                    check.setInt(2, electionId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement insertVote = conn.prepareStatement(
                        "INSERT INTO votes (student_number, candidate_id, election_id) VALUES (?, ?, ?)")) {
                    insertVote.setString(1, studentNumber);
                    insertVote.setInt(2, candidateId);
                    insertVote.setInt(3, electionId);
                    insertVote.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Total votes ever cast across all elections, for the admin dashboard. */
    public int countAll() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM votes");
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
