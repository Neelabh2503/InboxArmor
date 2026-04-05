package com.InboxArmorr.InboxArmor.Utils;

import com.InboxArmorr.InboxArmor.Dto.TokenPair;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Entity.refreshToken;
import com.InboxArmorr.InboxArmor.Repository.refreshTokenRepository;
import com.InboxArmorr.InboxArmor.Repository.userRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Component
public class refreshTokenUtil {

    private final refreshTokenRepository refreshTokenRepository;
    private final userRepository userRepository;
    private final JwtUtil jwtUtil;

    @Value("${jwt.refresh.secret}")
    private String refreshSecret;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpiration;


    public refreshTokenUtil(refreshTokenRepository refreshTokenRepository,userRepository userRepository,JwtUtil jwtUtil) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(
                refreshSecret.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Transactional
    public String generaterefreshToken(Long userId) {
        String token = Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("type", "refresh")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshExpiration))
                .signWith(getSigningKey())
                .compact();

        Instant expiry = Instant.now().plusMillis(refreshExpiration);

        Optional<refreshToken> existing = refreshTokenRepository.findByuserId(userId);

        refreshToken refreshToken;
        if (existing.isPresent()) {
            refreshToken = existing.get();
            refreshToken.setToken(token);
            refreshToken.setExpiresAt(expiry);
        }
        else
        {
            refreshToken = new refreshToken();
            refreshToken.setUserId(userId);
            refreshToken.setToken(token);
            refreshToken.setExpiresAt(expiry);
        }
        refreshTokenRepository.save(refreshToken);

        return token;
    }


    public Claims parseToken(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }


    public TokenPair rotaterefreshToken(String oldToken) {

        refreshToken storedToken =
                refreshTokenRepository
                        .findByToken(oldToken).orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        Claims claims = parseToken(oldToken);

        if (!"refresh".equals(claims.get("type"))) {
            throw new RuntimeException("Invalid token type");
        }

        Long userId = Long.valueOf(claims.getSubject());
        String newRefreshToken = generaterefreshToken(userId);
        User user= userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Invalid user id"));

        TokenPair newTokens=new TokenPair();
        newTokens.setAccessToken(jwtUtil.generateToken(user));
        newTokens.setRerefreshToken(newRefreshToken);


        return newTokens;
    }

    public void revokeRefreshToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }
}
