package com.campus.lostfound.filter;

import com.campus.lostfound.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Enforces UTF-8 encoding and ensures every active session has a CSRF token.
 */
@WebFilter("/*")
public class EncodingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        if (request instanceof HttpServletRequest httpReq) {
            String uri = httpReq.getRequestURI();
            if (!uri.contains("/css/") && !uri.contains("/js/") && !uri.contains("/uploads/")) {
                HttpSession session = httpReq.getSession(true);
                CsrfUtil.getOrCreateToken(session);
            }
        }

        chain.doFilter(request, response);
    }
}
