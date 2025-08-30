package com.paysmpoint.ppservice.global.config;


import com.paysmpoint.ppservice.global.config.handler.ApiLoginFailHandler;
import com.paysmpoint.ppservice.global.config.handler.ApiLoginSuccessHandler;
import com.paysmpoint.ppservice.global.filter.JwtAuthenticationFilter;
import com.paysmpoint.ppservice.global.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@Log4j2
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {
//    public SecurityConfig(JwtUtils jwtUtils) {
//        this.jwtUtils = jwtUtils;
//    }

    private final ApiLoginSuccessHandler apiLoginSuccessHandler;
    private final ApiLoginFailHandler apiLoginFailHandler;
    private final CorsProperties corsProperties;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtUtils jwtUtils) throws Exception {
        log.info("^^-------------------- security config ---------------------");

        http.cors(httpSecurityCorsConfigurer -> {
            httpSecurityCorsConfigurer.configurationSource(corsConfigurationSource());
        });

        http.sessionManagement(sessionConfig -> sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.csrf(AbstractHttpConfigurer::disable);

        // ★ iFrame 허용: X-Frame-Options 비활성 + CSP frame-ancestors 화이트리스트
        http.headers(h -> h
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::disable) // X-Frame-Options 제거(기본 DENY 제거)
                .contentSecurityPolicy(csp -> csp.policyDirectives(buildFrameAncestorsDirective()))
        );

        http.formLogin(config -> {
            config.loginPage("/login");
            config.loginProcessingUrl("/login_process");
            config.successHandler(apiLoginSuccessHandler);
            config.failureHandler(apiLoginFailHandler);
        });

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(
                        "/login", "/login_process", "/public/**", "/error",
                        "/pp/consent", "/pp/consent/submit"              // ★ 약관 iFrame/제출 허용
                ).permitAll()

                // 외부 쇼핑몰 연동용 API 허용
                .requestMatchers("/api/pp/token/validate").permitAll()
                .requestMatchers("/api/pp/member/identify").permitAll()
               // .requestMatchers("/api/pp/points/query").permitAll()

                .anyRequest().authenticated()
        );

        http.logout(LogoutConfigurer::permitAll);

        http.addFilterBefore(new JwtAuthenticationFilter(jwtUtils), UsernamePasswordAuthenticationFilter.class);

        return http.build();

    }




    /**
     * CORS 정책 설정
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        //configuration.setAllowedHeaders(Arrays.asList("Authorization", "Cache-Control", "Content-Type"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L); // 1시간 캐시, Preflight 빈도 제한

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }


    /**
     * frame-ancestors CSP 지시어 문자열 구성
     * 예: "frame-ancestors https://partner1.example.com https://partner2.example.com"
     */
    private String buildFrameAncestorsDirective() {
        // cors.allowed-origins 목록을 그대로 사용 (필요 시 로컬 테스트 도메인 추가 가능)
        String allowList = corsProperties.getAllowedOrigins()
                .stream()
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining(" "));
        // 필요하면 'self'를 포함하려면 아래처럼 추가:
        // allowList = "'self' " + allowList;
        String directive = "frame-ancestors " + allowList;
        log.info("CSP frame-ancestors: {}", directive);
        return directive;
    }


}
