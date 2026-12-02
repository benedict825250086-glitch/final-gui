package com.benedicts.footwear.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {
    private static final int LOG_ROUNDS = 12;

    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        if (isBcryptHash(plainPassword)) {
            return plainPassword;
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(LOG_ROUNDS));
    }

    public static boolean verifyPassword(String candidatePassword, String storedHash) {
        if (candidatePassword == null || storedHash == null || !isBcryptHash(storedHash)) {
            return false;
        }
        try {
            return BCrypt.checkpw(candidatePassword, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isBcryptHash(String value) {
        return value != null
            && value.length() >= 59
            && (value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$"));
    }
}
