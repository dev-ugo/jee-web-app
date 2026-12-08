package com.s4m.jee.school.web.controller;

import java.io.IOException;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.CourseService;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.service.StudentService;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * MVC controller for academic courses: CRUD, enrolled students roster, and cascade renames/deletes.
 */
@WebServlet({"/courses", "/courses/new", "/courses/detail", "/courses/edit", "/courses/delete"})
public class CourseController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient CourseService courseService = ServiceRegistry.courses();
    private final transient StudentService studentService = ServiceRegistry.students();

    /**
     * Creates the course controller.
     */
    public CourseController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/courses" -> {
                    request.setAttribute("courses", courseService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/courses/list.jsp");
                }
                case "/courses/new" -> WebSupport.forward(request, response, "/WEB-INF/views/courses/form.jsp");
                case "/courses/detail" -> renderDetail(request, response);
                case "/courses/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method Not Allowed", "Use a POST form submission for this action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Unavailable", "Unable to query course records.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/courses/new" -> handleCreate(request, response);
                case "/courses/edit" -> handleUpdate(request, response);
                case "/courses/delete" -> handleDelete(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Not Found", "The requested course action does not exist.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Error", "Unable to complete the course operation.");
        }
    }

    private void renderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = WebSupport.param(request, "code");
        Optional<Course> courseOpt = courseService.findByCode(code);
        if (courseOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Course Not Found", "No course exists with code \"" + code + "\".");
            return;
        }
        request.setAttribute("course", courseOpt.get());
        request.setAttribute("enrollments", courseService.findEnrollments(code));
        request.setAttribute("allStudents", studentService.findAll());
        WebSupport.forward(request, response, "/WEB-INF/views/courses/detail.jsp");
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = WebSupport.param(request, "code");
        Optional<Course> courseOpt = courseService.findByCode(code);
        if (courseOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Course Not Found", "No course exists with code \"" + code + "\".");
            return;
        }
        request.setAttribute("course", courseOpt.get());
        request.setAttribute("originalCode", courseOpt.get().getCode());
        request.setAttribute("editMode", Boolean.TRUE);
        WebSupport.forward(request, response, "/WEB-INF/views/courses/form.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = WebSupport.param(request, "code");
        String title = WebSupport.param(request, "title");
        String hoursRaw = WebSupport.param(request, "hours");
        String creditsRaw = WebSupport.param(request, "credits");
        String capacityRaw = WebSupport.param(request, "capacity");
        String coordinator = WebSupport.param(request, "coordinator");

        try {
            int hours = WebSupport.parseRequiredInt(hoursRaw, "Hours");
            int credits = WebSupport.parseRequiredInt(creditsRaw, "ECTS Credits");
            int capacity = WebSupport.parseRequiredInt(capacityRaw, "Capacity");
            Course course = new Course(code, title, hours, credits, capacity, coordinator);
            courseService.createCourse(course);
            WebSupport.setFlashSuccess(request, "Course \"" + course.getCode() + " - " + course.getTitle() + "\" created.");
            WebSupport.redirect(request, response, "/courses/detail?code=" + WebSupport.urlEncode(course.getCode()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formCode", code);
            request.setAttribute("formTitle", title);
            request.setAttribute("formHours", hoursRaw);
            request.setAttribute("formCredits", creditsRaw);
            request.setAttribute("formCapacity", capacityRaw);
            request.setAttribute("formCoordinator", coordinator);
            WebSupport.forward(request, response, "/WEB-INF/views/courses/form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalCode = WebSupport.param(request, "originalCode");
        String code = WebSupport.param(request, "code");
        String title = WebSupport.param(request, "title");
        String hoursRaw = WebSupport.param(request, "hours");
        String creditsRaw = WebSupport.param(request, "credits");
        String capacityRaw = WebSupport.param(request, "capacity");
        String coordinator = WebSupport.param(request, "coordinator");

        try {
            int hours = WebSupport.parseRequiredInt(hoursRaw, "Hours");
            int credits = WebSupport.parseRequiredInt(creditsRaw, "ECTS Credits");
            int capacity = WebSupport.parseRequiredInt(capacityRaw, "Capacity");
            Course updated = new Course(code, title, hours, credits, capacity, coordinator);
            CascadeReport report = courseService.updateCourse(originalCode, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/courses/detail?code=" + WebSupport.urlEncode(updated.getCode()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("originalCode", originalCode);
            request.setAttribute("formCode", code);
            request.setAttribute("formTitle", title);
            request.setAttribute("formHours", hoursRaw);
            request.setAttribute("formCredits", creditsRaw);
            request.setAttribute("formCapacity", capacityRaw);
            request.setAttribute("formCoordinator", coordinator);
            WebSupport.forward(request, response, "/WEB-INF/views/courses/form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String code = WebSupport.param(request, "code");
        try {
            CascadeReport report = courseService.deleteCourse(code);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/courses");
    }
}
