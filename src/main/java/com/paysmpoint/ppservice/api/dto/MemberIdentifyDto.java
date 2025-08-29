package com.paysmpoint.ppservice.api.dto;


import lombok.Data;

@Data
public class MemberIdentifyDto {
    private String shopId; // 서명 검증이 필요하면 shop secret 사용 (아래 Service 참조)
    private String ci;
    private String memberId;
    private String mname; // 옵션
    private String email; // 옵션
    private String phone; // 옵션
    private String callbackUrl; // 외부몰 콜백 URL (동의 후 결과 통지용)
    private Long timestamp; // 옵션: 시그니처 검증 시 사용
    private String nonce; // 옵션
    private String hash; // 옵션: HMAC-SHA256
}