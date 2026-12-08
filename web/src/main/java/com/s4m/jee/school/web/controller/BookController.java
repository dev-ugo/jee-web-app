package com.s4m.jee.school.web.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.service.BookService;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.service.StudentService;
import com.s4m.jee.school.web.util.WebSupport;

/**
 * MVC controller for the library catalog: CRUD, availability filtering, exclusive borrowing,
 * returns, and loan history.
 */
@WebServlet({
    "/books", "/books/new", "/books/detail",
    "/books/edit", "/books/delete", "/books/borrow", "/books/return"
})
public class BookController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient BookService bookService = ServiceRegistry.books();
    private final transient StudentService studentService = ServiceRegistry.students();

    /**
     * Creates the book controller.
     */
    public BookController() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/books" -> {
                    String q = WebSupport.param(request, "q");
                    String status = WebSupport.param(request, "status");
                    request.setAttribute("books", bookService.search(q, status));
                    request.setAttribute("students", studentService.findAll());
                    request.setAttribute("q", q);
                    request.setAttribute("status", status);
                    WebSupport.forward(request, response, "/WEB-INF/views/books/list.jsp");
                }
                case "/books/new" -> WebSupport.forward(request, response, "/WEB-INF/views/books/form.jsp");
                case "/books/detail" -> renderDetail(request, response);
                case "/books/edit" -> renderEdit(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method Not Allowed", "Use a POST form submission for this action.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Unavailable", "Unable to query the library catalog.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/books/new" -> handleCreate(request, response);
                case "/books/edit" -> handleUpdate(request, response);
                case "/books/delete" -> handleDelete(request, response);
                case "/books/borrow" -> handleBorrow(request, response);
                case "/books/return" -> handleReturn(request, response);
                default -> WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Not Found", "The requested book action does not exist.");
            }
        } catch (DataAccessException ex) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database Error", "Unable to complete the book operation.");
        }
    }

    private void renderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String callNumber = WebSupport.param(request, "callNumber");
        Optional<Book> bookOpt = bookService.findByCallNumber(callNumber);
        if (bookOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Book Not Found", "No book matches call number \"" + callNumber + "\".");
            return;
        }
        request.setAttribute("book", bookOpt.get());
        request.setAttribute("history", bookService.findHistory(callNumber));
        request.setAttribute("students", studentService.findAll());
        request.setAttribute("today", LocalDate.now().toString());
        WebSupport.forward(request, response, "/WEB-INF/views/books/detail.jsp");
    }

    private void renderEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String callNumber = WebSupport.param(request, "callNumber");
        Optional<Book> bookOpt = bookService.findByCallNumber(callNumber);
        if (bookOpt.isEmpty()) {
            WebSupport.renderError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Book Not Found", "No book matches call number \"" + callNumber + "\".");
            return;
        }
        request.setAttribute("book", bookOpt.get());
        request.setAttribute("originalCallNumber", bookOpt.get().getCallNumber());
        request.setAttribute("editMode", Boolean.TRUE);
        WebSupport.forward(request, response, "/WEB-INF/views/books/form.jsp");
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String callNumber = WebSupport.param(request, "callNumber");
        String title = WebSupport.param(request, "title");
        String author = WebSupport.param(request, "author");

        try {
            Book book = new Book(callNumber, null, title, author, null);
            bookService.createBook(book);
            WebSupport.setFlashSuccess(request, "Book \"" + book.getTitle()
                    + "\" (" + book.getCallNumber() + ") added to catalog.");
            WebSupport.redirect(request, response, "/books/detail?callNumber=" + WebSupport.urlEncode(book.getCallNumber()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("formCallNumber", callNumber);
            request.setAttribute("formTitle", title);
            request.setAttribute("formAuthor", author);
            WebSupport.forward(request, response, "/WEB-INF/views/books/form.jsp");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String originalCallNumber = WebSupport.param(request, "originalCallNumber");
        String callNumber = WebSupport.param(request, "callNumber");
        String title = WebSupport.param(request, "title");
        String author = WebSupport.param(request, "author");

        try {
            Book updated = new Book(callNumber, null, title, author, null);
            CascadeReport report = bookService.updateBook(originalCallNumber, updated);
            WebSupport.setFlashSuccess(request, report.getSummary());
            WebSupport.redirect(request, response, "/books/detail?callNumber=" + WebSupport.urlEncode(updated.getCallNumber()));
        } catch (BusinessException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("originalCallNumber", originalCallNumber);
            request.setAttribute("formCallNumber", callNumber);
            request.setAttribute("formTitle", title);
            request.setAttribute("formAuthor", author);
            WebSupport.forward(request, response, "/WEB-INF/views/books/form.jsp");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String callNumber = WebSupport.param(request, "callNumber");
        try {
            CascadeReport report = bookService.deleteBook(callNumber);
            WebSupport.setFlashSuccess(request, report.getSummary());
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/books");
    }

    private void handleBorrow(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String callNumber = WebSupport.param(request, "callNumber");
        String studentNumber = WebSupport.param(request, "studentNumber");
        String dateRaw = WebSupport.param(request, "loanDate");
        try {
            LocalDate loanDate = WebSupport.parseOptionalDate(dateRaw, "Loan Date");
            bookService.borrowBook(callNumber, studentNumber, loanDate);
            WebSupport.setFlashSuccess(request, "Loan recorded for book \"" + callNumber + "\".");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        WebSupport.redirect(request, response, "/books/detail?callNumber=" + WebSupport.urlEncode(callNumber));
    }

    private void handleReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String callNumber = WebSupport.param(request, "callNumber");
        String from = WebSupport.param(request, "from");
        String studentNumber = WebSupport.param(request, "studentNumber");
        try {
            bookService.returnBook(callNumber);
            WebSupport.setFlashSuccess(request, "Book \"" + callNumber + "\" returned and marked available.");
        } catch (BusinessException ex) {
            WebSupport.setFlashError(request, ex.getMessage());
        }
        if ("student".equals(from) && !studentNumber.isEmpty()) {
            WebSupport.redirect(request, response, "/students/detail?number=" + WebSupport.urlEncode(studentNumber));
        } else {
            WebSupport.redirect(request, response, "/books/detail?callNumber=" + WebSupport.urlEncode(callNumber));
        }
    }
}
