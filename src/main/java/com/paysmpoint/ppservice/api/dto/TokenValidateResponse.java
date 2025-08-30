package com.paysmpoint.ppservice.api.dto;

import lombok.Data;

@Data
public class TokenValidateResponse {
    private String status; // VALID | EXPIRED | REVOKED | INVALID | NOT_FOUND
    // 내부 식별자 (memberIdx를 문자열로 반환)
    private String memberIdx;
    private String expiresAt; // ISO-8601 (있을 때만)
    private String reason; // 상세 사유(옵션)
}
