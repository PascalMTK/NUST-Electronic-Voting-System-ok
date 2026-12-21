package Implementation.data;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Brings an existing {@code voting_system} database up to date at startup,
 * so databases created from an older schema.sql keep working without a
 * manual migration. Each change is only applied if it's missing.
 */
public final class SchemaUpdater {

    private SchemaUpdater() {
    }

    public static void apply() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            for (String table : new String[] {"students", "candidates"}) {
                addColumnIfMissing(conn, table, "security_question", "VARCHAR(255) NULL");
                addColumnIfMissing(conn, table, "security_answer_hash", "CHAR(64) NULL");
            }
        }
    }

    private static void addColumnIfMissing(Connection conn, String table, String column, String definition) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, table, column)) {
            if (rs.next()) {
                return;
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }
}
