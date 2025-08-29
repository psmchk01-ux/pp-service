package com.paysmpoint.ppservice.api.dto;

public record TokenIssueResult(
        Long memberIdx,
        String accessToken,
        String refreshToken,
        String accessExpiresAt,   // ISO-8601
        String refreshExpiresAt   // ISO-8601
) {}