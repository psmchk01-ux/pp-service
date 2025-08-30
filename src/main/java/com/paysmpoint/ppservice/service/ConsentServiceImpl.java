package com.paysmpoint.ppservice.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.paysmpoint.ppservice.api.dto.ConsentSubmitDto;
import com.paysmpoint.ppservice.api.dto.TokenIssueResult;
import com.paysmpoint.ppservice.domain.Member;
import com.paysmpoint.ppservice.mapper.MemberMapper;
import com.paysmpoint.ppservice.mapper.PartnerMapper;
import com.paysmpoint.ppservice.mapper.TermsAgreementMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;

@Log4j2
@Service
@RequiredArgsConstructor
public class ConsentServiceImpl implements ConsentService {


    private final MemberMapper memberMapper;
    private final TermsAgreementMapper termsMapper;
    private final AuthTokenIssuer authTokenIssuer;
    private final PartnerMapper partnerMapper;
    private final MemberRoleService memberRoleService;


    @Override
    @Transactional
    public TokenIssueResult submitAndNotify(ConsentSubmitDto req) {

        // 0) 파트너 확인
        Integer partnerIdx = partnerMapper.selectIdxByPcode(req.getShopId()); // or req.getPcode()
        if (partnerIdx == null) {
            throw new IllegalArgumentException("Unknown partner pcode: " + req.getShopId());
        }

        log.info("^^ partnerIdx : {}", partnerIdx);

        // 1) 회원 없으면 생성
        Long memberIdx = memberMapper.selectIdByCiAndMemberId(req.getCi(), req.getMemberId());
        if (memberIdx == null) {
            Member m = new Member();
            m.setPartnerIdx(partnerIdx);
            m.setCi(req.getCi());
            m.setMemberId(req.getMemberId());
            m.setMname(req.getMname());
            m.setEmail(req.getEmail());
            m.setPhone(req.getPhone());
            m.setPasswd("XXXX");
            m.setMemberType("NORMAL");
            m.setSocial(false);
            memberMapper.insert(m);
            memberIdx = m.getMemberIdx();
            memberRoleService.assignDefaultRole(memberIdx); // 권한 생성
        }
        // 2) 약관 동의 저장
        termsMapper.insert(memberIdx, req.isTerms1(), req.isTerms2(), req.isTerms3());

        // 3) 토큰 발급(+DB 저장/회전까지)
        var request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        var pair = authTokenIssuer.issueFor(memberIdx, req.getMemberId(), req.getCi(), request);


        // 3) 외부몰 콜백 호출 (RestTemplate)
        if (req.getCallbackUrl() != null && !req.getCallbackUrl().isBlank()) {
            try {
                RestTemplate rt = new RestTemplate();
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                CallbackPayload payload = new CallbackPayload(
                        "CONSENT_ACCEPTED",
                        req.getCi(),
                        req.getMemberId(),      // 외부몰 user_id 에코
                        memberIdx,              // 우리 PK
                        pair.accessToken(),
                        pair.refreshToken(),
                        pair.accessExpiresAtIso(),
                        pair.refreshExpiresAtIso()
                );

                rt.postForEntity(req.getCallbackUrl(), new HttpEntity<>(payload, headers), Void.class);

                log.info("Callback to {} success", req.getCallbackUrl());
            } catch (Exception e) {
                log.warn("Callback failed to {} : {}", req.getCallbackUrl(), e.getMessage());
            }
        }
        return new TokenIssueResult(
                memberIdx,
                pair.accessToken(),
                pair.refreshToken(),
                pair.accessExpiresAtIso(),
                pair.refreshExpiresAtIso()
        );
    }


    record CallbackPayload(
            String status,
            String ci,
            @JsonProperty("member_id")            String memberId,
            @JsonProperty("member_idx")         Long memberIdx,
            @JsonProperty("access_token")       String accessToken,
            @JsonProperty("refresh_token")      String refreshToken,
            @JsonProperty("access_expires_at")  String accessExpiresAt,
            @JsonProperty("refresh_expires_at") String refreshExpiresAt
    ) {}
}