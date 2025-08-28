package com.paysmpoint.ppservice.domain;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    private Integer roleIdx;
    private String roleUser;
    private String description;
}
