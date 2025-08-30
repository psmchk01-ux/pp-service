package com.paysmpoint.ppservice.service;


import com.paysmpoint.ppservice.global.util.JwtUtils;
import com.paysmpoint.ppservice.mapper.MemberRoleMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 토큰 발급 : 동의 제출 (Consent)
 * 약관 동의 -> 가입 -> 토큰 발행 (최초 1번?)
 */
@Service
@RequiredArgsConstructor
public class AuthTokenIssuer {

    private final JwtUtils jwtUtils;         // JwtUtils (generateToken / getExpiration)
    private final TokenService tokenService; // 이미 있는 관리용 토큰 저장 서비스
    private final MemberRoleMapper memberRoleMapper;

    // 분 단위 TTL (기본 Access 60분, Refresh 30일)
    @Value("${jwt.access-token-validity-minutes:60}")
    private int accessTtlMinutes;

    @Value("${jwt.refresh-token-validity-minutes:43200}") // 30*24*60
    private int refreshTtlMinutes;

    public TokenPair issueFor(Long memberIdx, String memberId, String ci, HttpServletRequest req) {

        List<String> roles = memberRoleMapper.selectRoleNamesByMember(memberIdx);

        Map<String, Object> base = new HashMap<>();
        base.put("memberIdx", memberIdx);  // sub도 이 값으로 가도록 (위 수정 반영)
        base.put("memberId",  memberId);
        base.put("ci",        ci);
        base.put("chan",      "consent");

        // Access: roles 포함, typ=access
        Map<String, Object> accessClaims = new HashMap<>(base);
        accessClaims.put("roles", roles == null ? List.of() : roles);
        accessClaims.put("typ", "access");

        // Refresh: roles 생략(권장), typ=refresh
        Map<String, Object> refreshClaims = new HashMap<>(base);
        refreshClaims.put("typ", "refresh");

        String access  = jwtUtils.generateToken(accessClaims, accessTtlMinutes);
        String refresh = jwtUtils.generateToken(refreshClaims, refreshTtlMinutes);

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
