package com.s4m.jee.studentmanagement.web.filter;

import java.io.IOException;
import java.util.Set;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.studentmanagement.domain.User;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Filtre d'authentification et de contrôle d'accès par rôle ({@code ADMIN} / {@code USER}).
 * <p>
 * Redirige les visiteurs non connectés vers {@code /login} sur les routes protégées et renvoie
 * une erreur HTTP 403 explicite lorsqu'un utilisateur standard tente d'accéder à une action
 * réservée à l'administrateur.
 * </p>
 */
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/", "/index.jsp", "/login", "/register");

    private static final Set<String> ADMIN_ONLY_PATHS = Set.of(
            "/students/new", "/students/edit", "/students/update", "/students/delete",
            "/chambres/new", "/chambres/edit", "/chambres/delete", "/chambres/assign", "/chambres/release",
            "/livres/new", "/livres/edit", "/livres/delete",
            "/uvs/new", "/uvs/edit", "/uvs/delete",
            "/inscrits/new", "/inscrits/edit", "/inscrits/delete");

    /**
     * Crée le filtre d'authentification et d'autorisation.
     */
    public AuthFilter() {
    }

    @Override
    public void doFilter(ServletRequest incoming, ServletResponse outgoing, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) incoming;
        HttpServletResponse response = (HttpServletResponse) outgoing;

        String path = request.getServletPath();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        request.setAttribute("activeNav", resolveActiveNav(path));

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        User user = WebSupport.currentUser(request);
        if (user == null) {
            if ("GET".equals(request.getMethod())) {
                String target = path + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
                request.getSession(true).setAttribute("redirectAfterLogin", target);
            }
            WebSupport.setFlashError(request, "Veuillez vous connecter pour accéder à cette page.");
            WebSupport.redirect(request, response, "/login");
            return;
        }

        if (isAdminOnly(path) && !user.isAdmin()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "Accès réservé aux administrateurs",
                    "Votre compte (« " + user.getUsername() + " », rôle Utilisateur) ne dispose pas des droits "
                            + "nécessaires pour effectuer cette action d'administration.");
            return;
        }

        chain.doFilter(request, response);
    }

    private static boolean isPublic(String path) {
        return PUBLIC_PATHS.contains(path) || path.startsWith("/resources/");
    }

    private static boolean isAdminOnly(String path) {
        return path.equals("/admin") || path.startsWith("/admin/") || ADMIN_ONLY_PATHS.contains(path);
    }

    private static String resolveActiveNav(String path) {
        if (path.startsWith("/students")) {
            return "students";
        }
        if (path.startsWith("/chambres")) {
            return "chambres";
        }
        if (path.startsWith("/livres")) {
            return "livres";
        }
        if (path.startsWith("/uvs")) {
            return "uvs";
        }
        if (path.startsWith("/inscrits")) {
            return "inscrits";
        }
        if (path.startsWith("/admin")) {
            return "admin";
        }
        return "home";
    }
}
