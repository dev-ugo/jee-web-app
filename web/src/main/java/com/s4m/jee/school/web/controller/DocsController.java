package com.s4m.jee.school.web.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * Serves the integrated technical documentation portal ({@code /docs}) linking to the generated
 * Javadoc API reference and summarizing the application architecture, routes, and security model.
 */
@WebServlet("/docs")
public class DocsController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the documentation controller.
     */
    public DocsController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean javadocAvailable = getServletContext().getResource("/javadoc/index.html") != null;
        request.setAttribute("javadocAvailable", javadocAvailable);
        WebSupport.forward(request, response, "/WEB-INF/views/docs/index.jsp");
    }
}
