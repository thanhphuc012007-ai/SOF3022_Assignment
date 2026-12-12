package poly.edu.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Ghi log mọi request: URL, HTTP method, username, role, thời gian, allowed/blocked.
 */
@Component
public class LogInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger("poly.edu.access");
    private static final String START_ATTR = "log.start";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Object start = request.getAttribute(START_ATTR);
        long duration = start instanceof Long value ? System.currentTimeMillis() - value : 0;
        String decision = String.valueOf(request.getAttribute(AuthInterceptor.DECISION_ATTR));
        if ("null".equals(decision)) {
            decision = "ALLOWED";
        }
        LOGGER.info("[ACCESS] {} | {} {} | user={} role={} | {} ms | {}",
                LocalDateTime.now().format(TIME_FORMAT),
                request.getMethod(),
                fullPath(request),
                request.getAttribute("auth.user"),
                request.getAttribute("auth.role"),
                duration,
                decision);
    }

    private String fullPath(HttpServletRequest request) {
        String query = request.getQueryString();
        return request.getRequestURI() + (query == null || query.isBlank() ? "" : "?" + query);
    }
}
