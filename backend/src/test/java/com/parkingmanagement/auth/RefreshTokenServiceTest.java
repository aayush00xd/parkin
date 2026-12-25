package com.parkingmanagement.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RefreshTokenServiceTest {
    @Test
    void hashesTokensDeterministicallyAndCreatesRandomTokens() {
        RefreshTokenService service = new RefreshTokenService();
        String first = service.createToken();
        String second = service.createToken();

        assertThat(first).isNotBlank().isNotEqualTo(second);
        assertThat(service.sha256(first)).hasSize(64).isEqualTo(service.sha256(first));
    }
}
