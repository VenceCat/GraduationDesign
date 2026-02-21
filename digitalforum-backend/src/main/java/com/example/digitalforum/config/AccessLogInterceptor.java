package com.example.digitalforum.config;

import com.example.digitalforum.entity.AccessLog;
import com.example.digitalforum.repository.AccessLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AccessLogInterceptor implements HandlerInterceptor {

    @Autowired private AccessLogRepository accessLogRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("_startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        String path = request.getRequestURI();
        if (path.contains("/api/admin/")) return;
        long duration = System.currentTimeMillis() - (long) request.getAttribute("_startTime");
        AccessLog log = new AccessLog();
        log.setPath(path);
        log.setMethod(request.getMethod());
        log.setIp(getClientIp(request));
        log.setStatusCode(response.getStatus());
        log.setDurationMs(duration);
        log.setIsPageView("GET".equals(request.getMethod()) &&
            (path.startsWith("/api/posts") || path.startsWith("/api/devices")));
        String userIdParam = request.getParameter("userId");
        if (userIdParam != null) {
            try { log.setUserId(Long.parseLong(userIdParam)); } catch (NumberFormatException ignored) {}
        }
        accessLogRepository.save(log);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) ip = request.getRemoteAddr();
        return ip.split(",")[0].trim();
    }
}
