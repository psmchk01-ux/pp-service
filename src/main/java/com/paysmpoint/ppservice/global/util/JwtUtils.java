package com.paysmpoint.ppservice.global.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import jakarta.annotation.PostConstruct;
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
    private String key = "change-this-to-strong-secret-at-least-256bits-change-this-to-strong-secret";
    private SecretKey secretKey;

    @PostConstruct
    void init() {
        this.secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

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


    /** 서명 검증 후 exp 클레임을 반환 */
    public Date getExpiration(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(stripBearer(token))
                .getBody();
        return claims.getExpiration(); // null일 수도 있음
    }

    /** 서명 검증 후 subject 클레임을 반환 */
    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(secretKey).build()
                .parseClaimsJws(stripBearer(token))
                .getBody().getSubject();
    }


    private String stripBearer(String token) {
        if (token == null) return null;
        return token.startsWith("Bearer ") ? token.substring(7) : token;
    }

}
