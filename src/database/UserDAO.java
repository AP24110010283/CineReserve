package database;

import model.User;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {

    public User authenticate(String usernameOrEmail, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, username, email, password_hash, role, created_at " +
                     "FROM users WHERE username = ? OR email = ?;";
        User authenticated = null;
        String previousHash = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usernameOrEmail);
            pstmt.setString(2, usernameOrEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        authenticated = mapResultSetToUser(rs);
                        previousHash = storedHash;
                    }
                }
            }
        }
        // Close the read connection before writing. SQLite otherwise reports SQLITE_BUSY.
        if (authenticated != null && PasswordUtil.needsUpgrade(previousHash)) {
            upgradePasswordHash(authenticated.getUserId(), password, previousHash);
        }
        return authenticated;
    }

    /** Upgrade legacy password hashes after a successful login; never on failed login. */
    private void upgradePasswordHash(int userId, String password, String originalHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ? AND password_hash = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, PasswordUtil.hashPassword(password));
            stmt.setInt(2, userId);
            stmt.setString(3, originalHash);
            stmt.executeUpdate();
        }
    }

    public User createUser(String fullName, String username, String email, String password, String role) throws SQLException {
        String passwordHash = PasswordUtil.hashPassword(password);
        String sql = "INSERT INTO users (full_name, username, email, password_hash, role) VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, fullName);
            pstmt.setString(2, username);
            pstmt.setString(3, email);
            pstmt.setString(4, passwordHash);
            pstmt.setString(5, role != null ? role : "CUSTOMER");

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int userId = generatedKeys.getInt(1);
                        return getUserById(userId);
                    }
                }
            }
        }
        return null;
    }

    public boolean isUsernameTaken(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isEmailTaken(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT user_id, full_name, username, email, password_hash, role, created_at FROM users WHERE user_id = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("full_name"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("role"),
                rs.getString("created_at")
        );
    }
}

