package poly.edu.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import poly.edu.model.SessionUser;
import poly.edu.service.CartService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
public class GlobalModelAttributes {

    private final CartService cartService;

    public GlobalModelAttributes(CartService cartService) {
        this.cartService = cartService;
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null || uri.isEmpty()) {
            return "/";
        }
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        return uri.isEmpty() ? "/" : uri;
    }

    @ModelAttribute("currentUser")
    public SessionUser currentUser(HttpSession session) {
        return (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
    }

    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        return cartService.count(session);
    }

    @ModelAttribute("today")
    public LocalDate today() {
        return LocalDate.now();
    }

    @ModelAttribute("langViUrl")
    public String langViUrl(HttpServletRequest request) {
        return buildLangUrl(request, "vi");
    }

    @ModelAttribute("langEnUrl")
    public String langEnUrl(HttpServletRequest request) {
        return buildLangUrl(request, "en");
    }

    private String buildLangUrl(HttpServletRequest request, String lang) {
        List<String> params = new ArrayList<>();
        String query = request.getQueryString();
        if (query != null && !query.isBlank()) {
            for (String pair : query.split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                String key = pair.contains("=") ? pair.substring(0, pair.indexOf('=')) : pair;
                if ("lang".equals(key)) {
                    continue;
                }
                params.add(pair);
            }
        }
        params.add("lang=" + lang);

        String path = request.getRequestURI();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        return path + "?" + String.join("&", params);
    }
}
