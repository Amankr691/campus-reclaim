package com.campus.lostfound.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Generates and validates per-session CSRF tokens for all POST forms.
 */
public final class CsrfUtil {
    public static final String SESSION_ATTR = "csrfToken";
    public static final String PARAM_NAME = "_csrf";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {}

    public static String getOrCreateToken(HttpSession session) {
        String token = (String) session.getAttribute(SESSION_ATTR);
        if (token == null || token.isEmpty()) {
            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            token = HexFormat.of().formatHex(bytes);
            session.setAttribute(SESSION_ATTR, token);
        }
        return token;
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String sessionToken = (String) session.getAttribute(SESSION_ATTR);
        String reqToken = request.getParameter(PARAM_NAME);
        if (sessionToken == null || reqToken == null) {
            return false;
        }
        return MessageDigest.isEqual(sessionToken.getBytes(), reqToken.getBytes());
    }
}
