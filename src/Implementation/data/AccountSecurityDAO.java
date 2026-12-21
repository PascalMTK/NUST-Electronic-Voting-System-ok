package Implementation.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Password and recovery-question operations shared by student and candidate
 * accounts: verify the current password, change it, set a recovery question,
 * and the "forgot password" flow (look up the question, check the answer,
 * reset the password).
 */
public final class AccountSecurityDAO {

    private final AccountType type;

    public AccountSecurityDAO(AccountType type) {
        this.type = type;
    }

    public boolean exists(String studentNumber) throws SQLException {
        String sql = "SELECT 1 FROM " + type.table() + " WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean verifyPassword(String studentNumber, String plainPassword) throws SQLException {
        String sql = "SELECT password_hash FROM " + type.table() + " WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getString(1).equals(PasswordUtil.hash(plainPassword));
            }
        }
    }

    /** The account's recovery question, or empty if the account doesn't exist or never set one. */
    public Optional<String> findSecurityQuestion(String studentNumber) throws SQLException {
        String sql = "SELECT security_question FROM " + type.table() + " WHERE student_number = ? "
                + "AND security_question IS NOT NULL AND security_answer_hash IS NOT NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.ofNullable(rs.getString(1)) : Optional.empty();
            }
        }
    }

    public boolean hasSecurityQuestion(String studentNumber) throws SQLException {
        return findSecurityQuestion(studentNumber).isPresent();
    }

    public boolean verifySecurityAnswer(String studentNumber, String answer) throws SQLException {
        String sql = "SELECT security_answer_hash FROM " + type.table() + " WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next() || rs.getString(1) == null) {
                    return false;
                }
                return rs.getString(1).equals(PasswordUtil.hashAnswer(studentNumber, answer));
            }
        }
    }

    public void setSecurityQuestion(String studentNumber, String question, String answer) throws SQLException {
        String sql = "UPDATE " + type.table() + " SET security_question = ?, security_answer_hash = ? WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, question);
            stmt.setString(2, PasswordUtil.hashAnswer(studentNumber, answer));
            stmt.setString(3, studentNumber);
            stmt.executeUpdate();
        }
    }

    /** Returns true if a matching account was found and its password updated. */
    public boolean updatePassword(String studentNumber, String newPlainPassword) throws SQLException {
        String sql = "UPDATE " + type.table() + " SET password_hash = ? WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, PasswordUtil.hash(newPlainPassword));
            stmt.setString(2, studentNumber);
            return stmt.executeUpdate() > 0;
        }
    }
}
