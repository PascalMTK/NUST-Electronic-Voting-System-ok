package Implementation.data;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

/** SHA-256 hashing plus the password rules, strength score and recovery questions used across the app. */
public final class PasswordUtil {

    public static final int MIN_LENGTH = 8;

    /** Recovery questions a user can pick from when creating an account. */
    public static final List<String> SECURITY_QUESTIONS = List.of(
            "What was the name of your first school?",
            "What is your mother's maiden name?",
            "What was the name of your first pet?",
            "In which town were you born?",
            "What is the name of your best childhood friend?",
            "What was your favourite subject in high school?");

    private static final SecureRandom RANDOM = new SecureRandom();
    // No look-alike characters (0/O, 1/l/I) so a temporary password is easy to read out.
    private static final String TEMP_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

    private PasswordUtil() {
    }

    public static String hash(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /**
     * Hashes a recovery answer, salted with the student number. Case, extra
     * spaces and surrounding punctuation are ignored so "  Windhoek " and
     * "windhoek" match.
     */
    public static String hashAnswer(String studentNumber, String answer) {
        return hash(studentNumber + ":" + normalizeAnswer(answer));
    }

    static String normalizeAnswer(String answer) {
        return answer == null ? "" : answer.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .replaceAll("^[\\p{Punct}\\s]+|[\\p{Punct}\\s]+$", "");
    }

    /** Returns a message describing what's wrong with the password, or null if it meets the rules. */
    public static String validate(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            return "Your password must be at least " + MIN_LENGTH + " characters long.";
        }
        if (!password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            return "Your password must contain both letters and numbers.";
        }
        return null;
    }

    /** A 0-4 strength score: 0 = empty/very weak, 4 = strong. */
    public static int strength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        int score = 0;
        if (password.length() >= MIN_LENGTH) {
            score++;
        }
        if (password.length() >= 12) {
            score++;
        }
        if (password.matches(".*[a-z].*") && password.matches(".*[A-Z].*")) {
            score++;
        }
        if (password.matches(".*\\d.*")) {
            score++;
        }
        if (password.matches(".*[^A-Za-z0-9].*")) {
            score++;
        }
        if (validate(password) != null) {
            score = Math.min(score, 1);
        }
        return Math.max(1, Math.min(4, score));
    }

    /** A random temporary password (letters + digits) that always passes {@link #validate}. */
    public static String generateTemporary() {
        while (true) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 10; i++) {
                sb.append(TEMP_ALPHABET.charAt(RANDOM.nextInt(TEMP_ALPHABET.length())));
            }
            String candidate = sb.toString();
            if (validate(candidate) == null) {
                return candidate;
            }
        }
    }
}
