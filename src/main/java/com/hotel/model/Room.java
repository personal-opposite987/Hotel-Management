package com.hotel.model;

public class Room {
    private int roomNumber;
    private RoomType roomType;
    private double pricePerDay;
    private boolean available;

    public Room(int roomNumber, RoomType roomType, double pricePerDay, boolean available) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerDay = pricePerDay;
        this.available = available;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
