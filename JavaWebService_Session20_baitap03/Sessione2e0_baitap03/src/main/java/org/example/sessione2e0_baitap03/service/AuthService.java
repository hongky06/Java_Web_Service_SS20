package org.example.sessione2e0_baitap03.service;

import lombok.RequiredArgsConstructor;
import org.example.sessione2e0_baitap03.dto.LoginRequest;
import org.example.sessione2e0_baitap03.dto.LoginResponse;
import org.example.sessione2e0_baitap03.dto.RefreshTokenRequest;
import org.example.sessione2e0_baitap03.entity.AppUser;
import org.example.sessione2e0_baitap03.entity.UserToken;
import org.example.sessione2e0_baitap03.repository.AppUserRepository;
import org.example.sessione2e0_baitap03.repository.UserTokenRepository;
import org.example.sessione2e0_baitap03.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtTokenProvider tokenProvider;

    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        AppUser user = appUserRepository.findByUsername(loginRequest.getUsername()).orElseThrow();
        String accessToken = tokenProvider.generateToken(user);
        String refreshToken = tokenProvider.generateRefreshToken(user);

        UserToken userToken = new UserToken();
        userToken.setRefreshToken(refreshToken);
        userToken.setUser(user);
        userToken.setExpired(false);
        userToken.setRevoked(false);
        userTokenRepository.save(userToken);

        return new LoginResponse(accessToken, refreshToken);
    }

    public LoginResponse refresh(RefreshTokenRequest refreshTokenRequest) {
        String refreshToken = refreshTokenRequest.getRefreshToken();
        return userTokenRepository.findByRefreshToken(refreshToken)
                .map(userToken -> {
                    if (userToken.isRevoked() || userToken.isExpired()) {
                        throw new RuntimeException("Refresh token is revoked or expired");
                    }
                    AppUser user = userToken.getUser();
                    String accessToken = tokenProvider.generateToken(user);
                    return new LoginResponse(accessToken, refreshToken);
                })
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));
    }

    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        AppUser user = appUserRepository.findByUsername(username).orElseThrow();
        userTokenRepository.findAllByUser_IdAndIsRevokedFalseAndIsExpiredFalse(user.getId())
                .forEach(userToken -> {
                    userToken.setRevoked(true);
                    userTokenRepository.save(userToken);
                });
    }
}