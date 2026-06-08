package org.example.session20_exercise02.repository;

import org.example.session20_exercise02.model.Account;
import org.example.session20_exercise02.model.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByRefreshTokenValue(String token);
    List<TokenSession> findByAccountAndIsRevokedFalse(Account account);
    List<TokenSession> findByAccount(Account account);
}
