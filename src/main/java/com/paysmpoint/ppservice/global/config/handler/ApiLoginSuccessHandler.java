package com.paysmpoint.ppservice.global.config.handler;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.paysmpoint.ppservice.global.util.JwtUtils;
import com.paysmpoint.ppservice.security.CustomUserDetails;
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

    private final JwtUtils jwtUtils;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        Map<String, Object> claims = new HashMap<>();
        claims.put("memberId", userDetails.getMember().getMemberId());
        claims.put("name", userDetails.getMember().getMname());
        claims.put("email", userDetails.getMember().getEmail());
        claims.put("phone", userDetails.getMember().getPhone());
        claims.put("roles", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        String accessToken = jwtUtils.generateToken(claims, 120);
        String refreshToken = jwtUtils.generateToken(claims, 60 * 24 * 30);

        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        HashMap<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("accessToken", accessToken);
        tokenResponse.put("refreshToken", refreshToken);

        new ObjectMapper().writeValue(response.getWriter(), tokenResponse);

        log.info("accessToken -> {}  refreshToken -> {}", accessToken, refreshToken);
        log.info("로그인 성공 - 토큰 발급 완료 : {}", userDetails.getUsername());


        Gson gson = new Gson();

        String jsonStr = gson.toJson(claims);

        response.setContentType("application/json; charset=utf-8");
        PrintWriter printWriter = response.getWriter();
        printWriter.print(jsonStr);
        printWriter.close();


    }
}
