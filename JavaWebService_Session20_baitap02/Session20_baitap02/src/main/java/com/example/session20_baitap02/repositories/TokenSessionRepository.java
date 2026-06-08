package com.example.session20_baitap02.repositories;

import com.example.session20_baitap02.entities.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);
    List<TokenSession> findByAccountId(Long accountId);
}
