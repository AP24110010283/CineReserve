package database;

import util.ConfigUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Thread-safe SQLite database connection manager and schema initializer.
 * Provides independent connections per thread, enforces foreign keys, and configures busy timeouts.
 */
public class DBConnection {

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC Driver not found in classpath. Ensure sqlite-jdbc is in lib/", e);
        }
    }

    /**
     * Obtains a new, independent database connection with foreign key enforcement and a 5-second busy timeout.
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(ConfigUtil.getDatabaseUrl());
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        }
        return conn;
    }

    /**
     * Verifies connectivity to the SQLite database.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connectivity test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Initializes database schema and seeds initial data if not already present.
     */
    public static synchronized void initializeDatabase() throws SQLException, IOException {
        try (Connection conn = getConnection()) {
            boolean tablesExist = checkTablesExist(conn);
            if (!tablesExist) {
                System.out.println("Initializing CineSeat database schema...");
                executeSqlScript(conn, "database/schema.sql");
                System.out.println("Seeding CineSeat initial data...");
                executeSqlScript(conn, "database/seed.sql");
                System.out.println("Database initialization complete.");
            } else {
                checkAndApplyMigrations(conn);
            }
        }
    }

    private static void checkAndApplyMigrations(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            boolean hasBackdrop = false;
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(movies);")) {
                while (rs.next()) {
                    if ("backdrop_path".equalsIgnoreCase(rs.getString("name"))) {
                        hasBackdrop = true;
                        break;
                    }
                }
            }
            if (!hasBackdrop) {
                System.out.println("Migrating movies schema: adding backdrop_path, rating, release_year, cast_members...");
                stmt.execute("ALTER TABLE movies ADD COLUMN backdrop_path TEXT;");
                stmt.execute("ALTER TABLE movies ADD COLUMN rating REAL NOT NULL DEFAULT 8.0;");
                stmt.execute("ALTER TABLE movies ADD COLUMN release_year INTEGER NOT NULL DEFAULT 2024;");
                stmt.execute("ALTER TABLE movies ADD COLUMN cast_members TEXT DEFAULT '';");
            }

            // Check if 8 movies are seeded
            int movieCount = 0;
            try (ResultSet rs = stmt.executeQuery("SELECT count(*) FROM movies WHERE backdrop_path IS NOT NULL;")) {
                if (rs.next()) {
                    movieCount = rs.getInt(1);
                }
            }
            if (movieCount < 8) {
                System.out.println("Upgrading movie catalogue with 8 full cinematic movies...");
                stmt.execute("PRAGMA foreign_keys = OFF;");
                executeSqlScript(conn, "database/seed.sql");
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
        } catch (Exception e) {
            System.err.println("Database migration note: " + e.getMessage());
        }
    }

    private static boolean checkTablesExist(Connection conn) {
        String query = "SELECT count(*) FROM sqlite_master WHERE type='table' AND name='movies';";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    public static void executeSqlScript(Connection conn, String relativeScriptPath) throws SQLException, IOException {
        File scriptFile = new File(ConfigUtil.getResourcePath(relativeScriptPath));
        if (!scriptFile.exists()) {
            // Fallback to direct relative path
            scriptFile = new File(relativeScriptPath);
        }
        if (!scriptFile.exists()) {
            throw new IOException("SQL script not found at: " + scriptFile.getAbsolutePath());
        }

        StringBuilder sqlBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(scriptFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                    continue;
                }
                sqlBuilder.append(line).append("\n");
            }
        }

        // Split statements by semicolon
        String[] statements = sqlBuilder.toString().split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String sql : statements) {
                String trimmedSql = sql.trim();
                if (!trimmedSql.isEmpty()) {
                    stmt.execute(trimmedSql);
                }
            }
        }
    }
}

