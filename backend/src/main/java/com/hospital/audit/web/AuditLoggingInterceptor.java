package com.hospital.audit.web;

import com.hospital.audit.entity.AuditLog;
import com.hospital.audit.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuditLoggingInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(AuditLoggingInterceptor.class);
    private static final String START_TIME = AuditLoggingInterceptor.class.getName() + ".START";
    private final AuditLogService auditLogService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception exception) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/v1/") || path.startsWith("/api/v1/auth/")) return;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actor = auth != null && auth.isAuthenticated() &&
            !"anonymousUser".equals(auth.getName()) ? auth.getName() : "ANONYMOUS";

        String method = request.getMethod();
        String action = switch (method) {
            case "GET", "HEAD" -> "READ";
            case "POST" -> "CREATE";
            case "PUT", "PATCH" -> "UPDATE";
            case "DELETE" -> "DELETE";
            default -> "OTHER";
        };

        String resource = resourceName(path);
        Object started = request.getAttribute(START_TIME);
        long duration = started instanceof Long value
            ? Math.max(0, System.currentTimeMillis() - value) : 0;

        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null && userAgent.length() > 500) userAgent = userAgent.substring(0, 500);

        try {
            auditLogService.record(new AuditLog(actor, action, resource, path,
                method, response.getStatus(), request.getRemoteAddr(), userAgent, duration));
        } catch (RuntimeException ex) {
            // Audit storage failure must be visible to operators, but must not mask the API response.
            log.error("Unable to persist audit event for {} {}", method, path, ex);
        }
    }

    private String resourceName(String path) {
        String[] parts = path.split("/");
        for (int i = 0; i < parts.length; i++) {
            if ("api".equals(parts[i]) && i + 2 < parts.length) return parts[i + 2];
        }
        return "unknown";
    }
}
