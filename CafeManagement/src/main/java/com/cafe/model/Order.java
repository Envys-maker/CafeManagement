package com.cafe.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order {
    public enum Status {
        PENDING,      // Đang chờ
        PREPARING,    // Đang pha chế
        READY,        // Sẵn sàng
        COMPLETED,    // Đã thanh toán
        CANCELLED
    }

    private String id;
    private List<OrderItem> items;
    private LocalDateTime createdAt;
    private Status status;
    private String tableNumber;     // null nếu mang về
    private String customerName;
    private double total;
    private String paymentMethod;   // Cash, Card, Momo, Bank...

    public Order() {
        this.id = "ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.items = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.status = Status.PENDING;
    }

    public void addItem(OrderItem item) {
        items.add(item);
        recalculateTotal();
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        recalculateTotal();
    }

    public void recalculateTotal() {
        total = items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    // Getters & Setters
    public String getId() { return id; }
    public List<OrderItem> getItems() { return items; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public double getTotal() { return total; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
