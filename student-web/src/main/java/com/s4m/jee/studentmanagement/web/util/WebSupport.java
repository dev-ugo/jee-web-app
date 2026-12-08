package com.s4m.jee.studentmanagement.web.util;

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
import com.s4m.jee.studentmanagement.domain.User;
import com.s4m.jee.studentmanagement.service.BusinessException;

/**
 * Utilitaires web partagés par les contrôleurs et filtres : PRG (Post-Redirect-Get),
 * messages flash en session, cookies HTTP sécurisés et conversion des paramètres de formulaire.
 */
public final class WebSupport {

    /** Nom de l'attribut de session contenant l'utilisateur connecté. */
    public static final String SESSION_USER = "currentUser";
    /** Nom de l'attribut de session contenant la date/heure de connexion. */
    public static final String SESSION_LOGIN_TIME = "loginTime";
    /** Nom de l'attribut de session pour un message flash de succès. */
    public static final String FLASH_SUCCESS = "flashSuccess";
    /** Nom de l'attribut de session pour un message flash d'erreur. */
    public static final String FLASH_ERROR = "flashError";
    /** Nom du cookie mémorisant l'identifiant de connexion. */
    public static final String COOKIE_REMEMBERED_USER = "ecole_remember_user";
    /** Nom du cookie mémorisant la date de dernière visite. */
    public static final String COOKIE_LAST_VISIT = "ecole_last_visit";
    /** Nom du cookie mémorisant la densité d'affichage ({@code standard} ou {@code compact}). */
    public static final String COOKIE_VIEW_DENSITY = "ecole_density";
    /** Nom du cookie mémorisant le critère de tri préféré des élèves. */
    public static final String COOKIE_PREFERRED_SORT = "ecole_sort";

    private WebSupport() {
    }

    /**
     * Transmet la requête vers une vue JSP interne située sous {@code /WEB-INF/views/}.
     *
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param viewPath le chemin absolu de la JSP dans le contexte web
     * @throws ServletException si le transfert échoue
     * @throws IOException si une erreur d'entrée/sortie survient
     */
    public static void forward(HttpServletRequest request, HttpServletResponse response, String viewPath)
            throws ServletException, IOException {
        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    /**
     * Effectue une redirection HTTP 302 interne au contexte applicatif (motif Post-Redirect-Get).
     *
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param relativePath le chemin relatif commençant par {@code /}
     * @throws IOException si la redirection échoue
     */
    public static void redirect(HttpServletRequest request, HttpServletResponse response, String relativePath)
            throws IOException {
        response.sendRedirect(request.getContextPath() + relativePath);
    }

    /**
     * Enregistre un message de confirmation flash en session pour la requête suivante.
     *
     * @param request la requête HTTP
     * @param message le message de succès à afficher
     */
    public static void setFlashSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_SUCCESS, message);
    }

    /**
     * Enregistre un message d'erreur flash en session pour la requête suivante.
     *
     * @param request la requête HTTP
     * @param message le message d'erreur à afficher
     */
    public static void setFlashError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_ERROR, message);
    }

    /**
     * Retourne l'utilisateur actuellement authentifié en session, ou {@code null}.
     *
     * @param request la requête HTTP
     * @return l'utilisateur connecté ou {@code null}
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
     * Indique si la session courante appartient à un administrateur.
     *
     * @param request la requête HTTP
     * @return {@code true} si l'utilisateur connecté possède le rôle {@code ADMIN}
     */
    public static boolean isAdmin(HttpServletRequest request) {
        User user = currentUser(request);
        return user != null && user.isAdmin();
    }

    /**
     * Crée ou met à jour un cookie HTTP avec attribut {@code HttpOnly}, durée de vie explicite
     * et encodage URL sûr.
     *
     * @param request la requête HTTP (pour déterminer le chemin de contexte)
     * @param response la réponse HTTP
     * @param name le nom du cookie
     * @param value la valeur brute du cookie
     * @param maxAgeSeconds la durée de vie en secondes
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
     * Supprime immédiatement un cookie côté client en fixant son {@code Max-Age} à zéro.
     *
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param name le nom du cookie à supprimer
     */
    public static void clearCookie(HttpServletRequest request, HttpServletResponse response, String name) {
        setCookie(request, response, name, "", 0);
    }

    /**
     * Lit et décode la valeur d'un cookie HTTP s'il est présent.
     *
     * @param request la requête HTTP
     * @param name le nom du cookie recherché
     * @return la valeur décodée, ou {@code null} si absent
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
     * Encode une valeur pour un paramètre de requête URL.
     *
     * @param value la chaîne à encoder
     * @return la valeur encodée UTF-8
     */
    public static String urlEncode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    /**
     * Lit un paramètre texte nettoyé ou chaîne vide.
     *
     * @param request la requête HTTP
     * @param name le nom du paramètre
     * @return la chaîne nettoyée, jamais {@code null}
     */
    public static String param(HttpServletRequest request, String name) {
        String val = request.getParameter(name);
        return val == null ? "" : val.trim();
    }

    /**
     * Convertit un paramètre obligatoire en entier.
     *
     * @param raw la valeur texte
     * @param fieldLabel le nom lisible du champ pour le message d'erreur
     * @return l'entier converti
     */
    public static int parseRequiredInt(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("Le champ « " + fieldLabel + " » est obligatoire.");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new BusinessException("Le champ « " + fieldLabel + " » doit être un nombre entier valide.");
        }
    }

    /**
     * Convertit un paramètre facultatif en entier, ou {@code null} s'il est vide.
     *
     * @param raw la valeur texte
     * @param fieldLabel le nom lisible du champ
     * @return l'entier ou {@code null}
     */
    public static Integer parseOptionalInt(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return parseRequiredInt(raw, fieldLabel);
    }

    /**
     * Convertit un paramètre facultatif en nombre décimal ({@link BigDecimal}).
     *
     * @param raw la valeur texte (virgule ou point acceptés)
     * @param fieldLabel le nom lisible du champ
     * @return le nombre décimal ou {@code null} si vide
     */
    public static BigDecimal parseOptionalDecimal(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new BusinessException("Le champ « " + fieldLabel + " » doit être un nombre valide.");
        }
    }

    /**
     * Convertit un paramètre obligatoire en nombre décimal.
     *
     * @param raw la valeur texte
     * @param fieldLabel le nom lisible du champ
     * @return le nombre décimal
     */
    public static BigDecimal parseRequiredDecimal(String raw, String fieldLabel) {
        BigDecimal value = parseOptionalDecimal(raw, fieldLabel);
        if (value == null) {
            throw new BusinessException("Le champ « " + fieldLabel + " » est obligatoire.");
        }
        return value;
    }

    /**
     * Convertit un paramètre facultatif au format ISO-8601 ({@code yyyy-MM-dd}) en {@link LocalDate}.
     *
     * @param raw la valeur texte
     * @param fieldLabel le nom lisible du champ
     * @return la date ou {@code null} si vide
     */
    public static LocalDate parseOptionalDate(String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessException("Le champ « " + fieldLabel + " » doit respecter le format AAAA-MM-JJ.");
        }
    }

    /**
     * Envoie une page d'erreur formatée avec un code HTTP et un message personnalisé.
     *
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param statusCode le code HTTP (ex. 403, 404, 500)
     * @param title le titre de l'erreur
     * @param message l'explication lisible
     * @throws ServletException si le transfert échoue
     * @throws IOException si une erreur d'E/S survient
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
