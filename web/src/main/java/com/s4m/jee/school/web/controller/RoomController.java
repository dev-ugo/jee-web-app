package com.s4m.jee.school.web.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Room;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.RoomService;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.service.StudentService;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * MVC controller for residence rooms: CRUD, occupancy tracking, student assignment/release,
 * and cascade updates/deletes.
 */
@WebServlet({
    "/rooms", "/rooms/new", "/rooms/detail",
    "/rooms/edit", "/rooms/delete", "/rooms/assign", "/rooms/release"
})
public class RoomController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient RoomService roomService = ServiceRegistry.rooms();
    private final transient StudentService studentService = ServiceRegistry.students();

    /**
     * Creates the room controller.
     */
    public RoomController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/rooms" -> {
                    request.setAttribute("rooms", roomService.findAll());
                    WebSupport.forward(request, response, "/WEB-INF/views/rooms/list.jsp");
                }
                case "/rooms/new" -> WebSupport.forward(request, response, "/WEB-INF/views/rooms/form.jsp");
                case "/rooms/detail" -> renderDetail(request, response);
                case "/rooms/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method Not Allowed", "Use a POST form submission for this action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Unavailable", "Unable to query room records.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/rooms/new" -> handleCreate(request, response);
                case "/rooms/edit" -> handleUpdate(request, response);
                case "/rooms/delete" -> handleDelete(request, response);
                case "/rooms/assign" -> handleAssign(request, response);
                case "/rooms/release" -> handleRelease(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Not Found", "The requested room action does not exist.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Error", "Unable to complete the room operation.");
        }
    }

    private void renderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int roomNumber = WebSupport.parseRequiredInt(WebSupport.param(request, "number"), "Room Number");
            Optional<Room> roomOpt = roomService.findByNumber(roomNumber);
            if (roomOpt.isEmpty()) {
                WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Room Not Found", "Room #" + roomNumber + " does not exist.");
                return;
            }
            List<Student> occupants = roomService.findOccupants(roomNumber);
            request.setAttribute("room", roomOpt.get());
            request.setAttribute("occupants", occupants);
            request.setAttribute("allStudents", studentService.findAll());
            WebSupport.forward(request, response, "/WEB-INF/views/rooms/detail.jsp");
        } catch (BusinessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid Parameter", ex.getMessage());
        }
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int roomNumber = WebSupport.parseRequiredInt(WebSupport.param(request, "number"), "Room Number");
            Optional<Room> roomOpt = roomService.findByNumber(roomNumber);
            if (roomOpt.isEmpty()) {
                WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Room Not Found", "Room #" + roomNumber + " does not exist.");
                return;
            }
            request.setAttribute("room", roomOpt.get());
            request.setAttribute("originalRoomNumber", roomNumber);
            request.setAttribute("editMode", Boolean.TRUE);
            WebSupport.forward(request, response, "/WEB-INF/views/rooms/form.jsp");
        } catch (BusinessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid Parameter", ex.getMessage());
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String roomNumberRaw = WebSupport.param(request, "roomNumber");
        String rentRaw = WebSupport.param(request, "monthlyRent");
        String capacityRaw = WebSupport.param(request, "capacity");
        String building = WebSupport.param(request, "building");

        try {
            int roomNumber = WebSupport.parseRequiredInt(roomNumberRaw, "Room Number");
            BigDecimal rent = WebSupport.parseRequiredDecimal(rentRaw, "Monthly Rent");
            int capacity = WebSupport.parseRequiredInt(capacityRaw, "Capacity");
            Room room = new Room(roomNumber, null, rent, capacity, building);
            roomService.createRoom(room);
            WebSupport.setFlashSuccess(request, "Room #" + roomNumber + " created successfully.");
            WebSupport.redirect(request, response, "/rooms/detail?number=" + roomNumber);
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formRoomNumber", roomNumberRaw);
            request.setAttribute("formMonthlyRent", rentRaw);
            request.setAttribute("formCapacity", capacityRaw);
            request.setAttribute("formBuilding", building);
            WebSupport.forward(request, response, "/WEB-INF/views/rooms/form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalRaw = WebSupport.param(request, "originalRoomNumber");
        String roomNumberRaw = WebSupport.param(request, "roomNumber");
        String rentRaw = WebSupport.param(request, "monthlyRent");
        String capacityRaw = WebSupport.param(request, "capacity");
        String building = WebSupport.param(request, "building");

        try {
            int originalNumber = WebSupport.parseRequiredInt(originalRaw, "Original Room Number");
            int newNumber = WebSupport.parseRequiredInt(roomNumberRaw, "Room Number");
            BigDecimal rent = WebSupport.parseRequiredDecimal(rentRaw, "Monthly Rent");
            int capacity = WebSupport.parseRequiredInt(capacityRaw, "Capacity");
            Room updated = new Room(newNumber, null, rent, capacity, building);
            CascadeReport report = roomService.updateRoom(originalNumber, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/rooms/detail?number=" + newNumber);
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("originalRoomNumber", originalRaw);
            request.setAttribute("formRoomNumber", roomNumberRaw);
            request.setAttribute("formMonthlyRent", rentRaw);
            request.setAttribute("formCapacity", capacityRaw);
            request.setAttribute("formBuilding", building);
            WebSupport.forward(request, response, "/WEB-INF/views/rooms/form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int roomNumber = WebSupport.parseRequiredInt(WebSupport.param(request, "number"), "Room Number");
            CascadeReport report = roomService.deleteRoom(roomNumber);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/rooms");
    }

    private void handleAssign(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String studentNumber = WebSupport.param(request, "studentNumber");
        String roomRaw = WebSupport.param(request, "roomNumber");
        String from = WebSupport.param(request, "from");
        try {
            int roomNumber = WebSupport.parseRequiredInt(roomRaw, "Room");
            roomService.assignStudent(roomNumber, studentNumber);
            WebSupport.setFlashSuccess(request, "Student " + studentNumber + " assigned to Room #" + roomNumber + ".");
            if ("student".equals(from)) {
                WebSupport.redirect(request, response, "/students/detail?number=" + WebSupport.urlEncode(studentNumber));
            } else {
                WebSupport.redirect(request, response, "/rooms/detail?number=" + roomNumber);
            }
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
            if ("student".equals(from)) {
                WebSupport.redirect(request, response, "/students/detail?number=" + WebSupport.urlEncode(studentNumber));
            } else if (!roomRaw.isEmpty()) {
                WebSupport.redirect(request, response, "/rooms/detail?number=" + WebSupport.urlEncode(roomRaw));
            } else {
                WebSupport.redirect(request, response, "/rooms");
            }
        }
    }

    private void handleRelease(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String studentNumber = WebSupport.param(request, "studentNumber");
        String roomRaw = WebSupport.param(request, "roomNumber");
        String from = WebSupport.param(request, "from");
        try {
            roomService.releaseStudent(studentNumber);
            WebSupport.setFlashSuccess(request, "Room released for student " + studentNumber + ".");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        if ("student".equals(from)) {
            WebSupport.redirect(request, response, "/students/detail?number=" + WebSupport.urlEncode(studentNumber));
        } else if (!roomRaw.isEmpty()) {
            WebSupport.redirect(request, response, "/rooms/detail?number=" + WebSupport.urlEncode(roomRaw));
        } else {
            WebSupport.redirect(request, response, "/rooms");
        }
    }
}
