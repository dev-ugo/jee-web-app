package com.s4m.jee.school.web.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.domain.StudentDetail;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.CourseService;
import com.s4m.jee.school.service.RoomService;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.service.StudentService;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * MVC controller for students: filterable/sortable list, detailed profile (room, borrowed books,
 * courses, average grade), creation, cascade updates/deletes, and advanced search.
 */
@WebServlet({
    "/students", "/students/new", "/students/detail",
    "/students/edit", "/students/delete", "/students/search"
})
public class StudentController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient StudentService studentService = ServiceRegistry.students();
    private final transient RoomService roomService = ServiceRegistry.rooms();
    private final transient CourseService courseService = ServiceRegistry.courses();

    /**
     * Creates the student controller.
     */
    public StudentController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/students" -> renderList(request, response);
                case "/students/new" -> {
                    request.setAttribute("rooms", roomService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/students/form.jsp");
                }
                case "/students/detail" -> renderDetail(request, response);
                case "/students/edit" -> renderEdit(request, response);
                case "/students/search" -> {
                    request.setAttribute("rooms", roomService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/students/search.jsp");
                }
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method Not Allowed", "Use a POST form submission to modify or delete a student.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Unavailable", "Unable to query student records.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/students" -> renderList(request, response);
                case "/students/new" -> handleCreate(request, response);
                case "/students/edit" -> handleUpdate(request, response);
                case "/students/delete" -> handleDelete(request, response);
                case "/students/search" -> handleSearch(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Not Found", "The requested student action does not exist.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Error", "Unable to complete the student operation.");
        }
    }

    private void renderList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = WebSupport.param(request, "q");
        String roomParam = WebSupport.param(request, "room");
        String sortBy = WebSupport.param(request, "sort");
        if (sortBy.isEmpty()) {
            String cookieSort = WebSupport.readCookie(request, WebSupport.COOKIE_PREFERRED_SORT);
            sortBy = cookieSort != null && !cookieSort.isBlank() ? cookieSort : "number";
        }
        String sortDir = WebSupport.param(request, "dir");
        if (sortDir.isEmpty()) {
            sortDir = "asc";
        }

        Integer roomFilter = parseRoomFilter(roomParam);
        List<Student> students = studentService.searchAndSort(keyword, roomFilter, sortBy, sortDir);
        request.setAttribute("students", students);
        request.setAttribute("rooms", roomService.findAll());
        request.setAttribute("q", keyword);
        request.setAttribute("selectedRoom", roomParam);
        request.setAttribute("sortBy", sortBy);
        request.setAttribute("sortDir", sortDir);
        WebSupport.forward(request, response, "/WEB-INF/views/students/list.jsp");
    }

    private void renderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String number = WebSupport.param(request, "number");
        Optional<StudentDetail> detailOpt = studentService.findDetail(number);
        if (detailOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Student Not Found", "No student exists with number \"" + number + "\".");
            return;
        }
        request.setAttribute("detail", detailOpt.get());
        request.setAttribute("rooms", roomService.findAll());
        request.setAttribute("courses", courseService.findAll());
        WebSupport.forward(request, response, "/WEB-INF/views/students/detail.jsp");
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String number = WebSupport.param(request, "number");
        Optional<Student> studentOpt = studentService.findByNumber(number);
        if (studentOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Student Not Found", "Cannot edit: student \"" + number + "\" does not exist.");
            return;
        }
        request.setAttribute("student", studentOpt.get());
        request.setAttribute("originalNumber", studentOpt.get().getNumber());
        request.setAttribute("editMode", Boolean.TRUE);
        request.setAttribute("rooms", roomService.findAll());
        WebSupport.forward(request, response, "/WEB-INF/views/students/form.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String number = WebSupport.param(request, "studentNumber");
        String name = WebSupport.param(request, "name");
        String ageRaw = WebSupport.param(request, "age");
        String address = WebSupport.param(request, "address");
        String roomRaw = WebSupport.param(request, "roomNumber");

        try {
            int age = WebSupport.parseRequiredInt(ageRaw, "Age");
            Integer roomNumber = WebSupport.parseOptionalInt(roomRaw, "Room");
            Student student = new Student(number, roomNumber != null ? roomNumber : 0, name, age, address);
            studentService.createStudent(student);
            WebSupport.setFlashSuccess(request, "Student " + student.getName()
                    + " (" + student.getNumber() + ") created successfully.");
            WebSupport.redirect(request, response, "/students/detail?number=" + WebSupport.urlEncode(student.getNumber()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formNumber", number);
            request.setAttribute("formName", name);
            request.setAttribute("formAge", ageRaw);
            request.setAttribute("formAddress", address);
            request.setAttribute("formRoomNumber", roomRaw);
            request.setAttribute("rooms", roomService.findAll());
            WebSupport.forward(request, response, "/WEB-INF/views/students/form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalNumber = WebSupport.param(request, "originalNumber");
        String newNumber = WebSupport.param(request, "studentNumber");
        String name = WebSupport.param(request, "name");
        String ageRaw = WebSupport.param(request, "age");
        String address = WebSupport.param(request, "address");
        String roomRaw = WebSupport.param(request, "roomNumber");

        try {
            int age = WebSupport.parseRequiredInt(ageRaw, "Age");
            Integer roomNumber = WebSupport.parseOptionalInt(roomRaw, "Room");
            Student updated = new Student(newNumber, roomNumber != null ? roomNumber : 0, name, age, address);
            CascadeReport report = studentService.updateStudent(originalNumber, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/students/detail?number=" + WebSupport.urlEncode(updated.getNumber()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("originalNumber", originalNumber);
            request.setAttribute("formNumber", newNumber);
            request.setAttribute("formName", name);
            request.setAttribute("formAge", ageRaw);
            request.setAttribute("formAddress", address);
            request.setAttribute("formRoomNumber", roomRaw);
            request.setAttribute("rooms", roomService.findAll());
            WebSupport.forward(request, response, "/WEB-INF/views/students/form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String number = WebSupport.param(request, "number");
        try {
            CascadeReport report = studentService.deleteStudent(number);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/students");
    }

    private void handleSearch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = WebSupport.param(request, "query");
        String roomParam = WebSupport.param(request, "room");
        Integer roomFilter = parseRoomFilter(roomParam);

        List<Student> results = studentService.searchAndSort(keyword, roomFilter, "name", "asc");
        request.setAttribute("results", results);
        request.setAttribute("query", keyword);
        request.setAttribute("rooms", roomService.findAll());
        request.setAttribute("resultSummary", results.isEmpty()
                ? "No students found for \"" + keyword + "\"."
                : results.size() + " student(s) found.");
        WebSupport.forward(request, response, "/WEB-INF/views/students/search-result.jsp");
    }

    private static Integer parseRoomFilter(String roomParam) {
        if ("none".equals(roomParam)) {
            return -1;
        }
        if (roomParam.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(roomParam);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
