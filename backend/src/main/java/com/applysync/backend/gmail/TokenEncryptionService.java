package com.applysync.backend.gmail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class TokenEncryptionService {

    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public TokenEncryptionService(
            @Value("${app.encryption.key}") String encryptionKey) {

        byte[] keyBytes = Base64.getDecoder().decode(encryptionKey);
        System.out.println("Encryption key decoded successfully.");
        System.out.println("Encryption key length: " + keyBytes.length + " bytes");

        if (keyBytes.length != 32) {
            throw new IllegalArgumentException(
                    "Encryption key must be exactly 32 bytes"
            );
        }

        this.secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    public String decrypt(String encryptedText) throws Exception {

        byte[] combined = Base64.getDecoder().decode(encryptedText);

        byte[] nonce = new byte[NONCE_LENGTH];
        byte[] encryptedBytes = new byte[combined.length - NONCE_LENGTH];

        System.arraycopy(combined, 0, nonce, 0, NONCE_LENGTH);
        System.arraycopy(combined, NONCE_LENGTH,
                encryptedBytes, 0, encryptedBytes.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(TAG_LENGTH, nonce);

        cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(
                decryptedBytes,
                java.nio.charset.StandardCharsets.UTF_8
        );
    }

    public String encrypt(String plainText) throws Exception {

        byte[] nonce = new byte[NONCE_LENGTH];
        secureRandom.nextBytes(nonce);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(TAG_LENGTH, nonce);

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

        byte[] encryptedBytes = cipher.doFinal(
                plainText.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );

        byte[] combined = new byte[nonce.length + encryptedBytes.length];

        System.arraycopy(nonce, 0, combined, 0, nonce.length);
        System.arraycopy(encryptedBytes, 0, combined, nonce.length,
                encryptedBytes.length);

        return Base64.getEncoder().encodeToString(combined);
    }
}