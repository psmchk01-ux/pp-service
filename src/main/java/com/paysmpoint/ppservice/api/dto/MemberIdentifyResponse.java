package com.paysmpoint.ppservice.api.dto;

import lombok.Data;


@Data
public class MemberIdentifyResponse {
    private String status; // EXISTING | NEW_NEEDS_CONSENT | INVALID_SIGNATURE | NON_MEMBER | ERROR
    private String memberIdx; // EXISTING일 때만 세팅
    private String memberId; // EXISTING일 때만 세팅
    private String mname; // 옵션
    private String email; // 옵션
    private String phone; // 옵션
    private String consentUrl; // NEW_NEEDS_CONSENT일 때 iFrame src
    private String message;

    // 토큰(회원 존재 시 즉시 발급)
    private String accessToken;
    private String refreshToken;
    private String accessExpiresAt;   // ISO-8601
    private String refreshExpiresAt;  // ISO-8601
}