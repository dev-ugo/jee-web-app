package com.s4m.jee.studentmanagement.web.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.domain.StudentDetail;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.ChambreService;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.StudentService;
import com.s4m.jee.studentmanagement.service.UvService;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Contrôleur MVC complet des élèves : liste filtrable/triable, fiche détaillée avec relations
 * (chambre, livres, UV), création, modification en cascade, suppression en cascade et recherche.
 */
@WebServlet({
    "/students", "/students/new", "/students/detail",
    "/students/edit", "/students/update", "/students/delete", "/students/search"
})
public class StudentController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient StudentService studentService = ServiceRegistry.students();
    private final transient ChambreService chambreService = ServiceRegistry.chambres();
    private final transient UvService uvService = ServiceRegistry.uvs();

    /**
     * Crée le contrôleur de gestion des élèves.
     */
    public StudentController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/students" -> renderStudentList(request, response);
                case "/students/new" -> {
                    request.setAttribute("chambres", chambreService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/student-create.jsp");
                }
                case "/students/detail" -> renderStudentDetail(request, response);
                case "/students/edit" -> renderEditForm(request, response);
                case "/students/search" -> {
                    request.setAttribute("chambres", chambreService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/student-search.jsp");
                }
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Action non autorisée en GET", "Utilisez les formulaires pour modifier ou supprimer un élève.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Base de données indisponible", "Impossible d'interroger la base des élèves.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/students" -> renderStudentList(request, response);
                case "/students/new" -> handleCreate(request, response);
                case "/students/edit", "/students/update" -> handleUpdate(request, response);
                case "/students/delete" -> handleDelete(request, response);
                case "/students/search" -> handleSearch(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Route introuvable", "L'action demandée n'existe pas.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur de base de données", "L'opération sur l'élève n'a pas pu aboutir.");
        }
    }

    private void renderStudentList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = WebSupport.param(request, "q");
        String roomParam = WebSupport.param(request, "room");
        String sortBy = WebSupport.param(request, "sort");
        if (sortBy.isEmpty()) {
            String cookieSort = WebSupport.readCookie(request, WebSupport.COOKIE_PREFERRED_SORT);
            sortBy = cookieSort != null && !cookieSort.isBlank() ? cookieSort : "num";
        }
        String sortDir = WebSupport.param(request, "dir");
        if (sortDir.isEmpty()) {
            sortDir = "asc";
        }

        Integer roomFilter = null;
        if ("none".equals(roomParam)) {
            roomFilter = -1;
        } else if (!roomParam.isEmpty()) {
            try {
                roomFilter = Integer.valueOf(roomParam);
            } catch (NumberFormatException ignored) {
                roomFilter = null;
            }
        }

        List<Student> students = studentService.searchAndSort(keyword, roomFilter, sortBy, sortDir);
        request.setAttribute("allelevs", students);
        request.setAttribute("chambres", chambreService.findAll());
        request.setAttribute("q", keyword);
        request.setAttribute("selectedRoom", roomParam);
        request.setAttribute("sortBy", sortBy);
        request.setAttribute("sortDir", sortDir);
        WebSupport.forward(request, response, "/WEB-INF/views/student-list.jsp");
    }

    private void renderStudentDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String num = WebSupport.param(request, "num");
        Optional<StudentDetail> detailOpt = studentService.findDetail(num);
        if (detailOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Élève introuvable", "Aucun élève ne correspond au numéro « " + num + " ».");
            return;
        }
        request.setAttribute("detail", detailOpt.get());
        request.setAttribute("chambres", chambreService.findAll());
        request.setAttribute("uvs", uvService.findAll());
        WebSupport.forward(request, response, "/WEB-INF/views/student-detail.jsp");
    }

    private void renderEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String num = WebSupport.param(request, "num");
        Optional<Student> studentOpt = studentService.findByNumber(num);
        if (studentOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Élève introuvable", "Impossible d'éditer : l'élève « " + num + " » n'existe pas.");
            return;
        }
        request.setAttribute("student", studentOpt.get());
        request.setAttribute("originalNumber", studentOpt.get().getNumber());
        request.setAttribute("chambres", chambreService.findAll());
        WebSupport.forward(request, response, "/WEB-INF/views/student-edit.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String number = WebSupport.param(request, "numelev");
        String name = WebSupport.param(request, "nomelev");
        String ageRaw = WebSupport.param(request, "agelev");
        String address = WebSupport.param(request, "adresselev");
        String roomRaw = WebSupport.param(request, "roomNo");

        try {
            int age = WebSupport.parseRequiredInt(ageRaw, "Âge");
            Integer roomNo = WebSupport.parseOptionalInt(roomRaw, "Chambre");
            Student student = new Student(number, roomNo != null ? roomNo : 0, name, age, address);
            studentService.createStudent(student);
            WebSupport.setFlashSuccess(request, "Élève " + student.getName()
                    + " (" + student.getNumber() + ") ajouté avec succès.");
            WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(student.getNumber()));
        } catch (BusinessException ex) {
            request.setAttribute("txterro", ex.getMessage());
            request.setAttribute("formNum", number);
            request.setAttribute("formName", name);
            request.setAttribute("formAge", ageRaw);
            request.setAttribute("formAddress", address);
            request.setAttribute("formRoomNo", roomRaw);
            request.setAttribute("chambres", chambreService.findAll());
            WebSupport.forward(request, response, "/WEB-INF/views/student-create.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalNumber = WebSupport.param(request, "originalNumber");
        String newNumber = WebSupport.param(request, "numelev");
        String name = WebSupport.param(request, "nomelev");
        String ageRaw = WebSupport.param(request, "agelev");
        String address = WebSupport.param(request, "adresselev");
        String roomRaw = WebSupport.param(request, "roomNo");

        try {
            int age = WebSupport.parseRequiredInt(ageRaw, "Âge");
            Integer roomNo = WebSupport.parseOptionalInt(roomRaw, "Chambre");
            Student updated = new Student(newNumber, roomNo != null ? roomNo : 0, name, age, address);
            CascadeReport report = studentService.updateStudent(originalNumber, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/students/detail?num=" + WebSupport.urlEncode(updated.getNumber()));
        } catch (BusinessException ex) {
            Student fallback = new Student(newNumber, 0, name, 0, address);
            request.setAttribute("txterro", ex.getMessage());
            request.setAttribute("student", fallback);
            request.setAttribute("formAge", ageRaw);
            request.setAttribute("formRoomNo", roomRaw);
            request.setAttribute("originalNumber", originalNumber);
            request.setAttribute("chambres", chambreService.findAll());
            WebSupport.forward(request, response, "/WEB-INF/views/student-edit.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String num = WebSupport.param(request, "num");
        try {
            CascadeReport report = studentService.deleteStudent(num);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/students");
    }

    private void handleSearch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = WebSupport.param(request, "numelev");
        String roomRaw = WebSupport.param(request, "room");
        Integer roomFilter = null;
        if ("none".equals(roomRaw)) {
            roomFilter = -1;
        } else if (!roomRaw.isEmpty()) {
            try {
                roomFilter = Integer.valueOf(roomRaw);
            } catch (NumberFormatException ignored) {
                roomFilter = null;
            }
        }
        List<Student> results = studentService.searchAndSort(keyword, roomFilter, "nom", "asc");
        request.setAttribute("results", results);
        request.setAttribute("query", keyword);
        request.setAttribute("chambres", chambreService.findAll());
        request.setAttribute("txtresult", results.isEmpty()
                ? "Aucun élève trouvé pour « " + keyword + " »."
                : results.size() + " élève(s) trouvé(s).");
        WebSupport.forward(request, response, "/WEB-INF/views/student-search-result.jsp");
    }
}
