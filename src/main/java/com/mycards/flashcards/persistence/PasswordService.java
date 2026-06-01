package com.mycards.flashcards.persistence;

import com.mycards.flashcards.model.UserAccount;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordService {
    private static final int SALT_BYTES = 16;
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordService() {
    }

    public static PasswordCredential hashPassword(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return new PasswordCredential(
                Base64.getEncoder().encodeToString(salt),
                hash(password.toCharArray(), salt)
        );
    }

    public static boolean verifyPassword(String password, UserAccount userAccount) {
        byte[] salt = Base64.getDecoder().decode(userAccount.salt());
        byte[] expected = Base64.getDecoder().decode(userAccount.passwordHash());
        byte[] actual = Base64.getDecoder().decode(hash(password.toCharArray(), salt));
        return MessageDigest.isEqual(expected, actual);
    }

    private static String hash(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(factory.generateSecret(spec).getEncoded());
        } catch (NoSuchAlgorithmException | InvalidKeySpecException exception) {
            throw new IllegalStateException("Unable to hash password.", exception);
        }
    }

    public record PasswordCredential(String salt, String hash) {
    }
}
