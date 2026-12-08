package com.s4m.jee.school.persistence;

import java.time.LocalDate;
import java.util.List;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.BookLoan;

/**
 * Data access contract for {@link Book} catalog records and {@link BookLoan} history.
 */
public interface BookRepository extends GenericDao<Book, String> {

    /**
     * Updates a book's catalog metadata, including call-number renames cascaded to loan history.
     *
     * @param originalCallNumber the current call number
     * @param updated the new book values
     * @return {@code true} if updated
     */
    boolean update(String originalCallNumber, Book updated);

    /**
     * Searches books by keyword and availability filter.
     *
     * @param keyword optional text matched against call number, title, author, or borrower
     * @param availability {@code available}, {@code borrowed}, or {@code null} for all
     * @return matching books
     */
    List<Book> search(String keyword, String availability);

    /**
     * Returns all books currently borrowed by the given student.
     *
     * @param studentNumber the student number
     * @return borrowed books
     */
    List<Book> findByBorrower(String studentNumber);

    /**
     * Atomically borrows an available book and records a new loan history entry.
     *
     * @param callNumber the book call number
     * @param studentNumber the borrower's student number
     * @param studentNameSnapshot the borrower's name snapshot
     * @param loanDate the borrow date
     * @return {@code true} if the book was available and successfully borrowed
     */
    boolean borrowBook(String callNumber, String studentNumber, String studentNameSnapshot, LocalDate loanDate);

    /**
     * Atomically returns a borrowed book and closes its open loan history entry.
     *
     * @param callNumber the book call number
     * @param returnDate the return date
     * @return {@code true} if the book was borrowed and successfully returned
     */
    boolean returnBook(String callNumber, LocalDate returnDate);

    /**
     * Closes and releases all active loans held by a student prior to deletion.
     *
     * @param studentNumber the student number
     * @param returnDate the return date
     * @return the number of released books
     */
    int releaseAllByStudent(String studentNumber, LocalDate returnDate);

    /**
     * Returns the loan history for a specific book.
     *
     * @param callNumber the book call number
     * @return loan history entries ordered newest first
     */
    List<BookLoan> findHistoryByCallNumber(String callNumber);

    /**
     * Returns the most recent library loan entries.
     *
     * @param limit maximum number of entries to return
     * @return recent loan history
     */
    List<BookLoan> findRecentHistory(int limit);

    /**
     * Counts loan history entries associated with a book call number.
     *
     * @param callNumber the book call number
     * @return history entry count
     */
    int countHistoryByCallNumber(String callNumber);
}
