package com.paysmpoint.ppservice.domain;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberAuth {
    private Long memberAuthIdx;
    private Long memberIdx;
    private String authType;
    private String authValue;
    private String password;
    private Integer loginFailCount;
    private LocalDateTime lastLoginAt;
    private LocalDateTime passwordUpdatedAt;
    private String createdBy;
    private LocalDateTime createdAt;
}
