package com.paysmpoint.ppservice.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Builder;
import lombok.Value;

public interface TokenPairGuard {
    AuthResult authenticateOrRefresh(String accessToken, String refreshToken, HttpServletRequest request);

    @Value
    @Builder
    class AuthResult {
        boolean ok;                 // 인증 성공 (업무 처리 가능)
        Long memberIdx;             // 인증된 회원
        boolean rotated;            // 서버가 새 토큰 페어 발급했는가
        String newAccessToken;      // rotated=true일 때만
        String newRefreshToken;     // rotated=true일 때만
        String failReason;          // ok=false일 때: BOTH_EXPIRED / INVALID / REVOKED ...
    }
}