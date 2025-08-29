package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.api.dto.TokenValidateDto;
import com.paysmpoint.ppservice.api.dto.TokenValidateResponse;


public interface TokenValidationService {
    TokenValidateResponse validate(TokenValidateDto req);
}