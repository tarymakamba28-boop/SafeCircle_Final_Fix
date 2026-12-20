package service;

import model.Account;
import model.User;
import repository.UserRepository;
import util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

public class UserService {
    private final UserRepository userRepository = new UserRepository();
    private Account currentAccount;

    public Account getCurrentAccount() { return currentAccount; }
    public boolean isAdmin() { return currentAccount != null && currentAccount.isAdmin(); }
    public boolean canModerate() {
        return currentAccount != null && currentAccount.canModerate();
    }
    public void logout() { currentAccount = null; }

    public boolean hasAccounts() {
        String sql = "SELECT 1 FROM accounts LIMIT 1";
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            return r.next();
        } catch (SQLException e) {
            System.err.println("Account check failed: " + e.getMessage());
            return false;
        }
    }

    public boolean hasAdministrator() {
        String sql = "SELECT 1 FROM accounts WHERE role='ADMIN' LIMIT 1";
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            return r.next();
        } catch (SQLException e) {
            System.err.println("Administrator check failed: " + e.getMessage());
            return false;
        }
    }

    // One-time setup for an existing database that predates account roles.
    public String setupFirstAdministrator(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return "Enter your existing username and password.";
        }

        String selectSql = "SELECT id, password_hash FROM accounts WHERE username=?";
        String promoteSql = """
            UPDATE accounts SET role='ADMIN', updated_at=CURRENT_TIMESTAMP
            WHERE id=? AND NOT EXISTS
            (SELECT 1 FROM accounts WHERE role='ADMIN')
            """;

        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                int accountId;
                try (PreparedStatement p = c.prepareStatement(selectSql)) {
                    p.setString(1, username.trim());
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) {
                            c.rollback();
                            return "Account not found.";
                        }
                        if (!BCrypt.checkpw(password, r.getString("password_hash"))) {
                            c.rollback();
                            return "The password is incorrect.";
                        }
                        accountId = r.getInt("id");
                    }
                }

                try (PreparedStatement p = c.prepareStatement(promoteSql)) {
                    p.setInt(1, accountId);
                    if (p.executeUpdate() == 0) {
                        c.rollback();
                        return "An administrator is already configured.";
                    }
                }
                c.commit();
                return "Administrator account configured. You can now log in.";
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (Exception e) {
            return "Administrator setup failed: " + e.getMessage();
        }
    }

    public String registerUser(String username, String email, String password) {
        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            return "Enter a username, valid email and password of at least 8 characters.";
        }

        String checkSql = "SELECT id FROM accounts WHERE username=? OR email=?";
        String userSql = "INSERT INTO users (name) VALUES (?)";
        String accountSql = """
            INSERT INTO accounts (user_id, username, email, password_hash, role)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement(checkSql)) {
                    p.setString(1, username.trim());
                    p.setString(2, email.trim().toLowerCase());
                    try (ResultSet r = p.executeQuery()) {
                        if (r.next()) {
                            c.rollback();
                            return "Username or email already exists.";
                        }
                    }
                }

                boolean firstAccount;
                try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM accounts");
                     ResultSet r = p.executeQuery()) {
                    r.next();
                    firstAccount = r.getInt(1) == 0;
                }

                int userId;
                try (PreparedStatement p = c.prepareStatement(userSql)) {
                    p.setString(1, username.trim());
                    p.executeUpdate();
                }
                try (PreparedStatement idp =
                        c.prepareStatement("SELECT last_insert_rowid()");
                     ResultSet idr = idp.executeQuery()) {
                    idr.next();
                    userId = idr.getInt(1);
                }

                String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
                String role = firstAccount ? "ADMIN" : "MEMBER";

                try (PreparedStatement p = c.prepareStatement(accountSql)) {
                    p.setInt(1, userId);
                    p.setString(2, username.trim());
                    p.setString(3, email.trim().toLowerCase());
                    p.setString(4, hash);
                    p.setString(5, role);
                    p.executeUpdate();
                }

                c.commit();
                return firstAccount
                    ? "Account created successfully! You are the first administrator."
                    : "Account created successfully!";
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (Exception e) {
            return "Registration failed: " + e.getMessage();
        }
    }

    public Account authenticateUser(String username, String password) {
        currentAccount = null;
        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            return null;
        }

        String sql = """
            SELECT user_id, username, email, password_hash, role
            FROM accounts WHERE username=?
            """;

        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username.trim());
            try (ResultSet r = p.executeQuery()) {
                if (!r.next() || !BCrypt.checkpw(password, r.getString("password_hash"))) {
                    return null;
                }
                Account account = new Account();
                account.setId(r.getInt("user_id"));
                account.setUsername(r.getString("username"));
                account.setEmail(r.getString("email"));
                account.setRole(r.getString("role"));
                currentAccount = account;
                return account;
            }
        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            return null;
        }
    }

    // Compatibility method retained for existing tests/callers.
    public boolean loginUser(String username, String password) {
        return authenticateUser(username, password) != null;
    }

    private boolean requireAdministrator() {
        if (isAdmin()) return true;
        System.err.println("Access denied: administrator permission required.");
        return false;
    }

    public List<User> getAllUsers() {
        return requireAdministrator() ? userRepository.getAllUsers() : List.of();
    }
    public boolean addUser(User user) {
        return requireAdministrator() && userRepository.addUser(user);
    }
    public boolean userExists(int id) {
        return requireAdministrator() && userRepository.exists(id);
    }
    public boolean updateUser(User user) {
        return requireAdministrator() && userRepository.updateUser(user);
    }
    public boolean deleteUser(int id) {
        if (!requireAdministrator()) return false;
        if (currentAccount != null && currentAccount.getId() == id) {
            System.err.println("An administrator cannot delete their own profile.");
            return false;
        }
        return userRepository.deleteUser(id);
    }

    public boolean updateAccountRole(String username, String newRole) {
        if (!requireAdministrator() || username == null || username.isBlank()
                || newRole == null) return false;

        String role = newRole.trim().toUpperCase();
        if (!List.of("MEMBER", "MODERATOR", "ADMIN").contains(role)) return false;
        if (currentAccount != null
                && currentAccount.getUsername().equalsIgnoreCase(username.trim())
                && !"ADMIN".equals(role)) {
            return false; // Do not allow the active administrator to demote themselves.
        }

        String findSql = "SELECT id, role FROM accounts WHERE username=?";
        String countSql = "SELECT COUNT(*) FROM accounts WHERE role='ADMIN'";
        String updateSql = """
            UPDATE accounts SET role=?, updated_at=CURRENT_TIMESTAMP WHERE id=?
            """;

        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                int accountId;
                String oldRole;
                try (PreparedStatement p = c.prepareStatement(findSql)) {
                    p.setString(1, username.trim());
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) {
                            c.rollback();
                            return false;
                        }
                        accountId = r.getInt("id");
                        oldRole = r.getString("role");
                    }
                }

                if ("ADMIN".equals(oldRole) && !"ADMIN".equals(role)) {
                    try (PreparedStatement p = c.prepareStatement(countSql);
                         ResultSet r = p.executeQuery()) {
                        r.next();
                        if (r.getInt(1) <= 1) {
                            c.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement p = c.prepareStatement(updateSql)) {
                    p.setString(1, role);
                    p.setInt(2, accountId);
                    boolean changed = p.executeUpdate() > 0;
                    c.commit();
                    if (currentAccount != null
                            && currentAccount.getUsername().equalsIgnoreCase(username.trim())) {
                        currentAccount.setRole(role);
                    }
                    return changed;
                }
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Role update failed: " + e.getMessage());
            return false;
        }
    }
}
