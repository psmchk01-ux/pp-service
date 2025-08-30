package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.api.dto.MemberIdentifyDto;
import com.paysmpoint.ppservice.api.dto.MemberIdentifyResponse;
import jakarta.servlet.http.HttpServletRequest;


public interface IdentifyService {
    MemberIdentifyResponse identify(MemberIdentifyDto req, String baseUrl, HttpServletRequest request);
}