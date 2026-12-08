package com.s4m.jee.studentmanagement.web.controller;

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
import com.s4m.jee.studentmanagement.domain.User;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.service.AuthService;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Gère le cycle de vie de l'authentification (connexion, inscription standard, déconnexion)
 * ainsi que la mise à jour des cookies de préférences utilisateur.
 */
@WebServlet({"/login", "/logout", "/register", "/preferences"})
public class AuthController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int SEVEN_DAYS_SECONDS = 7 * 24 * 3600;
    private static final int THIRTY_DAYS_SECONDS = 30 * 24 * 3600;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");

    private final transient AuthService authService = ServiceRegistry.auth();

    /**
     * Crée le contrôleur d'authentification.
     */
    public AuthController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        switch (path) {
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
                    request.setAttribute("infoMessage", "Vous avez été déconnecté en toute sécurité.");
                }
                WebSupport.forward(request, response, "/WEB-INF/views/login.jsp");
            }
            case "/register" -> {
                if (WebSupport.currentUser(request) != null) {
                    WebSupport.redirect(request, response, "/");
                    return;
                }
                WebSupport.forward(request, response, "/WEB-INF/views/register.jsp");
            }
            default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "Action non autorisée en GET",
                    "Utilisez le formulaire dédié pour effectuer cette opération.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        switch (path) {
            case "/login" -> handleLogin(request, response);
            case "/register" -> handleRegister(request, response);
            case "/logout" -> handleLogout(request, response);
            case "/preferences" -> handlePreferences(request, response);
            default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Route inconnue", "La ressource demandée n'existe pas.");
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
                request.setAttribute("errorMessage", "Identifiant ou mot de passe incorrect.");
                request.setAttribute("rememberedUsername", username);
                request.setAttribute("rememberChecked", rememberMe);
                WebSupport.forward(request, response, "/WEB-INF/views/login.jsp");
                return;
            }

            User user = authenticated.get();
            HttpSession session = request.getSession(true);
            String redirectTarget = (String) session.getAttribute("redirectAfterLogin");
            session.removeAttribute("redirectAfterLogin");

            // Rotation de l'identifiant de session pour prévenir la fixation de session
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

            WebSupport.setFlashSuccess(request, "Bienvenue " + user.getFullName()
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
            WebSupport.forward(request, response, "/WEB-INF/views/login.jsp");
        } catch (DataAccessException ex) {
            request.setAttribute("errorMessage", "Base de données indisponible : vérifiez la configuration.");
            WebSupport.forward(request, response, "/WEB-INF/views/login.jsp");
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
                throw new BusinessException("Les deux mots de passe ne correspondent pas.");
            }
            authService.registerStandardUser(username, password, fullName);
            WebSupport.setFlashSuccess(request, "Compte « " + username.toLowerCase()
                    + " » créé avec succès. Vous pouvez maintenant vous connecter.");
            WebSupport.redirect(request, response, "/login");
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formUsername", username);
            request.setAttribute("formFullName", fullName);
            WebSupport.forward(request, response, "/WEB-INF/views/register.jsp");
        } catch (DataAccessException ex) {
            request.setAttribute("errorMessage", "Erreur de base de données lors de la création du compte.");
            WebSupport.forward(request, response, "/WEB-INF/views/register.jsp");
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
        if ("num".equals(sort) || "nom".equals(sort) || "age".equals(sort) || "no".equals(sort)) {
            WebSupport.setCookie(request, response, WebSupport.COOKIE_PREFERRED_SORT, sort, THIRTY_DAYS_SECONDS);
        }
        WebSupport.setFlashSuccess(request, "Préférences d'affichage enregistrées dans vos cookies (30 jours).");
        String returnTo = sanitizeInternalPath(WebSupport.param(request, "returnTo"));
        WebSupport.redirect(request, response, returnTo != null ? returnTo : "/students");
    }

    private static String sanitizeInternalPath(String candidate) {
        if (candidate == null || candidate.isBlank()) {
            return null;
        }
        if (!candidate.startsWith("/") || candidate.startsWith("//") || candidate.contains("\r") || candidate.contains("\n")) {
            return null;
        }
        return candidate;
    }
}
