package com.s4m.jee.studentmanagement.web.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Chambre;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.ChambreService;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.StudentService;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Contrôleur MVC de gestion des chambres : CRUD complet, suivi de capacité,
 * affectation/changement/libération d'élèves et cascades de mise à jour et suppression.
 */
@WebServlet({
    "/chambres", "/chambres/new", "/chambres/detail",
    "/chambres/edit", "/chambres/delete", "/chambres/assign", "/chambres/release"
})
public class ChambreController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient ChambreService chambreService = ServiceRegistry.chambres();
    private final transient StudentService studentService = ServiceRegistry.students();

    /**
     * Crée le contrôleur de gestion des chambres.
     */
    public ChambreController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/chambres" -> {
                    request.setAttribute("chambres", chambreService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/chambre-list.jsp");
                }
                case "/chambres/new" -> WebSupport.forward(request, response, "/WEB-INF/views/chambre-form.jsp");
                case "/chambres/detail" -> renderDetail(request, response);
                case "/chambres/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Méthode non autorisée", "Utilisez un formulaire POST pour cette action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Base de données indisponible", "Impossible d'interroger les chambres.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/chambres/new" -> handleCreate(request, response);
                case "/chambres/edit" -> handleUpdate(request, response);
                case "/chambres/delete" -> handleDelete(request, response);
                case "/chambres/assign" -> handleAssign(request, response);
                case "/chambres/release" -> handleRelease(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Route introuvable", "L'action demandée sur les chambres n'existe pas.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur de base de données", "Impossible de finaliser l'opération sur la chambre.");
        }
    }

    private void renderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int no = WebSupport.parseRequiredInt(WebSupport.param(request, "no"), "Numéro de chambre");
            Optional<Chambre> chambreOpt = chambreService.findByNo(no);
            if (chambreOpt.isEmpty()) {
                WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Chambre introuvable", "Aucune chambre n° " + no + " n'existe.");
                return;
            }
            List<Student> occupants = chambreService.findOccupants(no);
            request.setAttribute("chambre", chambreOpt.get());
            request.setAttribute("occupants", occupants);
            request.setAttribute("allStudents", studentService.findAll());
            WebSupport.forward(request, response, "/WEB-INF/views/chambre-detail.jsp");
        } catch (BusinessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Paramètre invalide", ex.getMessage());
        }
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int no = WebSupport.parseRequiredInt(WebSupport.param(request, "no"), "Numéro de chambre");
            Optional<Chambre> chambreOpt = chambreService.findByNo(no);
            if (chambreOpt.isEmpty()) {
                WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Chambre introuvable", "Aucune chambre n° " + no + " n'existe.");
                return;
            }
            request.setAttribute("chambre", chambreOpt.get());
            request.setAttribute("originalNo", no);
            request.setAttribute("editMode", Boolean.TRUE);
            WebSupport.forward(request, response, "/WEB-INF/views/chambre-form.jsp");
        } catch (BusinessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Paramètre invalide", ex.getMessage());
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String noRaw = WebSupport.param(request, "no");
        String prixRaw = WebSupport.param(request, "prix");
        String capaciteRaw = WebSupport.param(request, "capacite");
        String batiment = WebSupport.param(request, "batiment");

        try {
            int no = WebSupport.parseRequiredInt(noRaw, "Numéro de chambre");
            BigDecimal prix = WebSupport.parseRequiredDecimal(prixRaw, "Loyer mensuel");
            int capacite = WebSupport.parseRequiredInt(capaciteRaw, "Capacité");
            Chambre chambre = new Chambre(no, null, null, prix, capacite, batiment);
            chambreService.createChambre(chambre);
            WebSupport.setFlashSuccess(request, "Chambre n° " + no + " créée avec succès.");
            WebSupport.redirect(request, response, "/chambres/detail?no=" + no);
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formNo", noRaw);
            request.setAttribute("formPrix", prixRaw);
            request.setAttribute("formCapacite", capaciteRaw);
            request.setAttribute("formBatiment", batiment);
            WebSupport.forward(request, response, "/WEB-INF/views/chambre-form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalNoRaw = WebSupport.param(request, "originalNo");
        String noRaw = WebSupport.param(request, "no");
        String prixRaw = WebSupport.param(request, "prix");
        String capaciteRaw = WebSupport.param(request, "capacite");
        String batiment = WebSupport.param(request, "batiment");

        try {
            int originalNo = WebSupport.parseRequiredInt(originalNoRaw, "Numéro d'origine");
            int newNo = WebSupport.parseRequiredInt(noRaw, "Numéro de chambre");
            BigDecimal prix = WebSupport.parseRequiredDecimal(prixRaw, "Loyer mensuel");
            int capacite = WebSupport.parseRequiredInt(capaciteRaw, "Capacité");
            Chambre updated = new Chambre(newNo, null, null, prix, capacite, batiment);
            CascadeReport report = chambreService.updateChambre(originalNo, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/chambres/detail?no=" + newNo);
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("originalNo", originalNoRaw);
            request.setAttribute("formNo", noRaw);
            request.setAttribute("formPrix", prixRaw);
            request.setAttribute("formCapacite", capaciteRaw);
            request.setAttribute("formBatiment", batiment);
            WebSupport.forward(request, response, "/WEB-INF/views/chambre-form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int no = WebSupport.parseRequiredInt(WebSupport.param(request, "no"), "Numéro de chambre");
            CascadeReport report = chambreService.deleteChambre(no);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/chambres");
    }

    private void handleAssign(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String studentNum = WebSupport.param(request, "studentNumber");
        String roomRaw = WebSupport.param(request, "roomNo");
        String redirectFrom = WebSupport.param(request, "from");
        try {
            int roomNo = WebSupport.parseRequiredInt(roomRaw, "Chambre");
            chambreService.assignStudent(roomNo, studentNum);
            WebSupport.setFlashSuccess(request, "Élève " + studentNum + " affecté à la chambre n° " + roomNo + ".");
            if ("student".equals(redirectFrom)) {
                WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(studentNum));
            } else {
                WebSupport.redirect(request, response, "/chambres/detail?no=" + roomNo);
            }
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
            if ("student".equals(redirectFrom)) {
                WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(studentNum));
            } else if (!roomRaw.isEmpty()) {
                WebSupport.redirect(request, response, "/chambres/detail?no=" + WebSupport.urlEncode(roomRaw));
            } else {
                WebSupport.redirect(request, response, "/chambres");
            }
        }
    }

    private void handleRelease(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String studentNum = WebSupport.param(request, "studentNumber");
        String roomRaw = WebSupport.param(request, "roomNo");
        String redirectFrom = WebSupport.param(request, "from");
        try {
            chambreService.releaseStudent(studentNum);
            WebSupport.setFlashSuccess(request, "Chambre libérée pour l'élève " + studentNum + ".");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        if ("student".equals(redirectFrom)) {
            WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(studentNum));
        } else if (!roomRaw.isEmpty()) {
            WebSupport.redirect(request, response, "/chambres/detail?no=" + WebSupport.urlEncode(roomRaw));
        } else {
            WebSupport.redirect(request, response, "/chambres");
        }
    }
}
