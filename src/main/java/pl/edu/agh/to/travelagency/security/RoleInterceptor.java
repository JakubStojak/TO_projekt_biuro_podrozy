package pl.edu.agh.to.travelagency.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class RoleInterceptor implements HandlerInterceptor {
    private final AccessPolicy accessPolicy;

    public RoleInterceptor(AccessPolicy accessPolicy) {
        this.accessPolicy = accessPolicy;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        CurrentUser user;
        try {
            user = CurrentUser.fromHeaders(request.getHeader(CurrentUser.ROLE_HEADER), request.getHeader(CurrentUser.PROVIDER_HEADER));
        } catch (IllegalArgumentException e) {
            reject(response, 400, e.getMessage());
            return false;
        }
        request.setAttribute(CurrentUser.REQUEST_ATTRIBUTE, user);
        if (!accessPolicy.isAllowed(user, request.getMethod(), request.getRequestURI())) {
            reject(response, 403, accessPolicy.denialMessage(user));
            return false;
        }
        return true;
    }

    private static void reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"" + message.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}");
    }
}
