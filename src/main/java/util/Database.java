package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Path;
import java.sql.ResultSet;

public final class Database {
    private static final String URL = "jdbc:sqlite:database/safecircle.db";

    private Database() { }

    public static String getDatabaseLocation() {
        return Path.of("database", "safecircle.db").toAbsolutePath().normalize().toString();
    }

    public static Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    private static boolean tableExists(Connection connection, String table)
            throws SQLException {
        String sql = "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, table);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static boolean hasColumn(Connection connection, String table, String column)
            throws SQLException {
        if (!tableExists(connection, table)) return false;
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (result.next()) {
                if (column.equalsIgnoreCase(result.getString("name"))) return true;
            }
        }
        return false;
    }

    public static void initialize() {
        System.out.println("SafeCircle database location: " + getDatabaseLocation());
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                // Preserve data from the previous combined users table.
                if (hasColumn(connection, "users", "username")
                        && !tableExists(connection, "legacy_users")) {
                    statement.execute("ALTER TABLE users RENAME TO legacy_users");
                }

                statement.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        gender TEXT,
                        birthday TEXT,
                        phone TEXT,
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

                statement.execute("""
                    CREATE TABLE IF NOT EXISTS accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id INTEGER NOT NULL UNIQUE,
                        username TEXT NOT NULL UNIQUE,
                        email TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,
                        role TEXT NOT NULL DEFAULT 'MEMBER'
                            CHECK (role IN ('MEMBER', 'MODERATOR', 'ADMIN')),
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                    )
                    """);

                if (!hasColumn(connection, "accounts", "role")) {
                    statement.execute("""
                        ALTER TABLE accounts
                        ADD COLUMN role TEXT NOT NULL DEFAULT 'MEMBER'
                        CHECK (role IN ('MEMBER', 'MODERATOR', 'ADMIN'))
                        """);
                }

                if (hasColumn(connection, "legacy_users", "username")) {
                    statement.execute("""
                        INSERT OR IGNORE INTO users (id, name, created_at)
                        SELECT id, username, created_at FROM legacy_users
                        """);
                    statement.execute("""
                        INSERT OR IGNORE INTO accounts
                        (user_id, username, email, password_hash, created_at)
                        SELECT id, username, email, password_hash, created_at
                        FROM legacy_users
                        """);
                    statement.execute("DROP TABLE legacy_users");
                }

                statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_accounts_username
                    ON accounts(username)
                    """);
                statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_accounts_role
                    ON accounts(role)
                    """);
            }
            connection.commit();
            System.out.println("SafeCircle database initialized successfully!");
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            throw new IllegalStateException("SafeCircle could not initialize its database.", e);
        }
    }
}
