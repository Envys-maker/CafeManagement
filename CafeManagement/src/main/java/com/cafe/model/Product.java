package com.cafe.model;

import java.util.UUID;

public class Product {
    private String id;
    private String name;
    private String category;      // Coffee, Tea, Juice, Food, Dessert
    private double price;
    private int stock;
    private String description;
    private String imagePath;
    private boolean available;

    public Product() {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.available = true;
    }

    public Product(String name, String category, double price, int stock, String description) {
        this();
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.description = description;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public boolean isAvailable() { return available && stock > 0; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return name + " - " + String.format("%,.0f₫", price);
    }
}
