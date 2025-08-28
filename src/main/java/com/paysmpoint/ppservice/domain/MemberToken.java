package com.paysmpoint.ppservice.domain;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberToken {
    private Long memberTokenIdx;
    private Long memberIdx;
    private String accessToken;
    private String refreshToken;
    private LocalDateTime expiresAt;
    private LocalDateTime refreshExpiresAt;
    private String deviceInfo;
    private String ipAddress;
    private String createdBy;
    private LocalDateTime createdAt;
    private Boolean revoked;
}