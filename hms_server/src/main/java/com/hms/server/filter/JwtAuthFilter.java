package com.hms.server.filter;

import com.hms.server.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器：从 Header 解析 Bearer Token，将 userId 放入 request 属性
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String ATTR_USER_ID = "userId";
    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String PREFIX_BEARER = "Bearer ";

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String auth = request.getHeader(HEADER_AUTHORIZATION);
        if (auth != null && auth.startsWith(PREFIX_BEARER)) {
            String token = auth.substring(PREFIX_BEARER.length()).trim();
            Integer userId = jwtUtil.parseUserId(token);
            if (userId != null) {
                request.setAttribute(ATTR_USER_ID, userId);
            }
        }
        filterChain.doFilter(request, response);
    }
}
