package com.s4m.jee.studentmanagement.web.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.InscritService;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.StudentService;
import com.s4m.jee.studentmanagement.service.UvService;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Contrôleur MVC des inscriptions aux UV : consultation filtrable, création avec contrôle
 * des doublons et capacités, modification de note/statut et annulation.
 */
@WebServlet({"/inscrits", "/inscrits/new", "/inscrits/edit", "/inscrits/delete"})
public class InscritController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient InscritService inscritService = ServiceRegistry.inscrits();
    private final transient StudentService studentService = ServiceRegistry.students();
    private final transient UvService uvService = ServiceRegistry.uvs();

    /**
     * Crée le contrôleur des inscriptions.
     */
    public InscritController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/inscrits" -> {
                    String uvCode = WebSupport.param(request, "uv");
                    String studentNum = WebSupport.param(request, "student");
                    String statut = WebSupport.param(request, "statut");
                    request.setAttribute("inscrits", inscritService.findFiltered(uvCode, studentNum, statut));
                    request.setAttribute("uvs", uvService.findAll());
                    request.setAttribute("students", studentService.findAll());
                    request.setAttribute("selectedUv", uvCode);
                    request.setAttribute("selectedStudent", studentNum);
                    request.setAttribute("selectedStatut", statut);
                    WebSupport.forward(request, response, "/WEB-INF/views/inscrit-list.jsp");
                }
                case "/inscrits/new" -> {
                    request.setAttribute("uvs", uvService.findAll());
                    request.setAttribute("students", studentService.findAll());
                    request.setAttribute("formUv", WebSupport.param(request, "uv"));
                    request.setAttribute("formStudent", WebSupport.param(request, "student"));
                    WebSupport.forward(request, response, "/WEB-INF/views/inscrit-form.jsp");
                }
                case "/inscrits/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Méthode non autorisée", "Utilisez un formulaire POST pour cette action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Base de données indisponible", "Impossible d'interroger les inscriptions.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/inscrits/new" -> handleCreate(request, response);
                case "/inscrits/edit" -> handleUpdate(request, response);
                case "/inscrits/delete" -> handleDelete(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Route introuvable", "L'action demandée sur les inscriptions n'existe pas.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur de base de données", "Impossible de finaliser l'opération sur l'inscription.");
        }
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = WebSupport.param(request, "code");
        String num = WebSupport.param(request, "num");
        Optional<Inscrit> inscritOpt = inscritService.findByKey(code, num);
        if (inscritOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Inscription introuvable", "Aucune inscription trouvée pour l'UV « " + code
                            + " » et l'élève « " + num + " ».");
            return;
        }
        request.setAttribute("inscrit", inscritOpt.get());
        request.setAttribute("editMode", Boolean.TRUE);
        WebSupport.forward(request, response, "/WEB-INF/views/inscrit-form.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String uvCode = WebSupport.param(request, "code");
        String studentNum = WebSupport.param(request, "studentNumber");
        String noteRaw = WebSupport.param(request, "note");
        String statut = WebSupport.param(request, "statut");
        String from = WebSupport.param(request, "from");

        try {
            BigDecimal note = WebSupport.parseOptionalDecimal(noteRaw, "Note");
            inscritService.enrollStudent(uvCode, studentNum, note, statut);
            WebSupport.setFlashSuccess(request, "Inscription de l'élève " + studentNum
                    + " à l'UV " + uvCode + " enregistrée.");
            if ("uv".equals(from)) {
                WebSupport.redirect(request, response, "/uvs/detail?code=" + WebSupport.urlEncode(uvCode));
            } else if ("student".equals(from)) {
                WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(studentNum));
            } else {
                WebSupport.redirect(request, response, "/inscrits");
            }
        } catch (BusinessException ex) {
            if ("uv".equals(from)) {
                WebSupport.setFlashError(request, ex.getMessage());
                WebSupport.redirect(request, response, "/uvs/detail?code=" + WebSupport.urlEncode(uvCode));
                return;
            }
            if ("student".equals(from)) {
                WebSupport.setFlashError(request, ex.getMessage());
                WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(studentNum));
                return;
            }
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("uvs", uvService.findAll());
            request.setAttribute("students", studentService.findAll());
            request.setAttribute("formUv", uvCode);
            request.setAttribute("formStudent", studentNum);
            request.setAttribute("formNote", noteRaw);
            request.setAttribute("formStatut", statut);
            WebSupport.forward(request, response, "/WEB-INF/views/inscrit-form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String uvCode = WebSupport.param(request, "code");
        String studentNum = WebSupport.param(request, "studentNumber");
        String noteRaw = WebSupport.param(request, "note");
        String statut = WebSupport.param(request, "statut");

        try {
            BigDecimal note = WebSupport.parseOptionalDecimal(noteRaw, "Note");
            inscritService.updateEnrollment(uvCode, studentNum, note, statut);
            WebSupport.setFlashSuccess(request, "Inscription (" + uvCode + " / " + studentNum + ") mise à jour.");
            WebSupport.redirect(request, response, "/inscrits");
        } catch (BusinessException ex) {
            Optional<Inscrit> existing = inscritService.findByKey(uvCode, studentNum);
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            existing.ifPresent(i -> request.setAttribute("inscrit", i));
            request.setAttribute("formNote", noteRaw);
            request.setAttribute("formStatut", statut);
            WebSupport.forward(request, response, "/WEB-INF/views/inscrit-form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String uvCode = WebSupport.param(request, "code");
        String studentNum = WebSupport.param(request, "studentNumber");
        String from = WebSupport.param(request, "from");
        try {
            inscritService.deleteEnrollment(uvCode, studentNum);
            WebSupport.setFlashSuccess(request, "Inscription de " + studentNum + " à l'UV " + uvCode + " annulée.");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        if ("uv".equals(from)) {
            WebSupport.redirect(request, response, "/uvs/detail?code=" + WebSupport.urlEncode(uvCode));
        } else if ("student".equals(from)) {
            WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(studentNum));
        } else {
            WebSupport.redirect(request, response, "/inscrits");
        }
    }
}
