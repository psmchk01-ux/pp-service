package com.paysmpoint.ppservice.service;

import com.paysmpoint.ppservice.api.dto.ConsentSubmitDto;
import com.paysmpoint.ppservice.api.dto.TokenIssueResult;

public interface ConsentService {
    TokenIssueResult submitAndNotify(ConsentSubmitDto req);
}
