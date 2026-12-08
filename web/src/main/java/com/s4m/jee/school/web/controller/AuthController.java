package com.s4m.jee.school.web.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import com.s4m.jee.school.domain.User;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.service.AuthService;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * Handles user authentication lifecycle (login, registration, logout) and cookie-based preferences.
 */
@WebServlet({"/login", "/logout", "/register", "/preferences"})
public class AuthController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int SEVEN_DAYS_SECONDS = 7 * 24 * 3600;
    private static final int THIRTY_DAYS_SECONDS = 30 * 24 * 3600;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final transient AuthService authService = ServiceRegistry.auth();

    /**
     * Creates the authentication controller.
     */
    public AuthController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/login" -> {
                if (WebSupport.currentUser(request) != null) {
                    WebSupport.redirect(request, response, "/");
                    return;
                }
                String remembered = WebSupport.readCookie(request, WebSupport.COOKIE_REMEMBERED_USER);
                if (remembered != null && !remembered.isBlank()) {
                    request.setAttribute("rememberedUsername", remembered);
                    request.setAttribute("rememberChecked", Boolean.TRUE);
                }
                if ("1".equals(request.getParameter("loggedOut"))) {
                    request.setAttribute("infoMessage", "You have been signed out safely.");
                }
                WebSupport.forward(request, response, "/WEB-INF/views/auth/login.jsp");
            }
            case "/register" -> {
                if (WebSupport.currentUser(request) != null) {
                    WebSupport.redirect(request, response, "/");
                    return;
                }
                WebSupport.forward(request, response, "/WEB-INF/views/auth/register.jsp");
            }
            default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "Method Not Allowed", "Use a POST form submission for this action.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/login" -> handleLogin(request, response);
            case "/register" -> handleRegister(request, response);
            case "/logout" -> handleLogout(request, response);
            case "/preferences" -> handlePreferences(request, response);
            default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Not Found", "The requested resource does not exist.");
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebSupport.param(request, "username");
        String password = request.getParameter("password");
        boolean rememberMe = "on".equals(request.getParameter("rememberMe"));

        try {
            Optional<User> authenticated = authService.authenticate(username, password);
            if (authenticated.isEmpty()) {
                request.setAttribute("errorMessage", "Invalid username or password.");
                request.setAttribute("rememberedUsername", username);
                request.setAttribute("rememberChecked", rememberMe);
                WebSupport.forward(request, response, "/WEB-INF/views/auth/login.jsp");
                return;
            }

            User user = authenticated.get();
            HttpSession session = request.getSession(true);
            String redirectTarget = (String) session.getAttribute("redirectAfterLogin");
            session.removeAttribute("redirectAfterLogin");

            // Rotate session ID on authentication to mitigate session fixation.
            request.changeSessionId();
            session.setAttribute(WebSupport.SESSION_USER, user);
            session.setAttribute(WebSupport.SESSION_LOGIN_TIME, LocalDateTime.now().format(TIME_FORMAT));
            session.setAttribute("csrfToken", UUID.randomUUID().toString());

            if (rememberMe) {
                WebSupport.setCookie(request, response, WebSupport.COOKIE_REMEMBERED_USER,
                        user.getUsername(), SEVEN_DAYS_SECONDS);
            } else {
                WebSupport.clearCookie(request, response, WebSupport.COOKIE_REMEMBERED_USER);
            }

            WebSupport.setFlashSuccess(request, "Welcome back, " + user.getFullName()
                    + " (" + user.getRole().getLabel() + ").");
            String safeTarget = sanitizeInternalPath(redirectTarget);
            if (safeTarget != null) {
                WebSupport.redirect(request, response, safeTarget);
            } else {
                WebSupport.redirect(request, response, user.isAdmin() ? "/admin" : "/students");
            }
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("rememberedUsername", username);
            request.setAttribute("rememberChecked", rememberMe);
            WebSupport.forward(request, response, "/WEB-INF/views/auth/login.jsp");
        } catch (DataAccessException ex) {
            request.setAttribute("errorMessage", "Database unavailable: please verify the configuration.");
            WebSupport.forward(request, response, "/WEB-INF/views/auth/login.jsp");
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebSupport.param(request, "username");
        String fullName = WebSupport.param(request, "fullName");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirmPassword");

        try {
            if (password == null || !password.equals(confirm)) {
                throw new BusinessException("Passwords do not match.");
            }
            authService.registerStandardUser(username, password, fullName);
            WebSupport.setFlashSuccess(request, "Account \"" + username.toLowerCase()
                    + "\" created successfully. You can now sign in.");
            WebSupport.redirect(request, response, "/login");
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formUsername", username);
            request.setAttribute("formFullName", fullName);
            WebSupport.forward(request, response, "/WEB-INF/views/auth/register.jsp");
        } catch (DataAccessException ex) {
            request.setAttribute("errorMessage", "Database error while creating the account.");
            WebSupport.forward(request, response, "/WEB-INF/views/auth/register.jsp");
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        WebSupport.redirect(request, response, "/login?loggedOut=1");
    }

    private void handlePreferences(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String density = WebSupport.param(request, "density");
        if ("compact".equals(density) || "standard".equals(density)) {
            WebSupport.setCookie(request, response, WebSupport.COOKIE_VIEW_DENSITY, density, THIRTY_DAYS_SECONDS);
        }
        String sort = WebSupport.param(request, "preferredSort");
        if ("number".equals(sort) || "name".equals(sort) || "age".equals(sort) || "room".equals(sort)) {
            WebSupport.setCookie(request, response, WebSupport.COOKIE_PREFERRED_SORT, sort, THIRTY_DAYS_SECONDS);
        }
        WebSupport.setFlashSuccess(request, "Display preferences saved in your cookies (30 days).");
        String returnTo = sanitizeInternalPath(WebSupport.param(request, "returnTo"));
        WebSupport.redirect(request, response, returnTo != null ? returnTo : "/students");
    }

    private static String sanitizeInternalPath(String candidate) {
        if (candidate == null || candidate.isBlank()) {
            return null;
        }
        if (!candidate.startsWith("/") || candidate.startsWith("//")
                || candidate.contains("\r") || candidate.contains("\n")) {
            return null;
        }
        return candidate;
    }
}
