package com.cafe.ui;

import com.cafe.MainApp;
import com.cafe.service.DataStore;
import com.cafe.util.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Lobby chính - trung tâm điều hướng
 */
public class LobbyView {

    private final MainApp app;
    private final BorderPane root;
    private final DataStore store = DataStore.getInstance();

    public LobbyView(MainApp app) {
        this.app = app;
        this.root = new BorderPane();
        root.setBackground(UIHelper.createSoftBackground());
        root.setPadding(new Insets(30, 40, 30, 40));

        buildUI();
    }

    private void buildUI() {
        // ===== TOP BAR =====
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("☕  Café Manager");
        logo.setFont(Font.font("System", FontWeight.BOLD, 26));
        logo.setTextFill(Color.web(UIHelper.EMERALD_DARK));

        Region spacer = UIHelper.createSpacer();

        Label dateLbl = new Label(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("vi", "VN"))));
        dateLbl.setFont(UIHelper.BODY_FONT);
        dateLbl.setTextFill(Color.web(UIHelper.TEXT_GRAY));

        topBar.getChildren().addAll(logo, spacer, dateLbl);
        root.setTop(topBar);

        // ===== CENTER CONTENT =====
        VBox center = new VBox(28);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(30, 0, 0, 0));

        // Welcome + Stats
        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER);

        statsRow.getChildren().addAll(
                createStatCard("💰", "Doanh thu hôm nay", String.format("%,.0f₫", store.getTodayRevenue())),
                createStatCard("🧾", "Đơn đã thanh toán", String.valueOf(store.getTodayOrderCount())),
                createStatCard("⏳", "Đơn đang xử lý", String.valueOf(store.getActiveOrders().size()))
        );

        // Module grid
        Label sectionTitle = UIHelper.createHeader("Chức năng chính");
        sectionTitle.setPadding(new Insets(10, 0, 0, 0));

        FlowPane moduleGrid = new FlowPane();
        moduleGrid.setHgap(22);
        moduleGrid.setVgap(22);
        moduleGrid.setAlignment(Pos.CENTER);
        moduleGrid.setPrefWrapLength(900);

        moduleGrid.getChildren().addAll(
                UIHelper.createModuleCard("📋", "Quản lý Menu", "Thêm • Sửa • Xóa món", () -> openMenuView()),
                UIHelper.createModuleCard("🛒", "Đặt hàng", "Tạo đơn mới", () -> openOrderView()),
                UIHelper.createModuleCard("💳", "Giao dịch", "Lịch sử thanh toán", () -> openTransactionView()),
                UIHelper.createModuleCard("📦", "Quản lý Kho", "Tồn kho & cảnh báo", () -> openInventoryView()),
                UIHelper.createModuleCard("📊", "Báo cáo", "Doanh thu & thống kê", () -> openReportView()),
                UIHelper.createModuleCard("⚙️", "Cài đặt", "Thông tin hệ thống", () -> showAbout())
        );

        center.getChildren().addAll(statsRow, sectionTitle, moduleGrid);
        root.setCenter(center);

        // Footer
        Label footer = new Label("Thiết kế theo phong cách iOS Liquid Glass  •  Trắng + Emerald");
        footer.setFont(UIHelper.SMALL_FONT);
        footer.setTextFill(Color.web(UIHelper.TEXT_GRAY));
        footer.setAlignment(Pos.CENTER);
        BorderPane.setAlignment(footer, Pos.CENTER);
        root.setBottom(footer);
    }

    private VBox createStatCard(String emoji, String title, String value) {
        VBox card = UIHelper.createGlassCard();
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(260);
        card.setSpacing(6);

        Label icon = new Label(emoji);
        icon.setFont(Font.font(22));

        Label titleLbl = new Label(title);
        titleLbl.setFont(UIHelper.SMALL_FONT);
        titleLbl.setTextFill(Color.web(UIHelper.TEXT_GRAY));

        Label valueLbl = new Label(value);
        valueLbl.setFont(Font.font("System", FontWeight.BOLD, 22));
        valueLbl.setTextFill(Color.web(UIHelper.EMERALD_DARK));

        card.getChildren().addAll(icon, titleLbl, valueLbl);
        return card;
    }

    private void openMenuView() {
        MenuView view = new MenuView(app);
        app.getPrimaryStage().setScene(new javafx.scene.Scene(view.getRoot(), 1200, 780));
    }

    private void openOrderView() {
        OrderView view = new OrderView(app);
        app.getPrimaryStage().setScene(new javafx.scene.Scene(view.getRoot(), 1200, 780));
    }

    private void openTransactionView() {
        TransactionView view = new TransactionView(app);
        app.getPrimaryStage().setScene(new javafx.scene.Scene(view.getRoot(), 1200, 780));
    }

    private void openInventoryView() {
        InventoryView view = new InventoryView(app);
        app.getPrimaryStage().setScene(new javafx.scene.Scene(view.getRoot(), 1200, 780));
    }

    private void openReportView() {
        ReportView view = new ReportView(app);
        app.getPrimaryStage().setScene(new javafx.scene.Scene(view.getRoot(), 1200, 780));
    }

    private void showAbout() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Về hệ thống");
        alert.setHeaderText("Café Management System");
        alert.setContentText("Phiên bản 1.0\nThiết kế phong cách iOS Liquid Glass\nTông màu: Trắng + Emerald (#50C878)\n\nBài tập thiết kế phần mềm - JavaFX");
        alert.showAndWait();
    }

    public BorderPane getRoot() {
        return root;
    }
}
