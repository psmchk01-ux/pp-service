package com.paysmpoint.ppservice.global.filter;

import com.paysmpoint.ppservice.global.util.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // "Bearer " 이후의 토큰 부분만 추출

            try {
                // JWT 검증
                Claims claims = jwtUtils.validateToken(token);

                String memberId = claims.getSubject();
                List<String> roles = claims.get("roles", List.class);

                List<GrantedAuthority> authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

                // 권한 꺼내기 (사용 X)
//                Object raw = claims.get("roles");
//                List<GrantedAuthority> authorities = Collections.emptyList();
//                if (raw instanceof List<?>) {
//                    authorities = ((List<?>) raw).stream()
//                            .filter(Objects::nonNull)
//                            .map(Object::toString)
//                            .map(SimpleGrantedAuthority::new)
//                            .toList();
//                }


                // 인증 객체 생성
                Authentication authentication =
                        new UsernamePasswordAuthenticationToken(memberId, null, authorities);




                // SecurityContext에 저장
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.info("✅ JWT 인증 성공: {}", memberId);

            } catch (ExpiredJwtException e) {
                SecurityContextHolder.clearContext();
                log.warn("❌ JWT 만료: {}", e.getMessage());
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expired");
                return;
            } catch (JwtException e) {
                SecurityContextHolder.clearContext();
                log.error("❌ JWT 검증 실패: {}", e.getMessage());
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                return;
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
                log.error("❌ JWT 인증 실패: {}", e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return; // 인증 실패 시 요청 종료
            }
        }

        // 다음 필터로 진행
        filterChain.doFilter(request, response);
    }
}
