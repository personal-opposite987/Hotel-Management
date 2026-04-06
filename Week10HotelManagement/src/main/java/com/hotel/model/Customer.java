package com.hotel.model;

public class Customer {
    private int customerId;
    private String name;
    private String contactNumber;
    private int roomNumberAllocated;
    private int plannedStayDays;

    public Customer(int customerId, String name, String contactNumber, int roomNumberAllocated, int plannedStayDays) {
        this.customerId = customerId;
        this.name = name;
        this.contactNumber = contactNumber;
        this.roomNumberAllocated = roomNumberAllocated;
        this.plannedStayDays = plannedStayDays;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public int getRoomNumberAllocated() {
        return roomNumberAllocated;
    }

    public int getPlannedStayDays() {
        return plannedStayDays;
    }
}
