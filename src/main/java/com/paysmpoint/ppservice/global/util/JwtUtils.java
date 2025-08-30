package com.paysmpoint.ppservice.global.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@Log4j2
public class JwtUtils {

    @Value("${jwt.secret}")
    private String key = "change-this-to-strong-secret-at-least-256bits-change-this-to-strong-secret";
    private SecretKey secretKey;


    @Value("${jwt.access-token-validity-minutes:60}")     // 60분 기본
    private long accessTtlMinutes;

    @Value("${jwt.refresh-token-validity-minutes:43200}") // 30일 기본
    private long refreshTtlMinutes;

    @PostConstruct
    void init() {
        // @Value 주입 이후에 키 초기화
        this.secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

//    public JwtUtils() {
//        this.secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
//    }




    /** 공용 토큰 빌더 */
    private String buildToken(Long memberIdx, long ttlMinutes, String tokenType, Map<String, Object> extraClaims) {
        Map<String, Object> claims = new HashMap<>();
        if (extraClaims != null) claims.putAll(extraClaims);
        claims.put("memberIdx", memberIdx);
        claims.put("typ", tokenType);           // 커스텀: access | refresh
        claims.put("jti", UUID.randomUUID().toString());

        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime exp = now.plusMinutes(ttlMinutes);

        return Jwts.builder()
                .setHeaderParam("type", "JWT")
                .setClaims(claims)
                .setSubject(memberIdx.toString())
                .setIssuer("Paysm-Point")
                .setIssuedAt(Date.from(now.toInstant()))
                .setExpiration(Date.from(exp.toInstant()))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }


    /** 액세스 토큰 발급 (sub=memberId) */
    public String generateAccessToken(Long memberIdx) {
        return buildToken(memberIdx, accessTtlMinutes, "access", null);
    }

    /** 리프레시 토큰 발급 (sub=memberId) */
    public String generateRefreshToken(Long memberIdx) {
        return buildToken(memberIdx, refreshTtlMinutes, "refresh", null);
    }


    // 공용 토큰발급(access, refresh)
    public String generateToken(Map<String, Object> valueMap, int min) {

        // jwt 문자열 - 서명 설정 (signWith(key)): 생성한 비밀 키로 JWT 에 서명
//        String jwtStr = Jwts.builder()
//                .setHeader(Map.of("type", "JWT"))
//                .setClaims(valueMap)
//                .setSubject(String.valueOf(valueMap.get("memberId")))
//                .setIssuer("Paysm-Point")
//                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant()))
//                .setExpiration(Date.from(ZonedDateTime.now().plusMinutes(min).toInstant()))
//                .signWith(secretKey).compact();
//        return jwtStr;


        String s = String.valueOf(valueMap.get("memberIdx"));
        Long memberIdx = (s == null || s.isBlank()) ? null : Long.valueOf(s.trim());

        return buildToken(memberIdx, min, String.valueOf(valueMap.getOrDefault("typ", "access")), valueMap);

    }


    /** 만료여부만 빠르게 체크 */
    public boolean isExpired(String token) {
        try {
            Date exp = getExpiration(token);
            return exp != null && exp.before(new Date());
        } catch (RuntimeException ex) {
            // 파싱 실패는 만료로 취급하지 않고 상위 로직에서 별도 처리하도록 false 반환
            return false;
        }
    }


    public Claims validateToken(String token) {

        log.info("유효성검사(validateToken) 시작 - token : {}", token);

        String t = stripBearer(token);
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(t)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("JWT expired: {}", e.getMessage());
            throw new RuntimeException("JWT_EXPIRED", e);
        } catch (UnsupportedJwtException e) {
            throw new RuntimeException("JWT_UNSUPPORTED", e);
        } catch (MalformedJwtException e) {
            throw new RuntimeException("JWT_MALFORMED", e);
        } catch (SignatureException e) {
            throw new RuntimeException("JWT_BAD_SIGNATURE", e);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("JWT_ILLEGAL_ARGUMENT", e);
        }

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
