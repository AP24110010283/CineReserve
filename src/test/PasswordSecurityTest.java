package test;

import util.PasswordUtil;
import database.DBConnection;
import database.UserDAO;
import java.sql.*;

public class PasswordSecurityTest {
    public static void main(String[] args) throws Exception {
        String hash = PasswordUtil.hashPassword("correct horse battery staple");
        require(hash.startsWith("pbkdf2-sha256$"), "new hashes use PBKDF2");
        require(PasswordUtil.verifyPassword("correct horse battery staple", hash), "correct password works");
        require(!PasswordUtil.verifyPassword("wrong", hash), "wrong password rejected");
        require(!PasswordUtil.verifyPassword("abc", "pbkdf2-sha256$-1$bad$bad"), "invalid hash rejected");
        require(!PasswordUtil.verifyPassword("abc", "not:hex"), "malformed legacy hash rejected");
        byte[] salt = new byte[16];
        String legacy = PasswordUtil.hashWithSalt("legacy-pass", salt);
        require(PasswordUtil.verifyPassword("legacy-pass", legacy), "legacy hashes work");
        require(PasswordUtil.needsUpgrade(legacy), "legacy hashes require migration");
        DBConnection.initializeDatabase();
        UserDAO users = new UserDAO();
        require(users.authenticate("admin", "admin123") != null, "legacy seeded admin still logs in");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT password_hash FROM users WHERE username='admin'");
             ResultSet rs = stmt.executeQuery()) {
            require(rs.next() && rs.getString(1).startsWith("pbkdf2-sha256$"), "seeded admin migrated after login");
        }
        System.out.println("PASS: 9 password security checks");
    }
    static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError("FAIL: " + message);
        System.out.println("PASS: " + message);
    }
}
