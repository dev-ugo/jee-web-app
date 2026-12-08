package com.s4m.jee.school.service;

import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.domain.DashboardStats;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.IntegrityAuditReport;
import com.s4m.jee.school.domain.Room;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.persistence.BookRepository;
import com.s4m.jee.school.persistence.CourseRepository;
import com.s4m.jee.school.persistence.EnrollmentRepository;
import com.s4m.jee.school.persistence.IntegrityAuditDao;
import com.s4m.jee.school.persistence.RoomRepository;
import com.s4m.jee.school.persistence.StudentRepository;

/**
 * Default implementation of {@link DashboardService}.
 */
public class DashboardServiceImpl implements DashboardService {

    private final IntegrityAuditDao auditDao;
    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final BookRepository bookRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    /**
     * Creates a dashboard and CSV export service.
     *
     * @param auditDao the audit and metrics DAO
     * @param studentRepository the student repository
     * @param roomRepository the room repository
     * @param bookRepository the book repository
     * @param courseRepository the course repository
     * @param enrollmentRepository the enrollment repository
     */
    public DashboardServiceImpl(IntegrityAuditDao auditDao, StudentRepository studentRepository,
            RoomRepository roomRepository, BookRepository bookRepository,
            CourseRepository courseRepository, EnrollmentRepository enrollmentRepository) {
        this.auditDao = auditDao;
        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
        this.bookRepository = bookRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public DashboardStats loadStats() {
        return auditDao.loadDashboardStats();
    }

    @Override
    public IntegrityAuditReport runIntegrityAudit() {
        return auditDao.runIntegrityAudit();
    }

    @Override
    public String exportCsv(String entityType) {
        StringBuilder sb = new StringBuilder();
        String key = entityType == null ? "" : entityType.trim().toLowerCase();
        switch (key) {
            case "students" -> {
                sb.append("StudentNumber;FullName;Age;RoomNumber;Address\n");
                for (Student s : studentRepository.findAll()) {
                    sb.append(csvCell(s.getNumber())).append(';')
                            .append(csvCell(s.getName())).append(';')
                            .append(s.getAge()).append(';')
                            .append(s.getRoomNumber() > 0 ? s.getRoomNumber() : "").append(';')
                            .append(csvCell(s.getAddress())).append('\n');
                }
            }
            case "rooms" -> {
                sb.append("RoomNumber;Building;MonthlyRent;Occupants;Capacity\n");
                for (Room r : roomRepository.findAll()) {
                    sb.append(r.getRoomNumber()).append(';')
                            .append(csvCell(r.getBuilding())).append(';')
                            .append(r.getMonthlyRent()).append(';')
                            .append(r.getOccupantsCount()).append(';')
                            .append(r.getCapacity()).append('\n');
                }
            }
            case "books" -> {
                sb.append("CallNumber;Title;Author;Status;Borrower;LoanDate\n");
                for (Book b : bookRepository.findAll()) {
                    sb.append(csvCell(b.getCallNumber())).append(';')
                            .append(csvCell(b.getTitle())).append(';')
                            .append(csvCell(b.getAuthor())).append(';')
                            .append(b.isAvailable() ? "Available" : "Borrowed").append(';')
                            .append(csvCell(b.getBorrowerName() != null ? b.getBorrowerName() : b.getBorrowerNumber())).append(';')
                            .append(b.getLoanDate() != null ? b.getLoanDate() : "").append('\n');
                }
            }
            case "courses" -> {
                sb.append("Code;Title;Hours;Credits;Enrolled;Capacity;Coordinator\n");
                for (Course c : courseRepository.findAll()) {
                    sb.append(csvCell(c.getCode())).append(';')
                            .append(csvCell(c.getTitle())).append(';')
                            .append(c.getHours()).append(';')
                            .append(c.getCredits()).append(';')
                            .append(c.getEnrolledCount()).append(';')
                            .append(c.getCapacity()).append(';')
                            .append(csvCell(c.getCoordinator())).append('\n');
                }
            }
            case "enrollments" -> {
                sb.append("CourseCode;CourseTitle;StudentNumber;StudentName;Grade;Status;EnrolledAt\n");
                for (Enrollment e : enrollmentRepository.findFiltered(null, null, null)) {
                    sb.append(csvCell(e.getCourseCode())).append(';')
                            .append(csvCell(e.getCourseTitle())).append(';')
                            .append(csvCell(e.getStudentNumber())).append(';')
                            .append(csvCell(e.getStudentName())).append(';')
                            .append(e.getGrade() != null ? e.getGrade() : "").append(';')
                            .append(e.getStatus().name()).append(';')
                            .append(e.getEnrolledAt() != null ? e.getEnrolledAt() : "").append('\n');
                }
            }
            default -> throw new BusinessException("Unsupported CSV export entity: " + entityType);
        }
        return sb.toString();
    }

    /**
     * Escapes a CSV cell according to RFC 4180 and neutralizes spreadsheet formulas
     * ({@code =}, {@code +}, {@code -}, {@code @}) to prevent CSV injection.
     *
     * @param raw the raw cell value
     * @return the sanitized CSV cell
     */
    public static String csvCell(String raw) {
        if (raw == null) {
            return "";
        }
        String sanitized = raw.replace('\r', ' ').replace('\n', ' ');
        if (!sanitized.isEmpty()) {
            char first = sanitized.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                sanitized = "'" + sanitized;
            }
        }
        if (sanitized.contains(";") || sanitized.contains("\"")) {
            return "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }
}
