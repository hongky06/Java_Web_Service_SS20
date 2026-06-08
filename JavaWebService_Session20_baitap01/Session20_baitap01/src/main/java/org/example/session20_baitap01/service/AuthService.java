package org.example.session20_baitap01.service;

import lombok.RequiredArgsConstructor;
import org.example.session20_baitap01.model.entity.Employee;
import org.example.session20_baitap01.model.entity.Token;
import org.example.session20_baitap01.model.entity.TokenType;
import org.example.session20_baitap01.repository.EmployeeRepository;
import org.example.session20_baitap01.repository.TokenRepository;
import org.example.session20_baitap01.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public Map<String, String> login(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        saveEmployeeToken(employee, accessToken, TokenType.ACCESS);
        saveEmployeeToken(employee, refreshToken, TokenType.REFRESH);

        return Map.of("access_token", accessToken, "refresh_token", refreshToken);
    }

    // Helper lưu token vào DB
    private void saveEmployeeToken(Employee employee, String tokenValue, TokenType type) {
        Token token = Token.builder()
                .employee(employee)
                .tokenValue(tokenValue)
                .tokenType(type)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }

    public Map<String, String> refreshToken(String refreshTokenValue) {
        Token storedRefreshToken = tokenRepository.findByTokenValue(refreshTokenValue)
                .orElseThrow(() -> new RuntimeException("Token không tồn tại"));

        if (storedRefreshToken.isExpired() || storedRefreshToken.isRevoked() || jwtService.isTokenExpired(refreshTokenValue)) {
            throw new RuntimeException("Refresh token không hợp lệ hoặc đã hết hạn");
        }

        Employee employee = storedRefreshToken.getEmployee();
        String newAccessToken = jwtService.generateAccessToken(employee);

        saveEmployeeToken(employee, newAccessToken, TokenType.ACCESS);

        return Map.of("access_token", newAccessToken, "refresh_token", refreshTokenValue);
    }

    public void logout(String username) {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<Token> validTokens = tokenRepository.findAllValidTokensByEmployee(employee.getId());

        if (!validTokens.isEmpty()) {
            validTokens.stream().forEach(token -> {
                token.setExpired(true);
                token.setRevoked(true);
            });
            tokenRepository.saveAll(validTokens);
        }
        SecurityContextHolder.clearContext();
    }
}