package com.cafe.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private String id;
    private Order order;
    private LocalDateTime paidAt;
    private double amount;
    private String paymentMethod;
    private String note;

    public Transaction(Order order, String paymentMethod) {
        this.id = "TXN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.order = order;
        this.paidAt = LocalDateTime.now();
        this.amount = order.getTotal();
        this.paymentMethod = paymentMethod;
        this.note = "";
    }

    public String getId() { return id; }
    public Order getOrder() { return order; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
