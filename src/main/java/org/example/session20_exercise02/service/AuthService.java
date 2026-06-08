package org.example.session20_exercise02.service;

import org.example.session20_exercise02.model.Account;
import org.example.session20_exercise02.model.TokenSession;
import org.example.session20_exercise02.repository.AccountRepository;
import org.example.session20_exercise02.repository.TokenSessionRepository;
import org.example.session20_exercise02.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TokenSessionRepository tokenSessionRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    public Map<String, String> login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        Account account = accountRepository.findByUsername(username).orElseThrow();

        String accessToken = tokenProvider.generateAccessToken(account);
        String refreshToken = tokenProvider.generateRefreshToken(account);

        TokenSession session = TokenSession.builder()
                .refreshTokenValue(refreshToken)
                .account(account)
                .isRevoked(false)
                .isExpired(false)
                .build();
        tokenSessionRepository.save(session);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken);
        return tokens;
    }

    public void logout(String username) {
        Account account = accountRepository.findByUsername(username).orElseThrow();
        tokenSessionRepository.findByAccount(account).stream()
                .forEach(session -> {
                    session.setRevoked(true);
                    tokenSessionRepository.save(session);
                });
    }
}
