package Implementation.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Registers, authenticates and looks up candidates, scoped per election. */
public final class CandidateDAO {

    private static final String SELECT_BASE =
            "SELECT c.candidate_id, c.student_number, c.name, c.bio, c.position, c.course, "
            + "c.year_of_study, c.slogan, c.photo_path, c.status, c.election_id, e.name AS election_name, "
            + "COUNT(v.vote_id) AS votes "
            + "FROM candidates c "
            + "JOIN elections e ON e.election_id = c.election_id "
            + "LEFT JOIN votes v ON v.candidate_id = c.candidate_id ";
    private static final String GROUP_BY =
            "GROUP BY c.candidate_id, c.student_number, c.name, c.bio, c.position, c.course, "
            + "c.year_of_study, c.slogan, c.photo_path, c.status, c.election_id, e.name ";

    /** Self-service candidate registration for a specific election. New candidates start out PENDING admin approval. */
    public void register(String studentNumber, String password, String name, String position,
                          String course, String yearOfStudy, String slogan, String bio, String photoPath,
                          int electionId, String securityQuestion, String securityAnswer) throws SQLException {
        String sql = "INSERT INTO candidates "
                + "(student_number, password_hash, name, position, course, year_of_study, slogan, bio, photo_path, election_id, "
                + "security_question, security_answer_hash, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            stmt.setString(2, PasswordUtil.hash(password));
            stmt.setString(3, name);
            stmt.setString(4, position);
            stmt.setString(5, course);
            stmt.setString(6, yearOfStudy);
            stmt.setString(7, slogan);
            stmt.setString(8, bio);
            stmt.setString(9, photoPath);
            stmt.setInt(10, electionId);
            stmt.setString(11, securityQuestion);
            stmt.setString(12, PasswordUtil.hashAnswer(studentNumber, securityAnswer));
            stmt.executeUpdate();
        }
    }

    public boolean exists(String studentNumber) throws SQLException {
        String sql = "SELECT 1 FROM candidates WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean authenticate(String studentNumber, String password) throws SQLException {
        String sql = "SELECT password_hash FROM candidates WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                return rs.getString("password_hash").equals(PasswordUtil.hash(password));
            }
        }
    }

    public Optional<Candidate> findByStudentNumber(String studentNumber) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.student_number = ? " + GROUP_BY;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** Candidate self-service profile update (bio, photo and campaign details). Name/login/election stay fixed. */
    public void updateProfile(int candidateId, String bio, String position, String course,
                               String yearOfStudy, String slogan, String photoPath) throws SQLException {
        String sql = "UPDATE candidates SET bio = ?, position = ?, course = ?, year_of_study = ?, "
                + "slogan = ?, photo_path = ? WHERE candidate_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bio);
            stmt.setString(2, position);
            stmt.setString(3, course);
            stmt.setString(4, yearOfStudy);
            stmt.setString(5, slogan);
            stmt.setString(6, photoPath);
            stmt.setInt(7, candidateId);
            stmt.executeUpdate();
        }
    }

    public void setStatus(int candidateId, String status) throws SQLException {
        String sql = "UPDATE candidates SET status = ? WHERE candidate_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, candidateId);
            stmt.executeUpdate();
        }
    }

    /** Only approved candidates in the given election are visible to voters. */
    public List<Candidate> listApprovedForElection(int electionId) throws SQLException {
        return listWithParam(SELECT_BASE + "WHERE c.status = 'APPROVED' AND c.election_id = ? " + GROUP_BY + "ORDER BY c.candidate_id", electionId);
    }

    public List<Candidate> listPending() throws SQLException {
        return list(SELECT_BASE + "WHERE c.status = 'PENDING' " + GROUP_BY + "ORDER BY c.candidate_id");
    }

    /** Everything, for the admin candidate manager (approved, pending and rejected, across all elections). */
    public List<Candidate> listAll() throws SQLException {
        return list(SELECT_BASE + GROUP_BY + "ORDER BY c.candidate_id");
    }

    private List<Candidate> listWithParam(String sql, int param) throws SQLException {
        List<Candidate> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, param);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    private List<Candidate> list(String sql) throws SQLException {
        List<Candidate> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    private Candidate map(ResultSet rs) throws SQLException {
        return new Candidate(
                rs.getInt("candidate_id"),
                rs.getString("student_number"),
                rs.getString("name"),
                rs.getString("bio"),
                rs.getString("position"),
                rs.getString("course"),
                rs.getString("year_of_study"),
                rs.getString("slogan"),
                rs.getString("photo_path"),
                rs.getString("status"),
                rs.getInt("votes"),
                rs.getInt("election_id"),
                rs.getString("election_name"));
    }

    public void deleteCandidates(List<Integer> candidateIds) throws SQLException {
        if (candidateIds.isEmpty()) {
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement deleteVotes = conn.prepareStatement("DELETE FROM votes WHERE candidate_id = ?");
                 PreparedStatement deleteCandidate = conn.prepareStatement("DELETE FROM candidates WHERE candidate_id = ?")) {
                for (int id : candidateIds) {
                    deleteVotes.setInt(1, id);
                    deleteVotes.executeUpdate();
                    deleteCandidate.setInt(1, id);
                    deleteCandidate.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
