import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthManager {
    public static boolean register(String username, char[] password) {
        if (username == null || !username.matches("[A-Za-z0-9_.-]{3,30}") || password == null || password.length < 6) return false;
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String stored;
        try { stored = Base64.getEncoder().encodeToString(salt) + ":" + hash(password, salt); }
        catch (Exception e) { return false; }
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return false;
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username.trim()); ps.setString(2, stored);
                return ps.executeUpdate() == 1;
            }
        } catch (SQLException e) { System.out.println("Registration error: " + e.getMessage()); return false; }
    }

    public static boolean login(String username, char[] password) {
        String sql = "SELECT password FROM users WHERE username = ?";
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return false;
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return false;
                    String[] parts = rs.getString(1).split(":", 2);
                    if (parts.length != 2) return false;
                    byte[] salt = Base64.getDecoder().decode(parts[0]);
                    String actual = hash(password, salt);
                    return MessageDigest.isEqual(actual.getBytes("UTF-8"), parts[1].getBytes("UTF-8"));
                }
            }
        } catch (Exception e) { System.out.println("Login error: " + e.getMessage()); return false; }
    }

    private static String hash(char[] password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, 120000, 256);
        try {
            byte[] value = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(value);
        } finally { spec.clearPassword(); }
    }
}
