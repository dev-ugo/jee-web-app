package com.s4m.jee.school.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.BookLoan;
import com.s4m.jee.school.domain.CascadeReport;

/**
 * Business service contract for managing the library catalog, exclusive loans, and loan history.
 */
public interface BookService {

    /**
     * Searches books by optional keyword and availability status.
     *
     * @param keyword optional search text
     * @param availability {@code available}, {@code borrowed}, or {@code null}
     * @return matching books
     */
    List<Book> search(String keyword, String availability);

    /**
     * Returns all catalog books ordered by call number.
     *
     * @return all books
     */
    List<Book> findAll();

    /**
     * Finds a book by call number.
     *
     * @param callNumber the book call number
     * @return the matching book, if present
     */
    Optional<Book> findByCallNumber(String callNumber);

    /**
     * Returns the loan history for a specific book.
     *
     * @param callNumber the book call number
     * @return loan history entries
     */
    List<BookLoan> findHistory(String callNumber);

    /**
     * Returns the most recent library loan entries.
     *
     * @param limit maximum number of entries
     * @return recent loan history
     */
    List<BookLoan> findRecentHistory(int limit);

    /**
     * Validates and adds a book to the catalog.
     *
     * @param book the book to create
     */
    void createBook(Book book);

    /**
     * Updates a book's metadata, cascading call-number renames to loan history.
     *
     * @param originalCallNumber the existing call number
     * @param updated the updated book data
     * @return a cascade impact report
     */
    CascadeReport updateBook(String originalCallNumber, Book updated);

    /**
     * Deletes a book and cascades deletion of its loan history.
     *
     * @param callNumber the call number to delete
     * @return a cascade impact report
     */
    CascadeReport deleteBook(String callNumber);

    /**
     * Records an exclusive book loan to a student, rejecting double borrows.
     *
     * @param callNumber the book call number
     * @param studentNumber the borrowing student's number
     * @param loanDate optional loan date (defaults to today)
     */
    void borrowBook(String callNumber, String studentNumber, LocalDate loanDate);

    /**
     * Records the return of a borrowed book and closes its active loan history record.
     *
     * @param callNumber the book call number
     */
    void returnBook(String callNumber);
}
