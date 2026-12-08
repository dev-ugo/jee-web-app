package com.s4m.jee.studentmanagement.web.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.domain.User;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.service.AuthService;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.ChambreService;
import com.s4m.jee.studentmanagement.service.DashboardService;
import com.s4m.jee.studentmanagement.service.LivreService;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.UvService;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Contrôleur de l'espace administrateur : tableau de bord généralisé multi-entités,
 * gestion des comptes et des rôles, audit d'intégrité référentielle / cascades et export CSV.
 */
@WebServlet({
    "/admin", "/admin/users", "/admin/users/new",
    "/admin/users/role", "/admin/users/toggle", "/admin/users/delete",
    "/admin/cascade", "/admin/export"
})
public class AdminController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient DashboardService dashboardService = ServiceRegistry.dashboard();
    private final transient AuthService authService = ServiceRegistry.auth();
    private final transient ChambreService chambreService = ServiceRegistry.chambres();
    private final transient LivreService livreService = ServiceRegistry.livres();
    private final transient UvService uvService = ServiceRegistry.uvs();

    /**
     * Crée le contrôleur de l'interface administrateur.
     */
    public AdminController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/admin" -> {
                    request.setAttribute("stats", dashboardService.loadStats());
                    request.setAttribute("audit", dashboardService.runIntegrityAudit());
                    request.setAttribute("chambres", chambreService.findAll());
                    request.setAttribute("uvs", uvService.findAll());
                    request.setAttribute("recentLoans", livreService.findRecentHistory(8));
                    WebSupport.forward(request, response, "/WEB-INF/views/admin-dashboard.jsp");
                }
                case "/admin/users" -> {
                    request.setAttribute("users", authService.findAllUsers());
                    WebSupport.forward(request, response, "/WEB-INF/views/admin-users.jsp");
                }
                case "/admin/cascade" -> {
                    request.setAttribute("audit", dashboardService.runIntegrityAudit());
                    request.setAttribute("stats", dashboardService.loadStats());
                    WebSupport.forward(request, response, "/WEB-INF/views/admin-cascade.jsp");
                }
                case "/admin/export" -> handleExportCsv(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Méthode non autorisée", "Utilisez un formulaire POST pour cette action d'administration.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Base de données indisponible", "Impossible de charger l'espace administrateur.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actingUser = WebSupport.currentUser(request);
        int actingId = actingUser != null ? actingUser.getId() : -1;
        try {
            switch (request.getServletPath()) {
                case "/admin/users/new" -> handleCreateUser(request, response);
                case "/admin/users/role" -> {
                    int id = WebSupport.parseRequiredInt(WebSupport.param(request, "userId"), "Utilisateur");
                    Role role = Role.fromString(WebSupport.param(request, "role"));
                    authService.updateUserRole(id, role);
                    WebSupport.setFlashSuccess(request, "Rôle mis à jour vers " + role.getLabel() + ".");
                    WebSupport.redirect(request, response, "/admin/users");
                }
                case "/admin/users/toggle" -> {
                    int id = WebSupport.parseRequiredInt(WebSupport.param(request, "userId"), "Utilisateur");
                    boolean active = "true".equalsIgnoreCase(WebSupport.param(request, "active"));
                    authService.setUserActive(id, active, actingId);
                    WebSupport.setFlashSuccess(request, active ? "Compte réactivé." : "Compte désactivé.");
                    WebSupport.redirect(request, response, "/admin/users");
                }
                case "/admin/users/delete" -> {
                    int id = WebSupport.parseRequiredInt(WebSupport.param(request, "userId"), "Utilisateur");
                    authService.deleteUser(id, actingId);
                    WebSupport.setFlashSuccess(request, "Compte utilisateur supprimé.");
                    WebSupport.redirect(request, response, "/admin/users");
                }
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Action introuvable", "Cette route d'administration n'existe pas.");
            }
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
            WebSupport.redirect(request, response, "/admin/users");
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur de base de données", "Impossible de mettre à jour les comptes utilisateurs.");
        }
    }

    private void handleCreateUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = WebSupport.param(request, "username");
        String fullName = WebSupport.param(request, "fullName");
        String password = request.getParameter("password");
        Role role = Role.fromString(WebSupport.param(request, "role"));
        authService.createUser(username, password, fullName, role);
        WebSupport.setFlashSuccess(request, "Compte « " + username.toLowerCase()
                + " » (" + role.getLabel() + ") créé avec succès.");
        WebSupport.redirect(request, response, "/admin/users");
    }

    private void handleExportCsv(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String entity = WebSupport.param(request, "entity").toLowerCase();
        try {
            String csv = dashboardService.exportCsv(entity);
            String filename = "export-" + entity.replaceAll("[^a-z]", "") + ".csv";
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            // BOM UTF-8 pour ouverture directe sans problème d'accents dans Excel/LibreOffice
            response.getOutputStream().write(new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
            response.getOutputStream().write(csv.getBytes(StandardCharsets.UTF_8));
        } catch (BusinessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Export invalide", ex.getMessage());
        }
    }
}
