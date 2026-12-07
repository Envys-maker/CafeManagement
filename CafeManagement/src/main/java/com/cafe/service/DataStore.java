package com.cafe.service;

import com.cafe.model.*;
import com.cafe.util.ProductImageStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lưu trữ dữ liệu in-memory (có thể mở rộng sang file/JSON hoặc database sau).
 * Tất cả Service dùng chung một instance này → đảm bảo tính liên kết chặt chẽ.
 */
public class DataStore {
    private static DataStore instance;

    private final List<Product> products = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();

    private DataStore() {
        seedSampleData();
        try {
            ProductImageStore.restoreImages(products);
        } catch (IOException e) {
            throw new IllegalStateException("Không thể tải danh sách ảnh sản phẩm.", e);
        }
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // ========== Product ==========
    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public List<Product> getAvailableProducts() {
        return products.stream().filter(Product::isAvailable).collect(Collectors.toList());
    }

    public void addProduct(Product p) {
        products.add(p);
    }

    public void updateProduct(Product p) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(p.getId())) {
                products.set(i, p);
                return;
            }
        }
    }

    public void deleteProduct(String id) {
        products.removeIf(p -> p.getId().equals(id));
    }

    public Product findProductById(String id) {
        return products.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    // ========== Order ==========
    public List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }

    public List<Order> getActiveOrders() {
        return orders.stream()
                .filter(o -> o.getStatus() != Order.Status.COMPLETED && o.getStatus() != Order.Status.CANCELLED)
                .collect(Collectors.toList());
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    public void updateOrder(Order order) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(order.getId())) {
                orders.set(i, order);
                return;
            }
        }
    }

    // ========== Transaction ==========
    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    public void addTransaction(Transaction txn) {
        transactions.add(txn);
    }

    public double getTodayRevenue() {
        return transactions.stream()
                .filter(t -> t.getPaidAt().toLocalDate().equals(java.time.LocalDate.now()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public int getTodayOrderCount() {
        return (int) transactions.stream()
                .filter(t -> t.getPaidAt().toLocalDate().equals(java.time.LocalDate.now()))
                .count();
    }

    private void seedSampleData() {
        products.add(new Product("Cà phê sữa đá", "Coffee", 35000, 100, "Cà phê phin truyền thống + sữa đặc"));
        products.add(new Product("Cà phê đen đá", "Coffee", 30000, 100, "Cà phê phin đậm đà"));
        products.add(new Product("Bạc xỉu", "Coffee", 38000, 80, "Sữa nhiều, cà phê ít"));
        products.add(new Product("Trà đào cam sả", "Tea", 45000, 60, "Trà đen + đào + cam + sả"));
        products.add(new Product("Trà sữa matcha", "Tea", 48000, 50, "Matcha Nhật Bản"));
        products.add(new Product("Nước ép cam", "Juice", 40000, 40, "Cam tươi 100%"));
        products.add(new Product("Sinh tố bơ", "Juice", 45000, 30, "Bơ sáp Đà Lạt"));
        products.add(new Product("Bánh mì thịt nguội", "Food", 35000, 25, "Bánh mì + thịt nguội + rau"));
        products.add(new Product("Croissant bơ", "Food", 32000, 20, "Bánh sừng bò Pháp"));
        products.add(new Product("Tiramisu", "Dessert", 55000, 15, "Bánh Tiramisu Ý"));
    }
}
