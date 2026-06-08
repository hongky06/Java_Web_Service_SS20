package com.example.session20_baitap02.services;

import com.example.session20_baitap02.dto.LoginRequest;
import com.example.session20_baitap02.dto.LoginResponse;
import com.example.session20_baitap02.dto.RefreshTokenRequest;
import com.example.session20_baitap02.dto.RefreshTokenResponse;
import com.example.session20_baitap02.entities.Account;
import com.example.session20_baitap02.entities.TokenSession;
import com.example.session20_baitap02.repositories.AccountRepository;
import com.example.session20_baitap02.repositories.TokenSessionRepository;
import com.example.session20_baitap02.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TokenSessionRepository tokenSessionRepository;

    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String accessToken = jwtUtil.generateToken(userDetails);
        String refreshToken = UUID.randomUUID().toString();

        Account account = accountRepository.findByUsername(userDetails.getUsername()).get();
        TokenSession tokenSession = new TokenSession();
        tokenSession.setAccount(account);
        tokenSession.setRefreshTokenValue(refreshToken);
        tokenSession.setExpired(false);
        tokenSession.setRevoked(false);
        tokenSessionRepository.save(tokenSession);

        return new LoginResponse(accessToken, refreshToken);
    }

    public RefreshTokenResponse refresh(RefreshTokenRequest refreshTokenRequest) {
        TokenSession tokenSession = tokenSessionRepository.findByRefreshTokenValue(refreshTokenRequest.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy refresh token"));

        if (tokenSession.isRevoked() || tokenSession.isExpired()) {
            throw new RuntimeException("Refresh token đã bị thu hồi hoặc đã hết hạn");
        }

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                tokenSession.getAccount().getUsername(),
                tokenSession.getAccount().getPassword(),
                tokenSession.getAccount().getRoles().stream()
                        .map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority(role.getRoleName()))
                        .collect(Collectors.toList())
        );

        String accessToken = jwtUtil.generateToken(userDetails);
        return new RefreshTokenResponse(accessToken);
    }

    public void logout() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Account account = accountRepository.findByUsername(userDetails.getUsername()).get();
        tokenSessionRepository.findByAccountId(account.getId()).stream()
                .forEach(tokenSession -> {
                    tokenSession.setRevoked(true);
                    tokenSessionRepository.save(tokenSession);
                });
    }
}
