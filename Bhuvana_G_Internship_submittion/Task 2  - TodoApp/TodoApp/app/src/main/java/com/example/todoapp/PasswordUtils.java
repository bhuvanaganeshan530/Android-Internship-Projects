package com.example.todoapp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Basic password hashing with no external libraries: SHA-256 of (salt + password).
 *
 * - A random salt per user means two users with the same password get different hashes,
 *   and precomputed "rainbow tables" are useless.
 * - Plain text passwords are never stored or logged.
 *
 * Note: a single SHA-256 round is fast, which is fine for a learning project but weak
 * against brute force. For a production app use PBKDF2/bcrypt/Argon2 with many iterations.
 *
 * Pure Java (no Android classes) so it can be tested off-device.
 */
public final class PasswordUtils {

    private static final int SALT_BYTES = 16;
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private PasswordUtils() {
    }

    /** Returns a new random salt as a 32-character hex string. */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return toHex(salt);
    }

    /** Returns the SHA-256 hash of salt + password as a 64-character hex string. */
    public static String hash(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return toHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to exist on every Java / Android platform
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /** Checks a login attempt against a stored hash, using a constant-time comparison. */
    public static boolean verify(String password, String salt, String expectedHash) {
        byte[] actual = hash(password, salt).getBytes(StandardCharsets.UTF_8);
        byte[] expected = expectedHash.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actual, expected);
    }

    private static String toHex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = HEX[v >>> 4];
            out[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(out);
    }
}
