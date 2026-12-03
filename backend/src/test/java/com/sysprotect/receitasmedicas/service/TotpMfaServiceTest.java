package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import dev.samstevens.totp.code.DefaultCodeGenerator;

class TotpMfaServiceTest {

    private final TotpMfaService service =
            new TotpMfaService("mfa-encryption-key-for-tests-at-least-32-bytes");

    @Test
    void encryptsAndDecryptsSecretWithoutPersistingPlaintext() {
        String secret = service.generateSecret();
        String encrypted = service.encryptSecret(secret);

        assertThat(encrypted).startsWith("v1:");
        assertThat(encrypted).doesNotContain(secret);
        assertThat(service.decryptSecret(encrypted)).isEqualTo(secret);
    }

    @Test
    void validatesCurrentTotpCodeAndRejectsReplays() throws Exception {
        String secret = service.generateSecret();
        long timeStep = Instant.now().getEpochSecond() / 30;
        String code = new DefaultCodeGenerator().generate(secret, timeStep);

        var acceptedTimeStep = service.verifyCode(secret, code, null);

        assertThat(acceptedTimeStep.isPresent()).isTrue();
        assertThat(acceptedTimeStep.getAsLong()).isEqualTo(timeStep);
        assertThat(service.verifyCode(secret, code, timeStep).isEmpty()).isTrue();
        assertThat(service.verifyCode(secret, "invalid", null).isEmpty()).isTrue();
    }

    @Test
    void rejectsTamperedEncryptedSecret() {
        String encrypted = service.encryptSecret(service.generateSecret());
        String tampered = encrypted.substring(0, encrypted.length() - 2) + "AA";

        assertThatThrownBy(() -> service.decryptSecret(tampered))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void createsAuthenticatorProvisioningUri() {
        String uri = service.createProvisioningUri("ABC123", "test user");

        assertThat(uri).startsWith("otpauth://totp/SysProtect%3Atest%20user?");
        assertThat(uri).contains("secret=ABC123", "issuer=SysProtect", "digits=6", "period=30");
    }
}
