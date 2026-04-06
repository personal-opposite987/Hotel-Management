package com.hotel.model;

public class TransactionRecord {
    private final int customerId;
    private final String customerName;
    private final int roomNumber;
    private final int daysStayed;
    private final double amount;
    private final String checkoutTime;

    public TransactionRecord(int customerId, String customerName, int roomNumber, int daysStayed, double amount, String checkoutTime) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.daysStayed = daysStayed;
        this.amount = amount;
        this.checkoutTime = checkoutTime;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public int getDaysStayed() {
        return daysStayed;
    }

    public double getAmount() {
        return amount;
    }

    public String getCheckoutTime() {
        return checkoutTime;
    }
}
