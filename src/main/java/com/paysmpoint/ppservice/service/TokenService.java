package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.domain.MemberToken;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface TokenService {
    /** 토큰 발급,저장, 기존 토큰 갱신*/
    void saveOrRotate(Long memberIdx, String accessToken, String refreshToken, HttpServletRequest request);

    List<MemberToken> listActiveSessions(Long memberIdx);

    void revokeAll(Long memberIdx);

    void revokeById(Long memberTokenIdx);
}
