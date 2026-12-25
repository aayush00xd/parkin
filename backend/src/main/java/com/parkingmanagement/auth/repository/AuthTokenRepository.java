package com.parkingmanagement.auth.repository;

import com.parkingmanagement.auth.entity.AuthToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {
    Optional<AuthToken> findByTokenHashAndTokenTypeAndUsedAtIsNull(String tokenHash, String tokenType);
}
