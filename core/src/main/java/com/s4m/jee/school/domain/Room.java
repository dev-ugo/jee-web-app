package com.s4m.jee.school.domain;

import java.math.BigDecimal;

/**
 * Represents a residence room that can host one or more students up to its capacity.
 */
public class Room {

    private int roomNumber;
    private String primaryStudentNumber;
    private BigDecimal monthlyRent;
    private int capacity;
    private String building;
    private int occupantsCount;

    /**
     * Creates an empty room with a default capacity of 1 and zero rent.
     */
    public Room() {
        this.capacity = 1;
        this.monthlyRent = BigDecimal.ZERO;
        this.building = "";
    }

    /**
     * Creates a room with all persisted attributes.
     *
     * @param roomNumber the unique room number
     * @param primaryStudentNumber the primary occupant's student number, or {@code null}
     * @param monthlyRent the monthly rent amount
     * @param capacity the maximum number of occupants (at least 1)
     * @param building the building name
     */
    public Room(int roomNumber, String primaryStudentNumber, BigDecimal monthlyRent, int capacity, String building) {
        this.roomNumber = roomNumber;
        this.primaryStudentNumber = primaryStudentNumber;
        this.monthlyRent = monthlyRent != null ? monthlyRent : BigDecimal.ZERO;
        this.capacity = Math.max(1, capacity);
        this.building = building != null ? building : "";
    }

    /**
     * Returns the unique room number.
     *
     * @return the room number
     */
    public int getRoomNumber() {
        return roomNumber;
    }

    /**
     * Sets the unique room number.
     *
     * @param roomNumber the room number
     */
    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    /**
     * Returns the primary occupant's student number, if any.
     *
     * @return the primary student number or {@code null}
     */
    public String getPrimaryStudentNumber() {
        return primaryStudentNumber;
    }

    /**
     * Sets the primary occupant's student number.
     *
     * @param primaryStudentNumber the primary student number or {@code null}
     */
    public void setPrimaryStudentNumber(String primaryStudentNumber) {
        this.primaryStudentNumber = primaryStudentNumber;
    }

    /**
     * Returns the monthly rent.
     *
     * @return the monthly rent
     */
    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    /**
     * Sets the monthly rent.
     *
     * @param monthlyRent the monthly rent
     */
    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    /**
     * Returns the maximum capacity of this room.
     *
     * @return the maximum number of occupants
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Sets the maximum capacity of this room.
     *
     * @param capacity the maximum number of occupants
     */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    /**
     * Returns the building name.
     *
     * @return the building name
     */
    public String getBuilding() {
        return building;
    }

    /**
     * Sets the building name.
     *
     * @param building the building name
     */
    public void setBuilding(String building) {
        this.building = building;
    }

    /**
     * Returns the current number of assigned students.
     *
     * @return the current occupant count
     */
    public int getOccupantsCount() {
        return occupantsCount;
    }

    /**
     * Sets the current number of assigned students.
     *
     * @param occupantsCount the current occupant count
     */
    public void setOccupantsCount(int occupantsCount) {
        this.occupantsCount = occupantsCount;
    }

    /**
     * Returns the number of remaining free spots in this room.
     *
     * @return the number of available spots (never negative)
     */
    public int getAvailableSpots() {
        return Math.max(0, capacity - occupantsCount);
    }

    /**
     * Returns whether this room has reached its maximum capacity.
     *
     * @return {@code true} if no spots remain
     */
    public boolean isFull() {
        return occupantsCount >= capacity;
    }

    /**
     * Returns whether this room currently has no occupants.
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return occupantsCount == 0;
    }

    @Override
    public String toString() {
        return "Room [roomNumber=" + roomNumber + ", building=" + building
                + ", monthlyRent=" + monthlyRent + ", occupancy=" + occupantsCount + "/" + capacity + "]";
    }
}
