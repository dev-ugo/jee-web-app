package com.s4m.jee.school.domain;

/**
 * Represents an academic course offered by the school.
 */
public class Course {

    private String code;
    private String title;
    private int hours;
    private int credits;
    private int capacity;
    private String coordinator;
    private int enrolledCount;

    /**
     * Creates an empty course with default hours, credits, and capacity.
     */
    public Course() {
        this.hours = 30;
        this.credits = 3;
        this.capacity = 30;
    }

    /**
     * Creates a course with all persisted attributes.
     *
     * @param code the unique course code (e.g. {@code JEE-101})
     * @param title the full course title
     * @param hours the total teaching hours
     * @param credits the ECTS credit value
     * @param capacity the maximum number of active enrolled students
     * @param coordinator the course coordinator's name
     */
    public Course(String code, String title, int hours, int credits, int capacity, String coordinator) {
        this.code = code;
        this.title = title != null ? title : "";
        this.hours = hours;
        this.credits = Math.max(1, credits);
        this.capacity = Math.max(1, capacity);
        this.coordinator = coordinator != null ? coordinator : "";
    }

    /**
     * Returns the unique course code.
     *
     * @return the course code
     */
    public String getCode() {
        return code;
    }

    /**
     * Sets the unique course code.
     *
     * @param code the course code
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Returns the course title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the course title.
     *
     * @param title the title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the total teaching hours.
     *
     * @return the number of hours
     */
    public int getHours() {
        return hours;
    }

    /**
     * Sets the total teaching hours.
     *
     * @param hours the number of hours
     */
    public void setHours(int hours) {
        this.hours = hours;
    }

    /**
     * Returns the ECTS credits.
     *
     * @return the ECTS credits
     */
    public int getCredits() {
        return credits;
    }

    /**
     * Sets the ECTS credits.
     *
     * @param credits the ECTS credits
     */
    public void setCredits(int credits) {
        this.credits = credits;
    }

    /**
     * Returns the maximum student capacity.
     *
     * @return the maximum capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Sets the maximum student capacity.
     *
     * @param capacity the maximum capacity
     */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    /**
     * Returns the course coordinator's name.
     *
     * @return the coordinator name
     */
    public String getCoordinator() {
        return coordinator;
    }

    /**
     * Sets the course coordinator's name.
     *
     * @param coordinator the coordinator name
     */
    public void setCoordinator(String coordinator) {
        this.coordinator = coordinator;
    }

    /**
     * Returns the current number of active enrollments.
     *
     * @return the active enrollment count
     */
    public int getEnrolledCount() {
        return enrolledCount;
    }

    /**
     * Sets the current number of active enrollments.
     *
     * @param enrolledCount the active enrollment count
     */
    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    /**
     * Returns the number of remaining seats in this course.
     *
     * @return the remaining seats (never negative)
     */
    public int getAvailableSeats() {
        return Math.max(0, capacity - enrolledCount);
    }

    /**
     * Returns whether this course has reached its maximum capacity.
     *
     * @return {@code true} if no seats remain
     */
    public boolean isFull() {
        return enrolledCount >= capacity;
    }

    @Override
    public String toString() {
        return "Course [code=" + code + ", title=" + title + ", hours=" + hours
                + ", credits=" + credits + ", coordinator=" + coordinator + "]";
    }
}
