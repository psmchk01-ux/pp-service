package com.paysmpoint.ppservice.global.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;

@Component
@Log4j2
public class JwtUtils {

    @Value("${jwt.secret}")
    private final String key = "change-this-to-strong-secret-at-least-256bits-change-this-to-strong-secret";
    private final SecretKey secretKey;

    public JwtUtils() {
        this.secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Map<String, Object> valueMap, int min) {

        // jwt 문자열 - 서명 설정 (signWith(key)): 생성한 비밀 키로 JWT 에 서명
        String jwtStr = Jwts.builder()
                .setHeader(Map.of("type", "JWT"))
                .setClaims(valueMap)
                .setSubject(String.valueOf(valueMap.get("memberId")))
                .setIssuer("Paysm-Point")
                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant()))
                .setExpiration(Date.from(ZonedDateTime.now().plusMinutes(min).toInstant()))
                .signWith(secretKey).compact();
        return jwtStr;
    }



    public Claims validateToken(String token) {

        log.info("유효성검사(validateToken) 시작 - token : {}", token);
        Claims claims = null;
        try {
            claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            throw new RuntimeException("Error");
        }
        return claims;
    }


    public String getUsernameFromToken(String token) {

        return Jwts.parserBuilder().setSigningKey(secretKey).build()
                .parseClaimsJws(token)
                .getBody().getSubject();
    }

}
