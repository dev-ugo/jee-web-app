package com.s4m.jee.studentmanagement.web.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Livre;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.LivreService;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.StudentService;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Contrôleur MVC de la bibliothèque : CRUD des livres, suivi de disponibilité,
 * emprunt exclusif, retour et consultation de l'historique complet des prêts.
 */
@WebServlet({
    "/livres", "/livres/new", "/livres/detail",
    "/livres/edit", "/livres/delete", "/livres/borrow", "/livres/return"
})
public class LivreController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient LivreService livreService = ServiceRegistry.livres();
    private final transient StudentService studentService = ServiceRegistry.students();

    /**
     * Crée le contrôleur de gestion des livres.
     */
    public LivreController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/livres" -> {
                    String q = WebSupport.param(request, "q");
                    String status = WebSupport.param(request, "status");
                    request.setAttribute("livres", livreService.search(q, status));
                    request.setAttribute("students", studentService.findAll());
                    request.setAttribute("q", q);
                    request.setAttribute("status", status);
                    WebSupport.forward(request, response, "/WEB-INF/views/livre-list.jsp");
                }
                case "/livres/new" -> WebSupport.forward(request, response, "/WEB-INF/views/livre-form.jsp");
                case "/livres/detail" -> renderDetail(request, response);
                case "/livres/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Méthode non autorisée", "Utilisez un formulaire POST pour cette action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Base de données indisponible", "Impossible d'interroger la bibliothèque.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/livres/new" -> handleCreate(request, response);
                case "/livres/edit" -> handleUpdate(request, response);
                case "/livres/delete" -> handleDelete(request, response);
                case "/livres/borrow" -> handleBorrow(request, response);
                case "/livres/return" -> handleReturn(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Route introuvable", "L'action demandée sur les livres n'existe pas.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur de base de données", "L'opération sur le livre a échoué.");
        }
    }

    private void renderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String cote = WebSupport.param(request, "cote");
        Optional<Livre> livreOpt = livreService.findByCote(cote);
        if (livreOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Livre introuvable", "Aucun livre ne correspond à la cote « " + cote + " ».");
            return;
        }
        request.setAttribute("livre", livreOpt.get());
        request.setAttribute("history", livreService.findHistory(cote));
        request.setAttribute("students", studentService.findAll());
        request.setAttribute("today", LocalDate.now().toString());
        WebSupport.forward(request, response, "/WEB-INF/views/livre-detail.jsp");
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String cote = WebSupport.param(request, "cote");
        Optional<Livre> livreOpt = livreService.findByCote(cote);
        if (livreOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Livre introuvable", "Aucun livre ne correspond à la cote « " + cote + " ».");
            return;
        }
        request.setAttribute("livre", livreOpt.get());
        request.setAttribute("originalCote", livreOpt.get().getCote());
        request.setAttribute("editMode", Boolean.TRUE);
        WebSupport.forward(request, response, "/WEB-INF/views/livre-form.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String cote = WebSupport.param(request, "cote");
        String titre = WebSupport.param(request, "titre");
        String auteur = WebSupport.param(request, "auteur");

        try {
            Livre livre = new Livre(cote, null, null, titre, auteur, null);
            livreService.createLivre(livre);
            WebSupport.setFlashSuccess(request, "Livre « " + livre.getTitre()
                    + " » (" + livre.getCote() + ") ajouté au catalogue.");
            WebSupport.redirect(request, response, "/livres/detail?cote=" + WebSupport.urlEncode(livre.getCote()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formCote", cote);
            request.setAttribute("formTitre", titre);
            request.setAttribute("formAuteur", auteur);
            WebSupport.forward(request, response, "/WEB-INF/views/livre-form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalCote = WebSupport.param(request, "originalCote");
        String cote = WebSupport.param(request, "cote");
        String titre = WebSupport.param(request, "titre");
        String auteur = WebSupport.param(request, "auteur");

        try {
            Livre updated = new Livre(cote, null, null, titre, auteur, null);
            CascadeReport report = livreService.updateLivre(originalCote, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/livres/detail?cote=" + WebSupport.urlEncode(updated.getCote()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("originalCote", originalCote);
            request.setAttribute("formCote", cote);
            request.setAttribute("formTitre", titre);
            request.setAttribute("formAuteur", auteur);
            WebSupport.forward(request, response, "/WEB-INF/views/livre-form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String cote = WebSupport.param(request, "cote");
        try {
            CascadeReport report = livreService.deleteLivre(cote);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/livres");
    }

    private void handleBorrow(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String cote = WebSupport.param(request, "cote");
        String studentNumber = WebSupport.param(request, "studentNumber");
        String dateRaw = WebSupport.param(request, "datepret");
        try {
            LocalDate datePret = WebSupport.parseOptionalDate(dateRaw, "Date d'emprunt");
            livreService.borrowLivre(cote, studentNumber, datePret);
            WebSupport.setFlashSuccess(request, "Emprunt enregistré pour le livre « " + cote + " ».");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/livres/detail?cote=" + WebSupport.urlEncode(cote));
    }

    private void handleReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String cote = WebSupport.param(request, "cote");
        String from = WebSupport.param(request, "from");
        String studentNumber = WebSupport.param(request, "studentNumber");
        try {
            livreService.returnLivre(cote);
            WebSupport.setFlashSuccess(request, "Livre « " + cote + " » restitué et marqué disponible.");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        if ("student".equals(from) && !studentNumber.isEmpty()) {
            WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(studentNumber));
        } else {
            WebSupport.redirect(request, response, "/livres/detail?cote=" + WebSupport.urlEncode(cote));
        }
    }
}
