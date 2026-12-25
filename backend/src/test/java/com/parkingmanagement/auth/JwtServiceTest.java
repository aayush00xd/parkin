package com.parkingmanagement.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    @Test
    void generatesAndValidatesAccessToken() {
        String secret = Base64.getEncoder().encodeToString("12345678901234567890123456789012".getBytes());
        JwtService service = new JwtService(secret, 900);

        String token = service.generateAccessToken(42L, "customer@example.com", List.of("CUSTOMER"));

        assertThat(service.parseAndValidate(token).getSubject()).isEqualTo("42");
        assertThat(service.parseAndValidate(token).get("roles", List.class)).contains("CUSTOMER");
    }
}
