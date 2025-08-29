package com.paysmpoint.ppservice.service;


import com.paysmpoint.ppservice.domain.MemberToken;
import com.paysmpoint.ppservice.global.util.JwtUtils;
import com.paysmpoint.ppservice.mapper.MemberTokenMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class TokenServiceImpl implements TokenService {
    private final MemberTokenMapper memberTokenMapper;
    private final JwtUtils jwtUtils;

    @Value("${jwt.access-token-validity-seconds:3600}")
    private long accessTtlSecondsFallback; // 60분 기본


    @Value("${jwt.refresh-token-validity-seconds:2592000}")
    private long refreshTtlSecondsFallback; // 30일 기본


    @Override
    public void saveOrRotate(Long memberIdx, String accessToken, String refreshToken, HttpServletRequest request) {
        // 1) 기존 토큰 모두 폐기
        memberTokenMapper.updateAllByMember(memberIdx);


        // 2) 만료 시각 계산 (JwtUtils에서 만료 추출 실패 시 Fallback)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime accessExp = extractExpiration(accessToken)
                .orElse(now.plusSeconds(accessTtlSecondsFallback));
        LocalDateTime refreshExp = extractExpiration(refreshToken)
                .orElse(now.plusSeconds(refreshTtlSecondsFallback));


        // 3) 요청 메타데이터 수집
        String userAgent = Optional.ofNullable(request.getHeader("User-Agent")).orElse("unknown");
        String ip = extractClientIp(request);


        // 4) 저장
        MemberToken token = MemberToken.builder()
                .memberIdx(memberIdx)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresAt(accessExp)
                .refreshExpiresAt(refreshExp)
                .deviceInfo(truncate(userAgent, 255))
                .ipAddress(truncate(ip, 64))
                .createdBy("auth-success-handler")
                .createdAt(now)
                .revoked(Boolean.FALSE)
                .build();


        memberTokenMapper.insert(token);
        log.debug("Saved new token pair for memberIdx={} tokenId={}", memberIdx, token.getMemberTokenIdx());
    }



    @Override
    @Transactional(readOnly = true)
    public List<MemberToken> listActiveSessions(Long memberIdx) {
        return memberTokenMapper.selectActiveByMember(memberIdx, LocalDateTime.now());
    }


    @Override
    public void revokeAll(Long memberIdx) {
        memberTokenMapper.updateAllByMember(memberIdx);
    }


    @Override
    public void revokeById(Long memberTokenIdx) {
        memberTokenMapper.updateById(memberTokenIdx);
    }




    /** 토큰의 만료 시각 가져오기 */
    private Optional<LocalDateTime> extractExpiration(String jwt) {
        try {
            Date exp = jwtUtils.getExpiration(jwt); // JwtUtils에 getExpiration(String) 메서드가 있어야 합니다.
            if (exp == null) return Optional.empty();
            return Optional.of(LocalDateTime.ofInstant(exp.toInstant(), ZoneId.systemDefault()));
        } catch (Exception e) {
            log.warn("Failed to parse JWT expiration. Using fallback TTL. cause={}", e.toString());
            return Optional.empty();
        }
    }


    private String extractClientIp(HttpServletRequest request) {
        String[] headerCandidates = {
                "X-Forwarded-For",
                "X-Real-IP",
                "CF-Connecting-IP",
                "X-Forwarded-Host"
        };
        for (String h : headerCandidates) {
            String v = request.getHeader(h);
            if (v != null && !v.isBlank()) {
// X-Forwarded-For: client, proxy1, proxy2 ...
                String first = v.split(",")[0].trim();
                return first;
            }
        }
        return request.getRemoteAddr();
    }


    private String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }
}
