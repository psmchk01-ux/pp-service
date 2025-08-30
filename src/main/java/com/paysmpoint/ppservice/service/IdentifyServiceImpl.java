package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.api.dto.MemberIdentifyDto;
import com.paysmpoint.ppservice.api.dto.MemberIdentifyResponse;
import com.paysmpoint.ppservice.domain.Member;
import com.paysmpoint.ppservice.mapper.MemberMapper;
import com.paysmpoint.ppservice.service.IdentifyService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
public class IdentifyServiceImpl implements IdentifyService {

    private final MemberMapper memberMapper;
    private final AuthTokenIssuer authTokenIssuer; // 약관동의 후/회원 존재 시 토큰 발급 담당

    @Override
    public MemberIdentifyResponse identify(MemberIdentifyDto req, String baseUrl, HttpServletRequest request) {
        MemberIdentifyResponse res = new MemberIdentifyResponse();
        try {
            Long memberIdx = memberMapper.selectIdByCiAndMemberId(req.getCi(), req.getMemberId());

            log.info("^^ IdentifyServiceImpl-memberIdx : {} ", memberIdx);

            // 회원 존재 (토큰 발급)
            if (memberIdx != null) {
                var pair = authTokenIssuer.issueFor(memberIdx, req.getMemberId(), req.getCi(), request);

                res.setStatus("EXISTING");
                res.setMemberIdx(String.valueOf(memberIdx));
                res.setMemberId(req.getMemberId());
                res.setMname(req.getMname());
                res.setEmail(req.getEmail());
                res.setPhone(req.getPhone());

                // !!!!! 회원 정보가 있다면 토큰 발급한다. (구현 해야함)
                res.setAccessToken(pair.accessToken());
                res.setRefreshToken(pair.refreshToken());
                res.setAccessExpiresAt(pair.accessExpiresAtIso());
                res.setRefreshExpiresAt(pair.refreshExpiresAtIso());

                return res;
            }

            // 미존재 → 동의 필요 (동의 화면 제공 , basUrl)
            String consentUrl = buildConsentUrl(baseUrl, req);
            res.setStatus("NEW_NEEDS_CONSENT");
            res.setConsentUrl(consentUrl);
            // 회원정보 그대로 반환 (consentUrl input 사용)
            res.setMemberId(req.getMemberId());
            res.setMname(req.getMname());
            res.setEmail(req.getEmail());
            res.setPhone(req.getPhone());

            log.info("^^ IdentifyServiceImpl-res : {} ", res.toString());

            return res;
        } catch (Exception e) {
            log.error("identify error", e);
            res.setStatus("ERROR");
            res.setMessage(e.getClass().getSimpleName());
            return res;
        }
    }


    private String buildConsentUrl(String baseUrl, MemberIdentifyDto req) throws UnsupportedEncodingException {
        String q = String.format("shop_id=%s&ci=%s&member_id=%s&mname=%s&email=%s&phone=%s&callbackUrl=%s",
                enc(req.getShopId()), enc(req.getCi()), enc(req.getMemberId()), enc(req.getMname()), enc(req.getEmail()), enc(req.getPhone()), enc(req.getCallbackUrl()));
        return baseUrl + "/pp/consent?" + q;
    }


    private String enc(String s) throws UnsupportedEncodingException {
        return s == null ? "" : URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}