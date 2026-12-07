# ☕ Café Management System – Liquid Glass Edition

Hệ thống quản lý quán cafe viết bằng **Java + JavaFX**, giao diện theo phong cách **iOS Liquid Glass** với tông màu **Trắng + Emerald Green (#50C878)**.

## Tính năng chính

| Module            | Mô tả                                                                 |
|-------------------|-----------------------------------------------------------------------|
| **Lobby**         | Dashboard tổng quan: doanh thu hôm nay, đơn đang xử lý, điều hướng   |
| **Quản lý Menu**  | CRUD món (thêm / sửa / xóa), phân loại, giá, tồn kho                 |
| **Đặt hàng**      | Chọn món → thêm vào giỏ → thanh toán → tự động trừ kho               |
| **Giao dịch**     | Lịch sử thanh toán, doanh thu                                        |
| **Quản lý Kho**   | Xem tồn kho, cảnh báo sắp hết, điều chỉnh số lượng                   |
| **Báo cáo**       | Tổng doanh thu, top món bán chạy                                     |

Tất cả dữ liệu được quản lý tập trung qua `DataStore` (singleton) → các chức năng liên kết logic chặt chẽ với nhau.

## Yêu cầu

- JDK 25 (LTS)
- Maven 3.9+
- JavaFX (đã khai báo trong `pom.xml`)
- Đảm bảo JDK 25 là Java runtime đang được Maven sử dụng khi build và chạy ứng dụng.

## Cách chạy trên VSCode

### 1. Cài Extension cần thiết
- **Extension Pack for Java** (Microsoft)
- **Maven for Java**

### 2. Mở project
```bash
# Mở thư mục CafeManagement trong VSCode
code CafeManagement
```

### 3. Chạy bằng Maven
```bash
mvn clean javafx:run
```

Hoặc dùng JavaFX Maven plugin đã cấu hình sẵn trong `pom.xml`.

### 4. (Tùy chọn) Tạo file launch.json cho VSCode

Tạo file `.vscode/launch.json`:

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Launch Cafe Management",
      "request": "launch",
      "mainClass": "com.cafe.MainApp",
      "projectName": "CafeManagement"
    }
  ]
}
```

## Cấu trúc thư mục

```
CafeManagement/
├── pom.xml
├── src/main/java/com/cafe/
│   ├── MainApp.java
│   ├── model/
│   │   ├── Product.java
│   │   ├── OrderItem.java
│   │   ├── Order.java
│   │   └── Transaction.java
│   ├── service/
│   │   ├── DataStore.java
│   │   └── OrderService.java
│   ├── ui/
│   │   ├── LobbyView.java
│   │   ├── MenuView.java
│   │   ├── OrderView.java
│   │   ├── TransactionView.java
│   │   ├── InventoryView.java
│   │   └── ReportView.java
│   └── util/
│       └── UIHelper.java
└── src/main/resources/
    └── styles.css
```

## Phong cách giao diện

- Nền gradient trắng → xanh rất nhạt
- Card / Panel: nền trắng trong suốt (`rgba(255,255,255,0.72)`) + bo góc 20px + đổ bóng mềm → mô phỏng **Liquid Glass**
- Accent chính: **Emerald `#50C878`**
- Hover effect nhẹ, chuyển màu sang emerald nhạt
- Typography sạch, khoảng trắng rộng (iOS style)

## Ghi chú

- Dữ liệu hiện tại lưu **in-memory** (có sẵn 10 món mẫu). Khi tắt chương trình sẽ mất.
- Có thể mở rộng dễ dàng sang JSON file hoặc SQLite / MySQL.
- Hiệu ứng glass được mô phỏng bằng CSS + DropShadow (JavaFX chưa hỗ trợ backdrop-filter thật như CSS web).

Chúc bạn làm bài tập tốt!
