package com.InboxArmorr.InboxArmor.Utils;

import io.jsonwebtoken.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StateTokenUtil
{
    final private JwtUtil jwtUtil;
    public String generateState(Map<String, Object> data) {

        long now = System.currentTimeMillis();

        JwtBuilder builder = Jwts.builder()
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + 5 * 60 * 1000))
                .setId(UUID.randomUUID().toString());
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            builder.claim(entry.getKey(), entry.getValue());
        }

        return builder
                .signWith(jwtUtil.getSigningKey()).compact();
    }

    public String parseStateToken(String token) {

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtUtil.getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("state", String.class);
    }



    public Long getUserId(String state) {

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtUtil.getSigningKey())
                .build()
                .parseClaimsJws(state)
                .getBody();

        Object userIdObj = claims.get("userId");

        if (userIdObj == null) {
            throw new SecurityException("Missing userId in state");
        }

        try {
            return Long.parseLong(userIdObj.toString());
        }
        catch (NumberFormatException e) {
            throw new SecurityException("Invalid userId in state");
        }
    }
}
