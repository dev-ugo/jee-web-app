package com.s4m.jee.school.domain;

import java.time.LocalDate;

/**
 * Represents a library book and its current loan state.
 */
public class Book {

    private String callNumber;
    private String borrowerNumber;
    private String borrowerName;
    private String title;
    private String author;
    private LocalDate loanDate;

    /**
     * Creates an empty book.
     */
    public Book() {
    }

    /**
     * Creates a book with its catalog and loan attributes.
     *
     * @param callNumber the unique library call number
     * @param borrowerNumber the borrowing student's number, or {@code null} if available
     * @param title the book title
     * @param author the author name
     * @param loanDate the current loan date, or {@code null} if available
     */
    public Book(String callNumber, String borrowerNumber, String title, String author, LocalDate loanDate) {
        this.callNumber = callNumber;
        this.borrowerNumber = borrowerNumber;
        this.title = title;
        this.author = author != null ? author : "";
        this.loanDate = loanDate;
    }

    /**
     * Returns the unique call number.
     *
     * @return the call number
     */
    public String getCallNumber() {
        return callNumber;
    }

    /**
     * Sets the unique call number.
     *
     * @param callNumber the call number
     */
    public void setCallNumber(String callNumber) {
        this.callNumber = callNumber;
    }

    /**
     * Returns the current borrower's student number, or {@code null} if available.
     *
     * @return the borrower's student number or {@code null}
     */
    public String getBorrowerNumber() {
        return borrowerNumber;
    }

    /**
     * Sets the current borrower's student number.
     *
     * @param borrowerNumber the borrower's student number or {@code null}
     */
    public void setBorrowerNumber(String borrowerNumber) {
        this.borrowerNumber = borrowerNumber;
    }

    /**
     * Returns the current borrower's full name resolved by join.
     *
     * @return the borrower's name or {@code null}
     */
    public String getBorrowerName() {
        return borrowerName;
    }

    /**
     * Sets the current borrower's full name.
     *
     * @param borrowerName the borrower's name or {@code null}
     */
    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    /**
     * Returns the book title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the book title.
     *
     * @param title the title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the book author.
     *
     * @return the author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Sets the book author.
     *
     * @param author the author
     */
    public void setAuthor(String author) {
        this.author = author;
    }

    /**
     * Returns the date the book was borrowed, or {@code null} if available.
     *
     * @return the loan date or {@code null}
     */
    public LocalDate getLoanDate() {
        return loanDate;
    }

    /**
     * Sets the loan date.
     *
     * @param loanDate the loan date or {@code null}
     */
    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    /**
     * Returns whether this book is currently available for borrowing.
     *
     * @return {@code true} if no student currently holds this book
     */
    public boolean isAvailable() {
        return borrowerNumber == null || borrowerNumber.isBlank();
    }

    @Override
    public String toString() {
        return "Book [callNumber=" + callNumber + ", title=" + title + ", available=" + isAvailable() + "]";
    }
}
