package com.s4m.jee.school.domain;

import java.math.BigDecimal;

/**
 * Holds global school metrics displayed on the administrator dashboard.
 */
public class DashboardStats {

    private int totalStudents;
    private int housedStudents;
    private int totalRooms;
    private int totalRoomCapacity;
    private int occupiedRooms;
    private int totalBooks;
    private int borrowedBooks;
    private int totalCourses;
    private int totalCourseCapacity;
    private int totalEnrollments;
    private int passedEnrollments;
    private BigDecimal averageGrade;
    private int totalUsers;
    private int adminUsers;

    /**
     * Creates a zero-initialized statistics container.
     */
    public DashboardStats() {
    }

    /**
     * Returns the total number of students.
     *
     * @return total number of students
     */
    public int getTotalStudents() {
        return totalStudents;
    }

    /**
     * Sets the total number of students.
     *
     * @param totalStudents total number of students
     */
    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    /**
     * Returns the number of housed students.
     *
     * @return number of students assigned to a room
     */
    public int getHousedStudents() {
        return housedStudents;
    }

    /**
     * Sets the number of housed students.
     *
     * @param housedStudents number of housed students
     */
    public void setHousedStudents(int housedStudents) {
        this.housedStudents = housedStudents;
    }

    /**
     * Returns the total number of rooms.
     *
     * @return total number of rooms
     */
    public int getTotalRooms() {
        return totalRooms;
    }

    /**
     * Sets the total number of rooms.
     *
     * @param totalRooms total number of rooms
     */
    public void setTotalRooms(int totalRooms) {
        this.totalRooms = totalRooms;
    }

    /**
     * Returns the cumulative capacity across all rooms.
     *
     * @return cumulative room capacity
     */
    public int getTotalRoomCapacity() {
        return totalRoomCapacity;
    }

    /**
     * Sets the cumulative room capacity.
     *
     * @param totalRoomCapacity cumulative room capacity
     */
    public void setTotalRoomCapacity(int totalRoomCapacity) {
        this.totalRoomCapacity = totalRoomCapacity;
    }

    /**
     * Returns the number of rooms with at least one occupant.
     *
     * @return number of occupied rooms
     */
    public int getOccupiedRooms() {
        return occupiedRooms;
    }

    /**
     * Sets the number of occupied rooms.
     *
     * @param occupiedRooms number of occupied rooms
     */
    public void setOccupiedRooms(int occupiedRooms) {
        this.occupiedRooms = occupiedRooms;
    }

    /**
     * Computes the overall room occupancy percentage (0 to 100).
     *
     * @return the occupancy percentage
     */
    public int getRoomOccupancyPercent() {
        if (totalRoomCapacity <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round((housedStudents * 100.0) / totalRoomCapacity));
    }

    /**
     * Returns the total number of books.
     *
     * @return total number of books
     */
    public int getTotalBooks() {
        return totalBooks;
    }

    /**
     * Sets the total number of books.
     *
     * @param totalBooks total number of books
     */
    public void setTotalBooks(int totalBooks) {
        this.totalBooks = totalBooks;
    }

    /**
     * Returns the number of currently borrowed books.
     *
     * @return number of currently borrowed books
     */
    public int getBorrowedBooks() {
        return borrowedBooks;
    }

    /**
     * Sets the number of currently borrowed books.
     *
     * @param borrowedBooks number of currently borrowed books
     */
    public void setBorrowedBooks(int borrowedBooks) {
        this.borrowedBooks = borrowedBooks;
    }

    /**
     * Computes the number of currently available books.
     *
     * @return available book count
     */
    public int getAvailableBooks() {
        return Math.max(0, totalBooks - borrowedBooks);
    }

    /**
     * Returns the total number of courses.
     *
     * @return total number of courses
     */
    public int getTotalCourses() {
        return totalCourses;
    }

    /**
     * Sets the total number of courses.
     *
     * @param totalCourses total number of courses
     */
    public void setTotalCourses(int totalCourses) {
        this.totalCourses = totalCourses;
    }

    /**
     * Returns the cumulative seat capacity across all courses.
     *
     * @return cumulative course capacity
     */
    public int getTotalCourseCapacity() {
        return totalCourseCapacity;
    }

    /**
     * Sets the cumulative course capacity.
     *
     * @param totalCourseCapacity cumulative course capacity
     */
    public void setTotalCourseCapacity(int totalCourseCapacity) {
        this.totalCourseCapacity = totalCourseCapacity;
    }

    /**
     * Returns the total number of enrollments.
     *
     * @return total number of enrollments
     */
    public int getTotalEnrollments() {
        return totalEnrollments;
    }

    /**
     * Sets the total number of enrollments.
     *
     * @param totalEnrollments total number of enrollments
     */
    public void setTotalEnrollments(int totalEnrollments) {
        this.totalEnrollments = totalEnrollments;
    }

    /**
     * Returns the number of passed enrollments.
     *
     * @return number of passed enrollments
     */
    public int getPassedEnrollments() {
        return passedEnrollments;
    }

    /**
     * Sets the number of passed enrollments.
     *
     * @param passedEnrollments number of passed enrollments
     */
    public void setPassedEnrollments(int passedEnrollments) {
        this.passedEnrollments = passedEnrollments;
    }

    /**
     * Returns the overall average grade out of 20.
     *
     * @return overall average grade, or {@code null} if no grades exist
     */
    public BigDecimal getAverageGrade() {
        return averageGrade;
    }

    /**
     * Sets the overall average grade out of 20.
     *
     * @param averageGrade overall average grade out of 20
     */
    public void setAverageGrade(BigDecimal averageGrade) {
        this.averageGrade = averageGrade;
    }

    /**
     * Returns the total number of user accounts.
     *
     * @return total number of user accounts
     */
    public int getTotalUsers() {
        return totalUsers;
    }

    /**
     * Sets the total number of user accounts.
     *
     * @param totalUsers total number of user accounts
     */
    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    /**
     * Returns the number of administrator accounts.
     *
     * @return number of administrator accounts
     */
    public int getAdminUsers() {
        return adminUsers;
    }

    /**
     * Sets the number of administrator accounts.
     *
     * @param adminUsers number of administrator accounts
     */
    public void setAdminUsers(int adminUsers) {
        this.adminUsers = adminUsers;
    }
}
