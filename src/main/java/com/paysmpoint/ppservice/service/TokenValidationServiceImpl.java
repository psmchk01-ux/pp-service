package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.api.dto.TokenValidateDto;
import com.paysmpoint.ppservice.api.dto.TokenValidateResponse;
import com.paysmpoint.ppservice.domain.MemberToken;
import com.paysmpoint.ppservice.mapper.MemberTokenMapper;
import com.paysmpoint.ppservice.global.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

@Log4j2
@Service
@RequiredArgsConstructor
public class TokenValidationServiceImpl implements TokenValidationService {


    private final MemberTokenMapper tokenMapper;
    private final JwtUtils jwtUtils;


    @Override
    public TokenValidateResponse validate(TokenValidateDto dto) {
        TokenValidateResponse res = new TokenValidateResponse();
        String token = Optional.ofNullable(dto.getToken()).orElse("");

        log.info("^^ TokenValidationService-token : {}", token);

        // 1) JWT 서명/파싱 및 만료 검사
        String memberIdx;   // idx 를 문자열로 사용하자
        Date exp;
        try {
            memberIdx = jwtUtils.getUsernameFromToken(token);

            log.info("^^ TokenValidationService-memberId? : {}", memberIdx);

            exp = jwtUtils.getExpiration(token);
            if (exp == null) {
                res.setStatus("INVALID");
                res.setReason("no_exp_claim");
                return res;
            }
            LocalDateTime expLdt = LocalDateTime.ofInstant(exp.toInstant(), ZoneId.systemDefault());
            res.setExpiresAt(expLdt.toString());
            if (expLdt.isBefore(LocalDateTime.now())) {
                res.setStatus("EXPIRED");
                res.setReason("expired");
                res.setMemberIdx(memberIdx);
                return res;
            }
        } catch (Exception e) {
            log.warn("^^ JWT parse/verify failed: {}", e.toString());
            res.setStatus("INVALID");
            res.setReason("signature_invalid_or_malformed");
            return res;
        }


        // 2) DB 상태 확인 (revoked / refresh 윈도우)
        String raw = stripBearer(token);
        MemberToken mt = tokenMapper.selectByAccessToken(raw);
        if (mt == null) {
            res.setStatus("NOT_FOUND");
            res.setReason("token_not_in_db");
            res.setMemberIdx(memberIdx);
            return res;
        }
        if (Boolean.TRUE.equals(mt.getRevoked())) {
            res.setStatus("REVOKED");
            res.setReason("revoked");
            res.setMemberIdx(String.valueOf(mt.getMemberIdx()));
            return res;
        }
        if (mt.getRefreshExpiresAt() != null && mt.getRefreshExpiresAt().isBefore(LocalDateTime.now())) {
            res.setStatus("EXPIRED");
            res.setReason("refresh_window_expired");
            res.setMemberIdx(String.valueOf(mt.getMemberIdx()));
            return res;
        }


        // 3) 통과
        res.setStatus("VALID");
        res.setMemberIdx(String.valueOf(mt.getMemberIdx())); // 내부 PK 기준 반환
        return res;
    }


    private String stripBearer(String t) {
        return t != null && t.startsWith("Bearer ") ? t.substring(7) : t;
    }
}