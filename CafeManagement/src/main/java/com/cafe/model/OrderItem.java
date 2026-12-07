package com.cafe.model;

public class OrderItem {
    private Product product;
    private int quantity;
    private String note;          // Ví dụ: ít đá, không đường...

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.note = "";
    }

    public OrderItem(Product product, int quantity, String note) {
        this.product = product;
        this.quantity = quantity;
        this.note = note;
    }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return product.getName() + " x" + quantity + " = " + String.format("%,.0f₫", getSubtotal());
    }
}
