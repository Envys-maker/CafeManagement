package com.cafe.service;

import com.cafe.model.*;

public class OrderService {
    private final DataStore store = DataStore.getInstance();

    public Order createOrder() {
        Order order = new Order();
        store.addOrder(order);
        return order;
    }

    public void addItemToOrder(Order order, Product product, int quantity, String note) {
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("Không đủ hàng trong kho cho món: " + product.getName());
        }
        OrderItem item = new OrderItem(product, quantity, note);
        order.addItem(item);
        store.updateOrder(order);
    }

    public void updateOrderStatus(Order order, Order.Status status) {
        order.setStatus(status);
        store.updateOrder(order);
    }

    /**
     * Thanh toán đơn → tạo Transaction + trừ kho
     */
    public Transaction checkout(Order order, String paymentMethod) {
        if (order.getItems().isEmpty()) {
            throw new IllegalStateException("Đơn hàng trống!");
        }

        // Trừ kho
        for (OrderItem item : order.getItems()) {
            Product p = item.getProduct();
            p.setStock(p.getStock() - item.getQuantity());
            store.updateProduct(p);
        }

        order.setStatus(Order.Status.COMPLETED);
        order.setPaymentMethod(paymentMethod);
        store.updateOrder(order);

        Transaction txn = new Transaction(order, paymentMethod);
        store.addTransaction(txn);
        return txn;
    }

    public void cancelOrder(Order order) {
        order.setStatus(Order.Status.CANCELLED);
        store.updateOrder(order);
    }
}
