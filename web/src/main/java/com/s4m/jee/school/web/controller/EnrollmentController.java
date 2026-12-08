package com.s4m.jee.school.web.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.EnrollmentStatus;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.CourseService;
import com.s4m.jee.school.service.EnrollmentService;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.service.StudentService;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * MVC controller for student course enrollments: filtered listing, creation with duplicate/capacity checks,
 * grade/status updates, and deletion.
 */
@WebServlet({"/enrollments", "/enrollments/new", "/enrollments/edit", "/enrollments/delete"})
public class EnrollmentController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient EnrollmentService enrollmentService = ServiceRegistry.enrollments();
    private final transient StudentService studentService = ServiceRegistry.students();
    private final transient CourseService courseService = ServiceRegistry.courses();

    /**
     * Creates the enrollment controller.
     */
    public EnrollmentController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/enrollments" -> {
                    String courseCode = WebSupport.param(request, "course");
                    String studentNumber = WebSupport.param(request, "student");
                    String statusRaw = WebSupport.param(request, "status");
                    EnrollmentStatus status = EnrollmentStatus.parse(statusRaw);
                    request.setAttribute("enrollments",
                            enrollmentService.findFiltered(courseCode, studentNumber, status));
                    request.setAttribute("courses", courseService.findAll());
                    request.setAttribute("students", studentService.findAll());
                    request.setAttribute("selectedCourse", courseCode);
                    request.setAttribute("selectedStudent", studentNumber);
                    request.setAttribute("selectedStatus", statusRaw);
                    WebSupport.forward(request, response, "/WEB-INF/views/enrollments/list.jsp");
                }
                case "/enrollments/new" -> {
                    request.setAttribute("courses", courseService.findAll());
                    request.setAttribute("students", studentService.findAll());
                    request.setAttribute("formCourse", WebSupport.param(request, "course"));
                    request.setAttribute("formStudent", WebSupport.param(request, "student"));
                    WebSupport.forward(request, response, "/WEB-INF/views/enrollments/form.jsp");
                }
                case "/enrollments/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method Not Allowed", "Use a POST form submission for this action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Unavailable", "Unable to query enrollment records.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/enrollments/new" -> handleCreate(request, response);
                case "/enrollments/edit" -> handleUpdate(request, response);
                case "/enrollments/delete" -> handleDelete(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Not Found", "The requested enrollment action does not exist.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Error", "Unable to complete the enrollment operation.");
        }
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String courseCode = WebSupport.param(request, "courseCode");
        String studentNumber = WebSupport.param(request, "studentNumber");
        Optional<Enrollment> enrollmentOpt = enrollmentService.findByKey(courseCode, studentNumber);
        if (enrollmentOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Enrollment Not Found", "No enrollment found for course \"" + courseCode
                            + "\" and student \"" + studentNumber + "\".");
            return;
        }
        request.setAttribute("enrollment", enrollmentOpt.get());
        request.setAttribute("editMode", Boolean.TRUE);
        WebSupport.forward(request, response, "/WEB-INF/views/enrollments/form.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String courseCode = WebSupport.param(request, "courseCode");
        String studentNumber = WebSupport.param(request, "studentNumber");
        String gradeRaw = WebSupport.param(request, "grade");
        String statusRaw = WebSupport.param(request, "status");
        String from = WebSupport.param(request, "from");

        try {
            BigDecimal grade = WebSupport.parseOptionalDecimal(gradeRaw, "Grade");
            EnrollmentStatus status = parseStatusOrThrow(statusRaw);
            enrollmentService.enrollStudent(courseCode, studentNumber, grade, status);
            WebSupport.setFlashSuccess(request, "Enrolled student " + studentNumber
                    + " in course " + courseCode + ".");
            redirectByOrigin(request, response, from, courseCode, studentNumber);
        } catch (BusinessException ex) {
            if ("course".equals(from) || "student".equals(from)) {
                WebSupport.setFlashError(request, ex.getMessage());
                redirectByOrigin(request, response, from, courseCode, studentNumber);
                return;
            }
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("courses", courseService.findAll());
            request.setAttribute("students", studentService.findAll());
            request.setAttribute("formCourse", courseCode);
            request.setAttribute("formStudent", studentNumber);
            request.setAttribute("formGrade", gradeRaw);
            request.setAttribute("formStatus", statusRaw);
            WebSupport.forward(request, response, "/WEB-INF/views/enrollments/form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String courseCode = WebSupport.param(request, "courseCode");
        String studentNumber = WebSupport.param(request, "studentNumber");
        String gradeRaw = WebSupport.param(request, "grade");
        String statusRaw = WebSupport.param(request, "status");

        try {
            BigDecimal grade = WebSupport.parseOptionalDecimal(gradeRaw, "Grade");
            EnrollmentStatus status = parseStatusOrThrow(statusRaw);
            enrollmentService.updateEnrollment(courseCode, studentNumber, grade, status);
            WebSupport.setFlashSuccess(request, "Enrollment (" + courseCode + " / " + studentNumber + ") updated.");
            WebSupport.redirect(request, response, "/enrollments");
        } catch (BusinessException ex) {
            Optional<Enrollment> existing = enrollmentService.findByKey(courseCode, studentNumber);
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            existing.ifPresent(e -> request.setAttribute("enrollment", e));
            request.setAttribute("formGrade", gradeRaw);
            request.setAttribute("formStatus", statusRaw);
            WebSupport.forward(request, response, "/WEB-INF/views/enrollments/form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String courseCode = WebSupport.param(request, "courseCode");
        String studentNumber = WebSupport.param(request, "studentNumber");
        String from = WebSupport.param(request, "from");
        try {
            enrollmentService.deleteEnrollment(courseCode, studentNumber);
            WebSupport.setFlashSuccess(request, "Removed enrollment for " + studentNumber
                    + " in course " + courseCode + ".");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        redirectByOrigin(request, response, from, courseCode, studentNumber);
    }

    private static EnrollmentStatus parseStatusOrThrow(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        EnrollmentStatus parsed = EnrollmentStatus.parse(raw);
        if (parsed == null) {
            throw new BusinessException("Invalid enrollment status: " + raw);
        }
        return parsed;
    }

    private static void redirectByOrigin(HttpServletRequest request, HttpServletResponse response,
            String from, String courseCode, String studentNumber) throws IOException {
        if ("course".equals(from)) {
            WebSupport.redirect(request, response, "/courses/detail?code=" + WebSupport.urlEncode(courseCode));
        } else if ("student".equals(from)) {
            WebSupport.redirect(request, response, "/students/detail?number=" + WebSupport.urlEncode(studentNumber));
        } else {
            WebSupport.redirect(request, response, "/enrollments");
        }
    }
}
