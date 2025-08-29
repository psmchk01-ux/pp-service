package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.api.dto.MemberIdentifyDto;
import com.paysmpoint.ppservice.api.dto.MemberIdentifyResponse;


public interface IdentifyService {
    MemberIdentifyResponse identify(MemberIdentifyDto req, String baseUrl);
}