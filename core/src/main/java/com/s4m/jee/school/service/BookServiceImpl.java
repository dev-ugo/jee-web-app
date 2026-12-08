package com.s4m.jee.school.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.BookLoan;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.persistence.BookRepository;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.persistence.StudentRepository;

/**
 * Default implementation of {@link BookService}.
 */
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;

    /**
     * Creates a book service backed by the supplied repositories.
     *
     * @param bookRepository the book repository
     * @param studentRepository the student repository
     */
    public BookServiceImpl(BookRepository bookRepository, StudentRepository studentRepository) {
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public List<Book> search(String keyword, String availability) {
        return bookRepository.search(keyword, availability);
    }

    @Override
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Override
    public Optional<Book> findByCallNumber(String callNumber) {
        if (callNumber == null || callNumber.isBlank()) {
            return Optional.empty();
        }
        return bookRepository.findById(callNumber.trim());
    }

    @Override
    public List<BookLoan> findHistory(String callNumber) {
        return bookRepository.findHistoryByCallNumber(callNumber);
    }

    @Override
    public List<BookLoan> findRecentHistory(int limit) {
        return bookRepository.findRecentHistory(limit);
    }

    @Override
    public void createBook(Book book) {
        validateBook(book);
        if (bookRepository.findById(book.getCallNumber()).isPresent()) {
            throw new BusinessException("A book with call number \"" + book.getCallNumber() + "\" already exists.");
        }
        try {
            bookRepository.create(book);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("A book with this call number already exists.");
            }
            throw ex;
        }
    }

    @Override
    public CascadeReport updateBook(String originalCallNumber, Book updated) {
        validateBook(updated);
        bookRepository.findById(originalCallNumber)
                .orElseThrow(() -> new BusinessException("Book not found: " + originalCallNumber));

        boolean renamed = !originalCallNumber.equals(updated.getCallNumber());
        if (renamed && bookRepository.findById(updated.getCallNumber()).isPresent()) {
            throw new BusinessException("The new call number \"" + updated.getCallNumber() + "\" already exists.");
        }
        int historyCount = bookRepository.countHistoryByCallNumber(originalCallNumber);
        bookRepository.update(originalCallNumber, updated);

        String summary = renamed
                ? "Book call number changed (" + originalCallNumber + " -> " + updated.getCallNumber()
                        + ") — cascaded to " + historyCount + " loan history record(s)."
                : "Book \"" + updated.getTitle() + "\" updated.";
        return new CascadeReport("UPDATE", updated.getCallNumber(), 0, 1, 0,
                renamed ? historyCount : 0, summary);
    }

    @Override
    public CascadeReport deleteBook(String callNumber) {
        Book existing = bookRepository.findById(callNumber)
                .orElseThrow(() -> new BusinessException("Book not found: " + callNumber));
        int historyCount = bookRepository.countHistoryByCallNumber(callNumber);
        bookRepository.deleteById(callNumber);

        String summary = "Book \"" + existing.getTitle() + "\" (" + callNumber + ") deleted"
                + (historyCount > 0
                        ? " — cascade applied: " + historyCount + " loan history record(s) removed."
                        : ".");
        return new CascadeReport("DELETE", callNumber, 0, 1, 0, historyCount, summary);
    }

    @Override
    public void borrowBook(String callNumber, String studentNumber, LocalDate loanDate) {
        Book book = bookRepository.findById(callNumber)
                .orElseThrow(() -> new BusinessException("Book not found: " + callNumber));
        if (!book.isAvailable()) {
            String holder = book.getBorrowerName() != null ? book.getBorrowerName() : book.getBorrowerNumber();
            throw new BusinessException("This book is already borrowed by " + holder
                    + " and cannot be borrowed twice simultaneously.");
        }
        Student student = studentRepository.findById(studentNumber)
                .orElseThrow(() -> new BusinessException("Student not found: " + studentNumber));
        LocalDate effectiveDate = loanDate != null ? loanDate : LocalDate.now();
        boolean borrowed = bookRepository.borrowBook(callNumber, student.getNumber(), student.getName(), effectiveDate);
        if (!borrowed) {
            throw new BusinessException("Unable to borrow this book: it is no longer available.");
        }
    }

    @Override
    public void returnBook(String callNumber) {
        Book book = bookRepository.findById(callNumber)
                .orElseThrow(() -> new BusinessException("Book not found: " + callNumber));
        if (book.isAvailable()) {
            throw new BusinessException("This book is already marked as available.");
        }
        bookRepository.returnBook(callNumber, LocalDate.now());
    }

    private static void validateBook(Book book) {
        if (book == null) {
            throw new BusinessException("Book data is missing.");
        }
        if (book.getCallNumber() == null || book.getCallNumber().isBlank() || book.getCallNumber().length() > 100) {
            throw new BusinessException("Call number is required (max 100 characters).");
        }
        if (book.getTitle() == null || book.getTitle().isBlank() || book.getTitle().length() > 255) {
            throw new BusinessException("Book title is required (max 255 characters).");
        }
        if (book.getAuthor() != null && book.getAuthor().length() > 255) {
            throw new BusinessException("Author name must not exceed 255 characters.");
        }
        book.setCallNumber(book.getCallNumber().trim().toUpperCase());
        book.setTitle(book.getTitle().trim());
        book.setAuthor(book.getAuthor() != null ? book.getAuthor().trim() : "");
    }
}
