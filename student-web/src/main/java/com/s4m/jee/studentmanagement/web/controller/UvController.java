package com.s4m.jee.studentmanagement.web.controller;

import java.io.IOException;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.UV;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.StudentService;
import com.s4m.jee.studentmanagement.service.UvService;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Contrôleur MVC des Unités de Valeur (UV) : CRUD complet, consultation des inscrits d'une UV
 * et gestion de la propagation en cascade lors du renommage de code ou de la suppression.
 */
@WebServlet({"/uvs", "/uvs/new", "/uvs/detail", "/uvs/edit", "/uvs/delete"})
public class UvController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient UvService uvService = ServiceRegistry.uvs();
    private final transient StudentService studentService = ServiceRegistry.students();

    /**
     * Crée le contrôleur des UV.
     */
    public UvController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/uvs" -> {
                    request.setAttribute("uvs", uvService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/uv-list.jsp");
                }
                case "/uvs/new" -> WebSupport.forward(request, response, "/WEB-INF/views/uv-form.jsp");
                case "/uvs/detail" -> renderDetail(request, response);
                case "/uvs/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Méthode non autorisée", "Utilisez un formulaire POST pour cette action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Base de données indisponible", "Impossible d'interroger les Unités de Valeur.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/uvs/new" -> handleCreate(request, response);
                case "/uvs/edit" -> handleUpdate(request, response);
                case "/uvs/delete" -> handleDelete(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Route introuvable", "L'action demandée sur les UV n'existe pas.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur de base de données", "Impossible de finaliser l'opération sur l'UV.");
        }
    }

    private void renderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = WebSupport.param(request, "code");
        Optional<UV> uvOpt = uvService.findByCode(code);
        if (uvOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "UV introuvable", "Aucune Unité de Valeur ne porte le code « " + code + " ».");
            return;
        }
        request.setAttribute("uv", uvOpt.get());
        request.setAttribute("enrollments", uvService.findEnrollments(code));
        request.setAttribute("allStudents", studentService.findAll());
        WebSupport.forward(request, response, "/WEB-INF/views/uv-detail.jsp");
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = WebSupport.param(request, "code");
        Optional<UV> uvOpt = uvService.findByCode(code);
        if (uvOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "UV introuvable", "Aucune Unité de Valeur ne porte le code « " + code + " ».");
            return;
        }
        request.setAttribute("uv", uvOpt.get());
        request.setAttribute("originalCode", uvOpt.get().getCode());
        request.setAttribute("editMode", Boolean.TRUE);
        WebSupport.forward(request, response, "/WEB-INF/views/uv-form.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = WebSupport.param(request, "code");
        String intitule = WebSupport.param(request, "intitule");
        String nbhRaw = WebSupport.param(request, "nbh");
        String creditsRaw = WebSupport.param(request, "credits");
        String capaciteRaw = WebSupport.param(request, "capacite");
        String coord = WebSupport.param(request, "coord");

        try {
            int nbh = WebSupport.parseRequiredInt(nbhRaw, "Nombre d'heures");
            int credits = WebSupport.parseRequiredInt(creditsRaw, "Crédits ECTS");
            int capacite = WebSupport.parseRequiredInt(capaciteRaw, "Capacité");
            UV uv = new UV(code, intitule, nbh, credits, capacite, coord);
            uvService.createUv(uv);
            WebSupport.setFlashSuccess(request, "UV « " + uv.getCode() + " · " + uv.getIntitule() + " » créée.");
            WebSupport.redirect(request, response, "/uvs/detail?code=" + WebSupport.urlEncode(uv.getCode()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formCode", code);
            request.setAttribute("formIntitule", intitule);
            request.setAttribute("formNbh", nbhRaw);
            request.setAttribute("formCredits", creditsRaw);
            request.setAttribute("formCapacite", capaciteRaw);
            request.setAttribute("formCoord", coord);
            WebSupport.forward(request, response, "/WEB-INF/views/uv-form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalCode = WebSupport.param(request, "originalCode");
        String code = WebSupport.param(request, "code");
        String intitule = WebSupport.param(request, "intitule");
        String nbhRaw = WebSupport.param(request, "nbh");
        String creditsRaw = WebSupport.param(request, "credits");
        String capaciteRaw = WebSupport.param(request, "capacite");
        String coord = WebSupport.param(request, "coord");

        try {
            int nbh = WebSupport.parseRequiredInt(nbhRaw, "Nombre d'heures");
            int credits = WebSupport.parseRequiredInt(creditsRaw, "Crédits ECTS");
            int capacite = WebSupport.parseRequiredInt(capaciteRaw, "Capacité");
            UV updated = new UV(code, intitule, nbh, credits, capacite, coord);
            CascadeReport report = uvService.updateUv(originalCode, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/uvs/detail?code=" + WebSupport.urlEncode(updated.getCode()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("originalCode", originalCode);
            request.setAttribute("formCode", code);
            request.setAttribute("formIntitule", intitule);
            request.setAttribute("formNbh", nbhRaw);
            request.setAttribute("formCredits", creditsRaw);
            request.setAttribute("formCapacite", capaciteRaw);
            request.setAttribute("formCoord", coord);
            WebSupport.forward(request, response, "/WEB-INF/views/uv-form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String code = WebSupport.param(request, "code");
        try {
            CascadeReport report = uvService.deleteUv(code);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/uvs");
    }
}
