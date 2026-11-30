package poly.edu.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
public class GlobalModelAttributes {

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
