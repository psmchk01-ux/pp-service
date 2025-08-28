package com.paysmpoint.ppservice.domain;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Partner {
    private Integer partnerIdx;
    private String pname;
    private String pip;
    private String phost;
    private String status;
}
