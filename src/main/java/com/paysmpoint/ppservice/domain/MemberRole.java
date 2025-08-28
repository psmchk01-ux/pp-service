package com.paysmpoint.ppservice.domain;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberRole {
    private Long memberIdx;
    private Integer roleIdx;
}
