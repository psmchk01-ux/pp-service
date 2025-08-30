package com.paysmpoint.ppservice.api.controller;


import com.paysmpoint.ppservice.api.dto.MemberIdentifyDto;
import com.paysmpoint.ppservice.api.dto.MemberIdentifyResponse;
import com.paysmpoint.ppservice.service.IdentifyService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pp/member")
public class MemberIdentifyController {

    private final IdentifyService identifyService;

    @PostMapping("/identify")
    public ResponseEntity<MemberIdentifyResponse> identify(@RequestBody MemberIdentifyDto dto, HttpServletRequest request) {

        log.info("^^ identify-dto : {} ", dto);

        String baseUrl = String.format("%s://%s", request.getScheme(), request.getServerName());
        int port = request.getServerPort();
        if (!(port == 80 || port == 443)) baseUrl += (":" + port);

        log.info("^^ identify-baseUrl : {} ", baseUrl);


        MemberIdentifyResponse res = identifyService.identify(dto, baseUrl, request);

        log.info("^^ identify-res : {} ", res.toString());

        return ResponseEntity.ok(res);
    }

}
