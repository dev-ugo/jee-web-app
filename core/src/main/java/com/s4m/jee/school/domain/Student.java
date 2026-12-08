package com.s4m.jee.school.domain;

/**
 * Represents a student enrolled in the school and their optional room assignment.
 */
public class Student {

    private String number;
    private int roomNumber;
    private String name;
    private int age;
    private String address;

    /**
     * Creates an empty student with default values.
     */
    public Student() {
        this("", 0, "", 0, "");
    }

    /**
     * Creates a student with the supplied attributes.
     *
     * @param number the unique student number
     * @param roomNumber the assigned room number, or 0 if unassigned
     * @param name the student's full name
     * @param age the student's age in years
     * @param address the postal address
     */
    public Student(String number, int roomNumber, String name, int age, String address) {
        this.number = number;
        this.roomNumber = roomNumber;
        this.name = name;
        this.age = age;
        this.address = address;
    }

    /**
     * Returns the unique student number.
     *
     * @return the student number
     */
    public String getNumber() {
        return number;
    }

    /**
     * Sets the unique student number.
     *
     * @param number the student number
     */
    public void setNumber(String number) {
        this.number = number;
    }

    /**
     * Returns the assigned room number, or 0 if unassigned.
     *
     * @return the room number
     */
    public int getRoomNumber() {
        return roomNumber;
    }

    /**
     * Sets the assigned room number.
     *
     * @param roomNumber the room number, or 0 if unassigned
     */
    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    /**
     * Returns the student's full name.
     *
     * @return the full name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the student's full name.
     *
     * @param name the full name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the student's age in years.
     *
     * @return the age
     */
    public int getAge() {
        return age;
    }

    /**
     * Sets the student's age in years.
     *
     * @param age the age
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Returns the postal address.
     *
     * @return the postal address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the postal address.
     *
     * @param address the postal address
     */
    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Student [number=" + number + ", roomNumber=" + roomNumber
                + ", name=" + name + ", age=" + age + ", address=" + address + "]";
    }
}
