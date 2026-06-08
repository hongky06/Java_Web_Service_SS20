package org.example.sessione2e0_baitap03.repository;

import org.example.sessione2e0_baitap03.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    List<UserToken> findAllByUser_IdAndIsRevokedFalseAndIsExpiredFalse(Long userId);
}