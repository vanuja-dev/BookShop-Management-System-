package bookshop.model;

import java.sql.Timestamp;

public class Sale {
    private int saleId;
    private int customerId;
    private int userId;
    private Timestamp saleDate;
    private double totalAmount;

    // Constructor for a NEW sale (saleId & saleDate will be assigned by the database)
    public Sale(int customerId, int userId, double totalAmount) {
        this.customerId = customerId;
        this.userId = userId;
        setTotalAmount(totalAmount);
    }

    // Constructor for an EXISTING sale loaded from the database
    public Sale(int saleId, int customerId, int userId, Timestamp saleDate, double totalAmount) {
        this(customerId, userId, totalAmount);
        this.saleId = saleId;
        this.saleDate = saleDate;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(Timestamp saleDate) {
        this.saleDate = saleDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative");
        }
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return "Sale{id=" + saleId + ", customerId=" + customerId + ", total=" + totalAmount + "}";
    }
}