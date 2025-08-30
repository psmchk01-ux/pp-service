package com.paysmpoint.ppservice.api.controller;

import com.paysmpoint.ppservice.api.dto.TokenValidateDto;
import com.paysmpoint.ppservice.api.dto.TokenValidateResponse;
import com.paysmpoint.ppservice.service.TokenValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pp/token")
public class TokenValidationController {


    private final TokenValidationService validationService;


    @PostMapping("/validate")
    public ResponseEntity<TokenValidateResponse> validate(@RequestBody TokenValidateDto req) {

        log.info("^^ req : {}", req);

        TokenValidateResponse res = validationService.validate(req);

        log.info("^^ token-res : {}", res.toString()    );

        return ResponseEntity.ok(res);
    }
}