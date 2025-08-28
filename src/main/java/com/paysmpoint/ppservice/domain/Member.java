package com.paysmpoint.ppservice.domain;


import lombok.*;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member {
    private Long memberIdx;
    private Integer partnerIdx;
    private String memberId;
    private String passwd;
    private String mname;
    private String email;
    private String phone;
    private String nickname;
    private String memberType;
    private Boolean social;
    private String ci;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String status;
}