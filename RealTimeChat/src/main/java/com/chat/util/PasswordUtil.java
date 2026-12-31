package com.chat.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

/**
 * Password hashing using core Java security APIs only (SHA-256 with a
 * random per-user salt) - no external library required.
 *
 * Stored format in the database: "<saltHex>:<hashHex>"
 * See users.password in sql/schema.sql.
 */
public class PasswordUtil {

    private static final int SALT_LENGTH = 16; // bytes

    private PasswordUtil() {
    }

    /** Hashes a plain-text password, generating a fresh random salt, and returns "salt:hash". */
    public static String hashPassword(String plainPassword) {
        String salt = generateSalt();
        String hash = sha256(plainPassword, salt);
        return salt + ":" + hash;
    }

    /** Verifies a plain-text password against a stored "salt:hash" value. */
    public static boolean verifyPassword(String plainPassword, String storedValue) {
        if (plainPassword == null || storedValue == null || !storedValue.contains(":")) {
            return false;
        }
        String[] parts = storedValue.split(":", 2);
        String salt = parts[0];
        String expectedHash = parts[1];
        String actualHash = sha256(plainPassword, salt);
        return constantTimeEquals(actualHash, expectedHash);
    }

    private static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[SALT_LENGTH];
        random.nextBytes(saltBytes);
        return bytesToHex(saltBytes);
    }

    private static String sha256(String plainPassword, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] hashedBytes = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashedBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
