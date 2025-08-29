package com.paysmpoint.ppservice.service;


import com.paysmpoint.ppservice.global.util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthTokenIssuer {

    private final JwtUtils jwtUtils;         // JwtUtils (generateToken / getExpiration)
    private final TokenService tokenService; // 이미 있는 관리용 토큰 저장 서비스

    // 분 단위 TTL (기본 Access 60분, Refresh 30일)
    @Value("${jwt.access-token-validity-minutes:3600}")
    private int accessTtlMinutes;

    @Value("${jwt.refresh-token-validity-minutes:2592000}") // 30*24*60
    private int refreshTtlMinutes;

    public TokenPair issueFor(Long memberIdx, String memberId, String ci, HttpServletRequest req) {
        Map<String, Object> claims = Map.of(
                "memberIdx", memberIdx, // JwtUtils에서 subject로도 사용
                "memberId",   memberId,
                "ci",       ci,
                "chan",     "consent"
        );

        String access  = jwtUtils.generateToken(claims, accessTtlMinutes);
        String refresh = jwtUtils.generateToken(claims, refreshTtlMinutes);

        // DB 저장/회전 (디바이스/IP는 TokenServiceImpl에서 추출)
        tokenService.saveOrRotate(memberIdx, access, refresh, req);

        Date aExp = jwtUtils.getExpiration(access);
        Date rExp = jwtUtils.getExpiration(refresh);

        return new TokenPair(access, refresh, aExp, rExp);
    }


    public record TokenPair(String accessToken, String refreshToken, Date accessExpiresAt, Date refreshExpiresAt) {
        public String accessExpiresAtIso()  { return accessExpiresAt  != null ? accessExpiresAt.toInstant().toString()  : null; }
        public String refreshExpiresAtIso() { return refreshExpiresAt != null ? refreshExpiresAt.toInstant().toString() : null; }
    }


}
