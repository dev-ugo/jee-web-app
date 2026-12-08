package com.s4m.jee.studentmanagement.web.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Filtre transversal appliquant les en-têtes de sécurité navigateur, la protection CSRF par
 * jeton de session sur les requêtes POST et la gestion des cookies de confort (densité d'affichage
 * et horodatage de dernière visite).
 */
public class SecurityFilter implements Filter {

    private static final DateTimeFormatter VISIT_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int THIRTY_DAYS_SECONDS = 30 * 24 * 3600;

    /**
     * Crée le filtre de sécurité HTTP.
     */
    public SecurityFilter() {
    }

    @Override
    public void doFilter(ServletRequest incoming, ServletResponse outgoing, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) incoming;
        HttpServletResponse response = (HttpServletResponse) outgoing;
        request.setCharacterEncoding("UTF-8");

        response.setHeader("Content-Security-Policy", "default-src 'self'; style-src 'self'; "
                + "img-src 'self'; script-src 'none'; object-src 'none'; base-uri 'none'; "
                + "frame-ancestors 'none'; form-action 'self'");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "same-origin");
        response.setHeader("Cache-Control", "no-store");

        String path = request.getServletPath();
        boolean isStaticResource = path != null && path.startsWith("/resources/");

        if ("POST".equals(request.getMethod())) {
            HttpSession session = request.getSession(false);
            String expected = session == null ? null : (String) session.getAttribute("csrfToken");
            String submitted = request.getParameter("csrfToken");
            if (expected == null || submitted == null || !MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8), submitted.getBytes(StandardCharsets.UTF_8))) {
                WebSupport.renderError(request, response, HttpServletResponse.SC_FORBIDDEN,
                        "Formulaire expiré",
                        "Le jeton de sécurité de votre session a expiré ou est invalide. Rechargez la page puis réessayez.");
                return;
            }
        } else if ("GET".equals(request.getMethod()) && !isStaticResource) {
            HttpSession session = request.getSession(true);
            synchronized (session) {
                if (session.getAttribute("csrfToken") == null) {
                    session.setAttribute("csrfToken", UUID.randomUUID().toString());
                }
            }
            // Lecture des cookies de confort et mise à jour de l'horodatage de visite
            String previousVisit = WebSupport.readCookie(request, WebSupport.COOKIE_LAST_VISIT);
            if (previousVisit != null && !previousVisit.isBlank()) {
                request.setAttribute("lastVisit", previousVisit);
            }
            String density = WebSupport.readCookie(request, WebSupport.COOKIE_VIEW_DENSITY);
            request.setAttribute("viewDensity", "compact".equals(density) ? "compact" : "standard");

            String preferredSort = WebSupport.readCookie(request, WebSupport.COOKIE_PREFERRED_SORT);
            if (preferredSort != null && !preferredSort.isBlank()) {
                request.setAttribute("preferredSort", preferredSort);
            }

            WebSupport.setCookie(request, response, WebSupport.COOKIE_LAST_VISIT,
                    LocalDateTime.now().format(VISIT_FORMAT), THIRTY_DAYS_SECONDS);
        }
        chain.doFilter(request, response);
    }
}
