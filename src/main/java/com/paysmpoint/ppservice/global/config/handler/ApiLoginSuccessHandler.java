package com.paysmpoint.ppservice.global.config.handler;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.paysmpoint.ppservice.global.util.JwtUtils;
import com.paysmpoint.ppservice.security.CustomUserDetails;
import com.paysmpoint.ppservice.service.AuthTokenIssuer;
import com.paysmpoint.ppservice.service.TokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Log4j2
@Component
@RequiredArgsConstructor
public class ApiLoginSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthTokenIssuer authTokenIssuer;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        var pair = authTokenIssuer.issueFor(userDetails.getMember().getMemberIdx(), userDetails.getMember().getMemberId(), userDetails.getMember().getCi(), request);

        Map<String, Object> claims = new HashMap<>();
        claims.put("memberId", userDetails.getMember().getMemberId());
        claims.put("access_token", pair.accessToken());
        claims.put("refresh_token", pair.refreshToken());
        claims.put("access_expires_at", pair.accessExpiresAtIso());
        claims.put("refresh_expires_at", pair.refreshExpiresAtIso());
        claims.put("roles", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        response.setContentType("application/json; charset=utf-8");
        response.getWriter().print(new Gson().toJson(claims));
        response.getWriter().close();

        log.info("accessToken -> {}  refreshToken -> {}  access_expires_at -> {}  refresh_expires_at -> {}", pair.accessToken(), pair.refreshToken(), pair.accessExpiresAtIso(), pair.refreshExpiresAtIso());
        log.info("로그인 성공 - 토큰 발급 완료 : {}", userDetails.getUsername());


        Gson gson = new Gson();
        String jsonStr = gson.toJson(claims);
        response.setContentType("application/json; charset=utf-8");
        PrintWriter printWriter = response.getWriter();
        printWriter.print(jsonStr);
        printWriter.close();


    }
}
