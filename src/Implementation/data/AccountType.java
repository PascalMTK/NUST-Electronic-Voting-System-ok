package Implementation.data;

/** The two self-service account kinds that log in with a student number and a password. */
public enum AccountType {
    STUDENT("students", "Student"),
    CANDIDATE("candidates", "Candidate");

    private final String table;
    private final String displayName;

    AccountType(String table, String displayName) {
        this.table = table;
        this.displayName = displayName;
    }

    /** Fixed table name (never user input), so it is safe to splice into SQL. */
    String table() {
        return table;
    }

    public String displayName() {
        return displayName;
    }
}
