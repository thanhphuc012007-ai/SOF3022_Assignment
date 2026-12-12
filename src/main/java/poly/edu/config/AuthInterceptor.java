package poly.edu.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import poly.edu.model.SessionUser;

import java.io.IOException;

/**
 * Kiểm soát tập trung quyền truy cập URL theo ma trận phân quyền của assignment.
 * Không kiểm tra quyền thủ công rải rác trong từng Controller.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER = "currentUser";
    public static final String REDIRECT_AFTER_LOGIN = "redirectAfterLogin";
    public static final String DECISION_ATTR = "auth.decision";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String path = pathOf(request);
        HttpSession session = request.getSession();
        SessionUser user = (SessionUser) session.getAttribute(SESSION_USER);

        boolean allowed;
        String reason;
        if (isPublic(path)) {
            allowed = true;
            reason = "PUBLIC";
        } else if (path.equals("/admin") || path.startsWith("/admin/")) {
            allowed = user != null && user.isAdmin();
            reason = "ADMIN";
        } else if (path.equals("/consultant/schedule") || path.startsWith("/consultant/schedule/")) {
            allowed = user != null && (user.isConsultant() || user.isAdmin());
            reason = "CONSULTANT/ADMIN";
        } else if (path.startsWith("/cart/")) {
            allowed = user == null || user.isStudent();
            reason = "GUEST/STUDENT";
        } else if (path.startsWith("/booking/")) {
            allowed = user != null;
            reason = "AUTHENTICATED";
        } else if (path.startsWith("/account/")) {
            allowed = user != null;
            reason = "AUTHENTICATED";
        } else {
            allowed = true;
            reason = "PUBLIC";
        }

        request.setAttribute("auth.user", user == null ? "-" : user.getUsername());
        request.setAttribute("auth.role", user == null ? "-" : user.getRole().name());

        if (allowed) {
            request.setAttribute(DECISION_ATTR, "ALLOWED (" + reason + ")");
            return true;
        }

        if (user == null) {
            String target = path;
            String query = request.getQueryString();
            if (query != null && !query.isBlank()) {
                target = target + "?" + query;
            }
            session.setAttribute(REDIRECT_AFTER_LOGIN, target);
            request.setAttribute(DECISION_ATTR, "BLOCKED (login required: " + reason + ")");
            response.sendRedirect(request.getContextPath() + "/auth/login");
        } else {
            request.setAttribute(DECISION_ATTR, "BLOCKED (role " + user.getRole() + " not allowed: " + reason + ")");
            response.sendRedirect(request.getContextPath() + "/auth/access-denied");
        }
        return false;
    }

    private boolean isPublic(String path) {
        return path.equals("/")
                || path.startsWith("/home")
                || path.startsWith("/consultation")
                || path.startsWith("/auth")
                || path.equals("/account/sign-up")
                || path.equals("/account/forgot-password")
                || path.startsWith("/css")
                || path.startsWith("/js")
                || path.startsWith("/images")
                || path.startsWith("/uploads")
                || path.startsWith("/error")
                || path.startsWith("/system/status")
                || path.startsWith("/h2-console")
                || path.startsWith("/favicon");
    }

    private String pathOf(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        return uri.isEmpty() ? "/" : uri;
    }
}
