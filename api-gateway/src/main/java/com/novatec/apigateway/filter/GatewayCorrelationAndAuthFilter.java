package com.novatec.apigateway.filter;

import com.novatec.apigateway.web.AuthController;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GatewayCorrelationAndAuthFilter extends OncePerRequestFilter {
    public static final String CORRELATION_HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";
    private static final Set<String> METODOS_ESCRITURA = Set.of("POST", "PUT", "PATCH", "DELETE");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String headerCorr = request.getHeader(CORRELATION_HEADER);
        String correlationId = (headerCorr == null || headerCorr.isBlank())
                ? UUID.randomUUID().toString()
                : headerCorr.trim();

        MDC.put(MDC_KEY, correlationId);
        response.setHeader(CORRELATION_HEADER, correlationId);

        String cookieToken = extraerCookie(request);
        if (cookieToken != null && METODOS_ESCRITURA.contains(request.getMethod())) {
            if (!"XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                MDC.remove(MDC_KEY);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        String resolvedAuth = (authHeader != null && !authHeader.isBlank())
                ? authHeader
                : (cookieToken != null ? "Bearer " + cookieToken : null);

        HttpServletRequest wrapped = new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                if (CORRELATION_HEADER.equalsIgnoreCase(name)) {
                    return correlationId;
                }
                if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(name) && resolvedAuth != null) {
                    return resolvedAuth;
                }
                return super.getHeader(name);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                if (CORRELATION_HEADER.equalsIgnoreCase(name)) {
                    return Collections.enumeration(List.of(correlationId));
                }
                if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(name) && resolvedAuth != null) {
                    return Collections.enumeration(List.of(resolvedAuth));
                }
                return super.getHeaders(name);
            }
        };

        try {
            request.setAttribute("resolvedAuth", resolvedAuth);
            request.setAttribute("resolvedCorrelationId", correlationId);
            filterChain.doFilter(wrapped, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private String extraerCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(c -> AuthController.SESSION_COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .filter(v -> v != null && !v.isBlank())
                .findFirst()
                .orElse(null);
    }
}
