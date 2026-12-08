package com.s4m.jee.school.web.util;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import com.s4m.jee.school.domain.User;
import com.s4m.jee.school.service.BusinessException;

/**
 * Shared web helpers for controllers and filters: Post-Redirect-Get (PRG), session flash messages,
 * secure HTTP cookies, form parameter parsing, and uniform error rendering.
 */
public final class WebSupport {

    /** Session attribute holding the authenticated {@link User}. */
    public static final String SESSION_USER = "currentUser";
    /** Session attribute holding the formatted login timestamp. */
    public static final String SESSION_LOGIN_TIME = "loginTime";
    /** Session attribute holding a one-time success flash message. */
    public static final String FLASH_SUCCESS = "flashSuccess";
    /** Session attribute holding a one-time error flash message. */
    public static final String FLASH_ERROR = "flashError";
    /** Cookie storing the remembered login username. */
    public static final String COOKIE_REMEMBERED_USER = "school_remember_user";
    /** Cookie storing the previous visit timestamp. */
    public static final String COOKIE_LAST_VISIT = "school_last_visit";
    /** Cookie storing the UI density preference ({@code standard} or {@code compact}). */
    public static final String COOKIE_VIEW_DENSITY = "school_density";
    /** Cookie storing the preferred student list sort column. */
    public static final String COOKIE_PREFERRED_SORT = "school_sort";

    private WebSupport() {
    }

    /**
     * Forwards the request to an internal JSP view.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param viewPath the context-relative JSP path under {@code /WEB-INF/views/}
     * @throws ServletException if forwarding fails
     * @throws IOException if an I/O error occurs
     */
    public static void forward(HttpServletRequest request, HttpServletResponse response, String viewPath)
            throws ServletException, IOException {
        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    /**
     * Sends a context-relative HTTP 302 redirect (Post-Redirect-Get).
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param relativePath the path starting with {@code /}
     * @throws IOException if redirecting fails
     */
    public static void redirect(HttpServletRequest request, HttpServletResponse response, String relativePath)
            throws IOException {
        response.sendRedirect(request.getContextPath() + relativePath);
    }

    /**
     * Stores a success flash message in the HTTP session.
     *
     * @param request the HTTP request
     * @param message the success message
     */
    public static void setFlashSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_SUCCESS, message);
    }

    /**
     * Stores an error flash message in the HTTP session.
     *
     * @param request the HTTP request
     * @param message the error message
     */
    public static void setFlashError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_ERROR, message);
    }

    /**
     * Returns the currently authenticated session user, or {@code null}.
     *
     * @param request the HTTP request
     * @return the current user or {@code null}
     */
    public static User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(SESSION_USER);
        return attr instanceof User user ? user : null;
    }

    /**
     * Returns whether the current session belongs to an administrator.
     *
     * @param request the HTTP request
     * @return {@code true} if the current user has the {@code ADMIN} role
     */
    public static boolean isAdmin(HttpServletRequest request) {
        User user = currentUser(request);
        return user != null && user.isAdmin();
    }

    /**
     * Creates or updates an {@code HttpOnly} URL-encoded cookie scoped to the application context path.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param name the cookie name
     * @param value the raw cookie value
     * @param maxAgeSeconds lifetime in seconds
     */
    public static void setCookie(HttpServletRequest request, HttpServletResponse response,
            String name, String value, int maxAgeSeconds) {
        String encoded = URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
        Cookie cookie = new Cookie(name, encoded);
        cookie.setHttpOnly(true);
        String path = request.getContextPath();
        cookie.setPath((path == null || path.isEmpty()) ? "/" : path);
        cookie.setMaxAge(maxAgeSeconds);
        if (isSecureCookieEnabled() || request.isSecure()) {
            cookie.setSecure(true);
        }
        response.addCookie(cookie);
    }

    /**
     * Expires a cookie immediately by setting {@code Max-Age=0}.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param name the cookie name
     */
    public static void clearCookie(HttpServletRequest request, HttpServletResponse response, String name) {
        setCookie(request, response, name, "", 0);
    }

    /**
     * Reads and URL-decodes a cookie value if present.
     *
     * @param request the HTTP request
     * @param name the cookie name
     * @return the decoded value, or {@code null} if absent
     */
    public static String readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                try {
                    return URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
                } catch (IllegalArgumentException ex) {
                    return null;
                }
            }
        }
        return null;
    }

    /**
     * URL-encodes a value using UTF-8.
     *
     * @param value the raw string
     * @return the encoded string
     */
    public static String urlEncode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    /**
     * Reads a trimmed request parameter, returning an empty string when absent.
     *
     * @param request the HTTP request
     * @param name the parameter name
     * @return the trimmed value, never {@code null}
     */
    public static String param(HttpServletRequest request, String name) {
        String val = request.getParameter(name);
        return val == null ? "" : val.trim();
    }

    /**
     * Parses a required integer field.
     *
     * @param raw the raw parameter string
     * @param fieldLabel the human-readable field label for error reporting
     * @return the parsed integer
     */
    public static int parseRequiredInt(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("Field \"" + fieldLabel + "\" is required.");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new BusinessException("Field \"" + fieldLabel + "\" must be a valid integer.");
        }
    }

    /**
     * Parses an optional integer field, returning {@code null} if blank.
     *
     * @param raw the raw parameter string
     * @param fieldLabel the human-readable field label
     * @return the parsed integer or {@code null}
     */
    public static Integer parseOptionalInt(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return parseRequiredInt(raw, fieldLabel);
    }

    /**
     * Parses an optional decimal field, accepting both dot and comma separators.
     *
     * @param raw the raw parameter string
     * @param fieldLabel the human-readable field label
     * @return the parsed {@link BigDecimal}, or {@code null} if blank
     */
    public static BigDecimal parseOptionalDecimal(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new BusinessException("Field \"" + fieldLabel + "\" must be a valid number.");
        }
    }

    /**
     * Parses a required decimal field.
     *
     * @param raw the raw parameter string
     * @param fieldLabel the human-readable field label
     * @return the parsed {@link BigDecimal}
     */
    public static BigDecimal parseRequiredDecimal(String raw, String fieldLabel) {
        BigDecimal value = parseOptionalDecimal(raw, fieldLabel);
        if (value == null) {
            throw new BusinessException("Field \"" + fieldLabel + "\" is required.");
        }
        return value;
    }

    /**
     * Parses an optional ISO-8601 date ({@code yyyy-MM-dd}).
     *
     * @param raw the raw date string
     * @param fieldLabel the human-readable field label
     * @return the parsed {@link LocalDate}, or {@code null} if blank
     */
    public static LocalDate parseOptionalDate(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessException("Field \"" + fieldLabel + "\" must use the YYYY-MM-DD format.");
        }
    }

    /**
     * Renders the standard error page with the supplied HTTP status code, title, and message.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param statusCode the HTTP status code
     * @param title the error page heading
     * @param message the human-readable explanation
     * @throws ServletException if forwarding fails
     * @throws IOException if an I/O error occurs
     */
    public static void renderError(HttpServletRequest request, HttpServletResponse response,
            int statusCode, String title, String message) throws ServletException, IOException {
        response.setStatus(statusCode);
        request.setAttribute("errorCode", statusCode);
        request.setAttribute("errorTitle", title);
        request.setAttribute("errorMessage", message);
        forward(request, response, "/WEB-INF/views/error.jsp");
    }

    private static boolean isSecureCookieEnabled() {
        return "true".equalsIgnoreCase(System.getenv("COOKIE_SECURE"));
    }
}
