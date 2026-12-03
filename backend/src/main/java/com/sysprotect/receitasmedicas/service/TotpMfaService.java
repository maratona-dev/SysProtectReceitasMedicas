package com.sysprotect.receitasmedicas.service;

import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.OptionalLong;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.exceptions.CodeGenerationException;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;

@Service
public class TotpMfaService {

    private static final String ENCRYPTED_SECRET_PREFIX = "v1:";
    private static final String ISSUER = "SysProtect";
    private static final int TIME_STEP_SECONDS = 30;
    private static final int IV_LENGTH_BYTES = 12;

    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private final CodeGenerator codeGenerator = new DefaultCodeGenerator();
    private final SecretKeySpec encryptionKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public TotpMfaService(
            @Value("${mfa.secret-encryption-key:${jwt.secret}}") String keyMaterial) {
        if (keyMaterial == null || keyMaterial.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("MFA secret encryption key must contain at least 32 bytes.");
        }
        this.encryptionKey = deriveEncryptionKey(keyMaterial);
    }

    public String generateSecret() {
        return secretGenerator.generate();
    }

    public String encryptSecret(String secret) {
        byte[] iv = new byte[IV_LENGTH_BYTES];
        secureRandom.nextBytes(iv);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey, new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(secret.getBytes(StandardCharsets.UTF_8));
            byte[] payload = ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv)
                    .put(encrypted)
                    .array();
            return ENCRYPTED_SECRET_PREFIX + Base64.getEncoder().encodeToString(payload);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Could not encrypt the TOTP secret.", exception);
        }
    }

    public String decryptSecret(String encryptedSecret) {
        if (encryptedSecret == null || !encryptedSecret.startsWith(ENCRYPTED_SECRET_PREFIX)) {
            throw new IllegalStateException("Stored TOTP secret has an unsupported format.");
        }
        try {
            byte[] payload = Base64.getDecoder().decode(
                    encryptedSecret.substring(ENCRYPTED_SECRET_PREFIX.length()));
            if (payload.length <= IV_LENGTH_BYTES) {
                throw new IllegalStateException("Stored TOTP secret is incomplete.");
            }
            byte[] iv = new byte[IV_LENGTH_BYTES];
            byte[] encrypted = new byte[payload.length - IV_LENGTH_BYTES];
            ByteBuffer.wrap(payload).get(iv).get(encrypted);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey, new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new IllegalStateException("Could not decrypt the stored TOTP secret.", exception);
        }
    }

    public OptionalLong verifyCode(String secret, String code, Long lastAcceptedTimeStep) {
        if (code == null || !code.matches("\\d{6}")) {
            return OptionalLong.empty();
        }

        long currentTimeStep = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        byte[] submittedCode = code.getBytes(StandardCharsets.US_ASCII);
        for (long timeStep = currentTimeStep - 1; timeStep <= currentTimeStep + 1; timeStep++) {
            if (timeStep < 0 || (lastAcceptedTimeStep != null && timeStep <= lastAcceptedTimeStep)) {
                continue;
            }
            try {
                String expectedCode = codeGenerator.generate(secret, timeStep);
                if (MessageDigest.isEqual(
                        submittedCode,
                        expectedCode.getBytes(StandardCharsets.US_ASCII))) {
                    return OptionalLong.of(timeStep);
                }
            } catch (CodeGenerationException exception) {
                throw new IllegalStateException("Could not validate the TOTP code.", exception);
            }
        }
        return OptionalLong.empty();
    }

    public String createProvisioningUri(String secret, String username) {
        String label = URLEncoder.encode(ISSUER + ":" + username, StandardCharsets.UTF_8)
                .replace("+", "%20");
        String issuer = URLEncoder.encode(ISSUER, StandardCharsets.UTF_8);
        return "otpauth://totp/" + label
                + "?secret=" + secret
                + "&issuer=" + issuer
                + "&algorithm=SHA1&digits=6&period=" + TIME_STEP_SECONDS;
    }

    private SecretKeySpec deriveEncryptionKey(String keyMaterial) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(
                    keyMaterial.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"));
            byte[] derivedKey = mac.doFinal("sysprotect:totp-secret:v1".getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(derivedKey, "AES");
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Could not initialize TOTP secret encryption.", exception);
        }
    }
}
