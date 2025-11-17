package com.example.photos.filter;

import com.example.photos.config.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class AntiHotlinkFilter extends OncePerRequestFilter {
    private final AppProperties properties;

    public AntiHotlinkFilter(AppProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String referer = request.getHeader("Referer");
        List<String> allow = properties.getSecurity().getRefererAllowlist();
        boolean ok;
        if (!StringUtils.hasText(referer)) {
            ok = allow.contains(""); // 允许空Referer
        } else {
            ok = allow.stream().anyMatch(referer::startsWith);
        }
        if (!ok) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.getWriter().write("Forbidden: hotlink not allowed");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
