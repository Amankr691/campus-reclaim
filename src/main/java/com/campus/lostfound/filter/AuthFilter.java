package com.campus.lostfound.filter;

import com.campus.lostfound.model.User;
import com.campus.lostfound.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Protects authenticated routes and validates CSRF tokens on standard POST requests.
 */
@WebFilter(urlPatterns = {
        "/dashboard", "/report-lost", "/report-found", "/my-reports",
        "/item-details", "/matches", "/claim", "/my-claims", "/history", "/admin/*"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?auth=required");
            return;
        }

        // Validate CSRF for standard urlencoded POSTs (multipart servlets validate inside doPost)
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String contentType = req.getContentType();
            boolean isMultipart = contentType != null && contentType.toLowerCase().startsWith("multipart/");
            if (!isMultipart && !CsrfUtil.isValid(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing CSRF token.");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
