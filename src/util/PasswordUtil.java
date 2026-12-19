package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password storage for CineReserve V2.
 * New records use salted PBKDF2-HMAC-SHA256; older CineSeat salted SHA-256
 * records remain readable so upgrading does not lock existing demo users out.
 */
public final class PasswordUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERATIONS = 210_000;
    private static final int KEY_BITS = 256;
    private static final String PREFIX = "pbkdf2-sha256";

    private PasswordUtil() { }

    public static String hashPassword(String password) {
        if (password == null) throw new IllegalArgumentException("Password cannot be null");
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password, salt, ITERATIONS);
        return PREFIX + "$" + ITERATIONS + "$" + bytesToHex(salt) + "$" + bytesToHex(hash);
    }

    public static boolean verifyPassword(String password, String storedHash) {
        if (password == null || storedHash == null) return false;
        try {
            if (storedHash.startsWith(PREFIX + "$")) {
                String[] parts = storedHash.split("\\$", -1);
                if (parts.length != 4) return false;
                int rounds = Integer.parseInt(parts[1]);
                if (rounds < 10_000 || rounds > 2_000_000) return false;
                byte[] salt = hexToBytes(parts[2]);
                byte[] expected = hexToBytes(parts[3]);
                if (salt.length < 16 || expected.length != KEY_BITS / 8) return false;
                return MessageDigest.isEqual(expected, pbkdf2(password, salt, rounds));
            }
            // Legacy format: hex(salt):hex(SHA-256(salt + UTF8(password)))
            String[] parts = storedHash.split(":", -1);
            if (parts.length != 2) return false;
            byte[] salt = hexToBytes(parts[0]);
            byte[] hash = hexToBytes(parts[1]);
            if (salt.length != 16 || hash.length != 32) return false;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return MessageDigest.isEqual(hash, md.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (RuntimeException | NoSuchAlgorithmException ex) {
            return false;
        }
    }

    /** Only for verifying legacy fixtures and compatibility, not for new passwords. */
    public static String hashWithSalt(String password, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return bytesToHex(salt) + ":" + bytesToHex(md.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean needsUpgrade(String storedHash) {
        return storedHash != null && !storedHash.startsWith(PREFIX + "$");
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static String bytesToHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            out[i * 2] = hex[(bytes[i] & 0xff) >>> 4];
            out[i * 2 + 1] = hex[bytes[i] & 0xf];
        }
        return new String(out);
    }

    public static byte[] hexToBytes(String hex) {
        if (hex == null || (hex.length() & 1) != 0) throw new IllegalArgumentException("Invalid hex");
        byte[] result = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            int hi = Character.digit(hex.charAt(i), 16);
            int lo = Character.digit(hex.charAt(i + 1), 16);
            if (hi < 0 || lo < 0) throw new IllegalArgumentException("Invalid hex");
            result[i / 2] = (byte)((hi << 4) | lo);
        }
        return result;
    }
}
