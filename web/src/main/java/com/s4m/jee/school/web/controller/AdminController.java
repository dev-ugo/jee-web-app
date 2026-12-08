package com.s4m.jee.school.web.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.domain.Role;
import com.s4m.jee.school.domain.User;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.service.AuthService;
import com.s4m.jee.school.service.BookService;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.CourseService;
import com.s4m.jee.school.service.DashboardService;
import com.s4m.jee.school.service.RoomService;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * Administrator area controller: multi-entity dashboard, user/role management,
 * referential integrity and cascade audit, and CSV exports.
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
    private final transient RoomService roomService = ServiceRegistry.rooms();
    private final transient BookService bookService = ServiceRegistry.books();
    private final transient CourseService courseService = ServiceRegistry.courses();

    /**
     * Creates the administrator controller.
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
                    request.setAttribute("rooms", roomService.findAll());
                    request.setAttribute("courses", courseService.findAll());
                    request.setAttribute("recentLoans", bookService.findRecentHistory(8));
                    WebSupport.forward(request, response, "/WEB-INF/views/admin/dashboard.jsp");
                }
                case "/admin/users" -> {
                    request.setAttribute("users", authService.findAllUsers());
                    WebSupport.forward(request, response, "/WEB-INF/views/admin/users.jsp");
                }
                case "/admin/cascade" -> {
                    request.setAttribute("audit", dashboardService.runIntegrityAudit());
                    request.setAttribute("stats", dashboardService.loadStats());
                    WebSupport.forward(request, response, "/WEB-INF/views/admin/cascade.jsp");
                }
                case "/admin/export" -> handleExportCsv(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method Not Allowed", "Use a POST form submission for this administrative action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Unavailable", "Unable to load the administration area.");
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
                    int id = WebSupport.parseRequiredInt(WebSupport.param(request, "userId"), "User");
                    Role role = Role.fromString(WebSupport.param(request, "role"));
                    authService.updateUserRole(id, role);
                    WebSupport.setFlashSuccess(request, "User role updated to " + role.getLabel() + ".");
                    WebSupport.redirect(request, response, "/admin/users");
                }
                case "/admin/users/toggle" -> {
                    int id = WebSupport.parseRequiredInt(WebSupport.param(request, "userId"), "User");
                    boolean active = "true".equalsIgnoreCase(WebSupport.param(request, "active"));
                    authService.setUserActive(id, active, actingId);
                    WebSupport.setFlashSuccess(request, active ? "Account re-enabled." : "Account disabled.");
                    WebSupport.redirect(request, response, "/admin/users");
                }
                case "/admin/users/delete" -> {
                    int id = WebSupport.parseRequiredInt(WebSupport.param(request, "userId"), "User");
                    authService.deleteUser(id, actingId);
                    WebSupport.setFlashSuccess(request, "User account deleted.");
                    WebSupport.redirect(request, response, "/admin/users");
                }
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Not Found", "This administration route does not exist.");
            }
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
            WebSupport.redirect(request, response, "/admin/users");
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Error", "Unable to update user accounts.");
        }
    }

    private void handleCreateUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = WebSupport.param(request, "username");
        String fullName = WebSupport.param(request, "fullName");
        String password = request.getParameter("password");
        Role role = Role.fromString(WebSupport.param(request, "role"));
        authService.createUser(username, password, fullName, role);
        WebSupport.setFlashSuccess(request, "Account \"" + username.toLowerCase()
                + "\" (" + role.getLabel() + ") created successfully.");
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
            // UTF-8 BOM for direct opening in Excel/LibreOffice without encoding issues.
            response.getOutputStream().write(new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
            response.getOutputStream().write(csv.getBytes(StandardCharsets.UTF_8));
        } catch (BusinessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid Export", ex.getMessage());
        }
    }
}
