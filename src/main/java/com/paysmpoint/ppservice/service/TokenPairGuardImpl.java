package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.domain.MemberToken;
import com.paysmpoint.ppservice.mapper.MemberTokenMapper;
import com.paysmpoint.ppservice.global.util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Log4j2
@Service
@RequiredArgsConstructor
public class TokenPairGuardImpl implements TokenPairGuard {

    private final JwtUtils jwtUtils;
    private final MemberTokenMapper tokenMapper;
    private final TokenService tokenService;

    @Override
    public AuthResult authenticateOrRefresh(String access, String refresh, HttpServletRequest request) {
        String at = strip(access);
        String rt = strip(refresh);

        // 1) 액세스 먼저 검사
        try {
            jwtUtils.validateToken(at); // 유효/미만료/서명 OK → 여기서 끝
            Long memberIdx = Long.valueOf(jwtUtils.getUsernameFromToken(at)); // sub에 memberIdx 저장했다고 가정
            return AuthResult.builder().ok(true).memberIdx(memberIdx).rotated(false).build();
        } catch (Exception e) {
            // 액세스 만료 또는 무효 → 리프레시로 시도
        }

        // 2) 리프레시 검증 (DB + JWT)
        //    리프레시 토큰 없거나 만료되면 리턴 (다시 /api/pp/token/validate API 호출)
        MemberToken mt = tokenMapper.selectByRefreshToken(rt);
        if (mt == null || Boolean.TRUE.equals(mt.getRevoked())) {
            return AuthResult.builder().ok(false).failReason("INVALID").build();
        }
        if (mt.getRefreshExpiresAt() == null || mt.getRefreshExpiresAt().isBefore(LocalDateTime.now())) {
            return AuthResult.builder().ok(false).failReason("BOTH_EXPIRED").build();
        }
        try {
            jwtUtils.validateToken(rt);
        } catch (Exception e) {
            return AuthResult.builder().ok(false).failReason("BOTH_EXPIRED").build();
        }

        // 3) 새 페어 발급 + 저장(회전)
        //    여기까지 왔다는 것은 accessToken 만료, refreshToken 유효 상태라는것
        Long memberIdx = mt.getMemberIdx();
        String newAccess  = jwtUtils.generateAccessToken(memberIdx);
        String newRefresh = jwtUtils.generateRefreshToken(memberIdx);
        tokenService.saveOrRotate(memberIdx, newAccess, newRefresh, request);

        return AuthResult.builder()
                .ok(true)
                .memberIdx(memberIdx)
                .rotated(true)
                .newAccessToken(newAccess)
                .newRefreshToken(newRefresh)
                .build();
    }

    private String strip(String v) {
        if (v == null) return null;
        return v.startsWith("Bearer ") ? v.substring(7).trim() : v.trim();
    }
}