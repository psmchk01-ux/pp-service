package com.paysmpoint.ppservice.api.dto;

import lombok.Data;

@Data
public class TokenValidateDto {
    private String token; // "Bearer ..." 또는 raw JWT
    private String shopId; // optional
    private String deviceInfo; // optional
}


