package com.s4m.jee.studentmanagement.web.handler;

import java.util.List;
import javax.servlet.http.HttpServletRequest;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.StudentService;
import com.s4m.jee.studentmanagement.web.util.WebSupport;

/**
 * Adapte les paramètres HTTP historiques des formulaires élèves vers {@link StudentService}.
 * Conservé pour compatibilité et cohérence avec l'architecture en couches.
 */
public class StudentRequestHandler {

    private static final StudentService STUDENT_SERVICE = ServiceRegistry.students();

    /**
     * Crée une instance ; les opérations utilisent l'API statique existante.
     */
    public StudentRequestHandler() {
    }

    /**
     * Valide les champs et crée un nouvel élève via la couche métier.
     *
     * @param request la requête HTTP entrante
     * @return le chemin de la JSP cible
     */
    public static String processAddStudent(HttpServletRequest request) {
        String number = WebSupport.param(request, "numelev");
        String name = WebSupport.param(request, "nomelev");
        String ageRaw = WebSupport.param(request, "agelev");
        String address = WebSupport.param(request, "adresselev");
        try {
            int age = WebSupport.parseRequiredInt(ageRaw, "Âge");
            Student student = new Student(number, 0, name, age, address);
            STUDENT_SERVICE.createStudent(student);
            request.setAttribute("txtconfirmationadd", "Élève " + student.getName() + " ajouté avec succès.");
            return "/WEB-INF/views/student-created.jsp";
        } catch (BusinessException ex) {
            request.setAttribute("txterro", ex.getMessage());
            return "/WEB-INF/views/student-create.jsp";
        }
    }

    /**
     * Recherche les élèves correspondant au numéro ou mot-clé soumis.
     *
     * @param request la requête HTTP entrante
     * @return le chemin de la JSP cible
     */
    public static String processFindStudentByNumber(HttpServletRequest request) {
        String query = WebSupport.param(request, "numelev");
        List<Student> results = STUDENT_SERVICE.searchAndSort(query, null, "nom", "asc");
        request.setAttribute("results", results);
        request.setAttribute("txtresult", results.isEmpty()
                ? "Aucun élève trouvé pour « " + query + " »."
                : results.size() + " élève(s) trouvé(s).");
        return "/WEB-INF/views/student-search-result.jsp";
    }

    /**
     * Supprime un élève en cascade et expose le rapport de suppression.
     *
     * @param request la requête HTTP entrante
     * @return le chemin de la JSP cible
     */
    public static String processDeleteStudent(HttpServletRequest request) {
        String number = WebSupport.param(request, "num");
        CascadeReport report = STUDENT_SERVICE.deleteStudent(number);
        request.setAttribute("txtconfirmationadd", report.getSummary());
        return "/WEB-INF/views/student-created.jsp";
    }

    /**
     * Charge tous les élèves triés par numéro.
     *
     * @param request la requête HTTP entrante
     * @return le chemin de la JSP cible
     */
    public static String processFindAllStudents(HttpServletRequest request) {
        request.setAttribute("allelevs", STUDENT_SERVICE.findAll());
        return "/WEB-INF/views/student-list.jsp";
    }

    /**
     * Met à jour un élève en cascade et expose le rapport de propagation.
     *
     * @param request la requête HTTP entrante
     * @return le chemin de la JSP cible
     */
    public static String processUpdateStudent(HttpServletRequest request) {
        String original = WebSupport.param(request, "originalNumber");
        String number = WebSupport.param(request, "numelev");
        String name = WebSupport.param(request, "nomelev");
        int age = WebSupport.parseRequiredInt(WebSupport.param(request, "agelev"), "Âge");
        String address = WebSupport.param(request, "adresselev");
        Integer room = WebSupport.parseOptionalInt(WebSupport.param(request, "roomNo"), "Chambre");
        CascadeReport report = STUDENT_SERVICE.updateStudent(original,
                new Student(number, room != null ? room : 0, name, age, address));
        request.setAttribute("txtconfirmationadd", report.getSummary());
        return "/WEB-INF/views/student-created.jsp";
    }
}
