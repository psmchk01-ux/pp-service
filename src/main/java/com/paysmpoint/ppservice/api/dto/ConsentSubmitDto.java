package com.paysmpoint.ppservice.api.dto;

import lombok.Data;

@Data
public class ConsentSubmitDto {
    private String shopId;
    private String ci;
    private String memberId;
    private String mname; // 옵션
    private String email; // 옵션
    private String phone; // 옵션
    private boolean terms1;
    private boolean terms2;
    private boolean terms3;
    private String callbackUrl; // 외부몰 콜백 URL
}