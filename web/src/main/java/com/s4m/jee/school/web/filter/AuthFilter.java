package com.s4m.jee.school.web.filter;

import java.io.IOException;
import java.util.Set;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.domain.User;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * Authentication and role-based access control filter ({@code ADMIN} / {@code USER}).
 * Redirects unauthenticated visitors to {@code /login} and returns HTTP 403 when a standard user
 * requests an administrator-only route.
 */
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/", "/index.jsp", "/login", "/register", "/docs");

    private static final Set<String> ADMIN_ONLY_PATHS = Set.of(
            "/students/new", "/students/edit", "/students/delete",
            "/rooms/new", "/rooms/edit", "/rooms/delete", "/rooms/assign", "/rooms/release",
            "/books/new", "/books/edit", "/books/delete",
            "/courses/new", "/courses/edit", "/courses/delete",
            "/enrollments/new", "/enrollments/edit", "/enrollments/delete");

    /**
     * Creates the authentication and authorization filter.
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
            WebSupport.setFlashError(request, "Please sign in to access this page.");
            WebSupport.redirect(request, response, "/login");
            return;
        }

        if (isAdminOnly(path) && !user.isAdmin()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "Administrator Access Required",
                    "Your account (\"" + user.getUsername() + "\", User role) does not have permission "
                            + "to perform this administrative action.");
            return;
        }

        chain.doFilter(request, response);
    }

    private static boolean isPublic(String path) {
        return PUBLIC_PATHS.contains(path) || path.startsWith("/assets/")
                || path.equals("/javadoc") || path.startsWith("/javadoc/");
    }

    private static boolean isAdminOnly(String path) {
        return path.equals("/admin") || path.startsWith("/admin/") || ADMIN_ONLY_PATHS.contains(path);
    }

    private static String resolveActiveNav(String path) {
        if (path.startsWith("/students")) {
            return "students";
        }
        if (path.startsWith("/rooms")) {
            return "rooms";
        }
        if (path.startsWith("/books")) {
            return "books";
        }
        if (path.startsWith("/courses")) {
            return "courses";
        }
        if (path.startsWith("/enrollments")) {
            return "enrollments";
        }
        if (path.startsWith("/admin")) {
            return "admin";
        }
        if (path.startsWith("/docs") || path.startsWith("/javadoc")) {
            return "docs";
        }
        return "home";
    }
}
