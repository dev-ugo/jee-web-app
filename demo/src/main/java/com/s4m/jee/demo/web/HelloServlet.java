package com.s4m.jee.demo.web;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Demonstration servlet displaying HTML-escaped email, media, and computer form selections.
 */
@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a demonstration servlet instance.
     */
    public HelloServlet() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String selectedMedia = request.getParameter("media");
        String[] selectedComputers = request.getParameterValues("computer");

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head><meta charset=\"UTF-8\"><title>Servlet Demo</title></head>");
        out.println("<body>");
        out.println("<h1>Servlet Demo Response</h1>");
        if (email != null && !email.isEmpty()) {
            out.println("<p>Email parameter value: " + escapeHtml(email) + "</p>");
        }
        if (selectedComputers != null && selectedComputers.length > 0) {
            out.println("<ul>");
            for (String computer : selectedComputers) {
                out.println("<li>" + escapeHtml(computer) + "</li>");
            }
            out.println("</ul>");
        }
        if (selectedMedia != null && !selectedMedia.isEmpty()) {
            out.println("<ul>");
            out.println("<li>" + escapeHtml(selectedMedia) + "</li>");
            out.println("</ul>");
        }
        out.println("<h2>Hello World!</h2>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    /** Encodes untrusted values before inserting them into HTML output. */
    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
