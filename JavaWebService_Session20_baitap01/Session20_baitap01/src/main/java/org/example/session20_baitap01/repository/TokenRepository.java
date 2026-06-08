package org.example.session20_baitap01.repository;

import org.example.session20_baitap01.model.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String tokenValue);

    @Query("SELECT t FROM Token t WHERE t.employee.id = :employeeId AND (t.expired = false OR t.revoked = false)")
    List<Token> findAllValidTokensByEmployee(Long employeeId);
}