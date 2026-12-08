package com.s4m.jee.school.domain;

import java.time.LocalDate;

/**
 * Represents a single library loan history record for a book.
 */
public class BookLoan {

    private int id;
    private String bookCallNumber;
    private String bookTitle;
    private String studentNumber;
    private String studentNameSnapshot;
    private LocalDate borrowedAt;
    private LocalDate returnedAt;

    /**
     * Creates an empty loan history entry.
     */
    public BookLoan() {
    }

    /**
     * Creates a complete loan history entry.
     *
     * @param id the record identifier
     * @param bookCallNumber the borrowed book's call number
     * @param bookTitle the book title resolved by join
     * @param studentNumber the borrower's student number (may be {@code null} if deleted)
     * @param studentNameSnapshot the borrower's name captured at borrow time
     * @param borrowedAt the borrow date
     * @param returnedAt the return date, or {@code null} if still active
     */
    public BookLoan(int id, String bookCallNumber, String bookTitle, String studentNumber,
            String studentNameSnapshot, LocalDate borrowedAt, LocalDate returnedAt) {
        this.id = id;
        this.bookCallNumber = bookCallNumber;
        this.bookTitle = bookTitle;
        this.studentNumber = studentNumber;
        this.studentNameSnapshot = studentNameSnapshot;
        this.borrowedAt = borrowedAt;
        this.returnedAt = returnedAt;
    }

    /**
     * Returns the loan entry identifier.
     *
     * @return the identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the loan entry identifier.
     *
     * @param id the identifier
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the borrowed book's call number.
     *
     * @return the book call number
     */
    public String getBookCallNumber() {
        return bookCallNumber;
    }

    /**
     * Sets the borrowed book's call number.
     *
     * @param bookCallNumber the book call number
     */
    public void setBookCallNumber(String bookCallNumber) {
        this.bookCallNumber = bookCallNumber;
    }

    /**
     * Returns the book title.
     *
     * @return the book title
     */
    public String getBookTitle() {
        return bookTitle;
    }

    /**
     * Sets the book title.
     *
     * @param bookTitle the book title
     */
    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    /**
     * Returns the borrower's student number, or {@code null} if the student was deleted.
     *
     * @return the student number or {@code null}
     */
    public String getStudentNumber() {
        return studentNumber;
    }

    /**
     * Sets the borrower's student number.
     *
     * @param studentNumber the student number or {@code null}
     */
    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    /**
     * Returns the borrower's name snapshot captured when the book was borrowed.
     *
     * @return the borrower's name snapshot
     */
    public String getStudentNameSnapshot() {
        return studentNameSnapshot;
    }

    /**
     * Sets the borrower's name snapshot.
     *
     * @param studentNameSnapshot the borrower's name snapshot
     */
    public void setStudentNameSnapshot(String studentNameSnapshot) {
        this.studentNameSnapshot = studentNameSnapshot;
    }

    /**
     * Returns the date when the book was borrowed.
     *
     * @return the borrow date
     */
    public LocalDate getBorrowedAt() {
        return borrowedAt;
    }

    /**
     * Sets the date when the book was borrowed.
     *
     * @param borrowedAt the borrow date
     */
    public void setBorrowedAt(LocalDate borrowedAt) {
        this.borrowedAt = borrowedAt;
    }

    /**
     * Returns the date when the book was returned, or {@code null} if still borrowed.
     *
     * @return the return date or {@code null}
     */
    public LocalDate getReturnedAt() {
        return returnedAt;
    }

    /**
     * Sets the return date.
     *
     * @param returnedAt the return date or {@code null}
     */
    public void setReturnedAt(LocalDate returnedAt) {
        this.returnedAt = returnedAt;
    }

    /**
     * Returns whether this loan is still active (not yet returned).
     *
     * @return {@code true} if {@code returnedAt} is {@code null}
     */
    public boolean isActive() {
        return returnedAt == null;
    }
}
