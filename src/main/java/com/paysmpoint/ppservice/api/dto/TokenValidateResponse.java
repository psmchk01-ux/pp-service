package com.paysmpoint.ppservice.api.dto;

import lombok.Data;

@Data
public class TokenValidateResponse {
    private String status; // VALID | EXPIRED | REVOKED | INVALID | NOT_FOUND
    private String memberId; // 내부 회원 식별자 (있을 때만)
    private String expiresAt; // ISO-8601 (있을 때만)
    private String reason; // 상세 사유(옵션)
}
