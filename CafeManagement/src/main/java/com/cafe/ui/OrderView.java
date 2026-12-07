package com.cafe.ui;

import com.cafe.MainApp;
import com.cafe.model.*;
import com.cafe.service.DataStore;
import com.cafe.service.OrderService;
import com.cafe.util.UIHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class OrderView {

    private final MainApp app;
    private final BorderPane root;
    private final DataStore store = DataStore.getInstance();
    private final OrderService orderService = new OrderService();

    private Order currentOrder;
    private final ObservableList<OrderItem> cartItems = FXCollections.observableArrayList();
    private Label totalLabel;
    private ListView<OrderItem> cartList;

    public OrderView(MainApp app) {
        this.app = app;
        this.root = new BorderPane();
        this.currentOrder = orderService.createOrder();
        root.setBackground(UIHelper.createSoftBackground());
        root.setPadding(new Insets(25, 35, 25, 35));
        buildUI();
    }

    private void buildUI() {
        // Top
        HBox top = new HBox(15);
        top.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = UIHelper.createSecondaryButton("← Lobby");
        backBtn.setOnAction(e -> app.showLobby());
        Label title = UIHelper.createTitle("Đặt hàng");
        Region spacer = UIHelper.createSpacer();
        Label orderId = new Label("Mã đơn: " + currentOrder.getId());
        orderId.setFont(UIHelper.BODY_FONT);
        orderId.setTextFill(Color.web(UIHelper.TEXT_GRAY));
        top.getChildren().addAll(backBtn, title, spacer, orderId);
        root.setTop(top);

        // Main content - 2 columns
        HBox content = new HBox(25);
        content.setPadding(new Insets(25, 0, 0, 0));

        // LEFT: Product list
        VBox left = new VBox(12);
        left.setPrefWidth(520);

        Label prodTitle = UIHelper.createHeader("Chọn món");
        FlowPane productGrid = new FlowPane(12, 12);
        productGrid.setPrefWrapLength(500);

        for (Product p : store.getAvailableProducts()) {
            productGrid.getChildren().add(createProductCard(p));
        }

        ScrollPane scroll = new ScrollPane(productGrid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        left.getChildren().addAll(prodTitle, scroll);

        // RIGHT: Cart
        VBox right = UIHelper.createGlassCard();
        right.setPrefWidth(380);
        right.setSpacing(15);

        Label cartTitle = UIHelper.createHeader("Giỏ hàng");
        cartList = new ListView<>(cartItems);
        cartList.setPrefHeight(320);
        cartList.setStyle("-fx-background-color: transparent;");
        cartList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(OrderItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    Label name = new Label(item.getProduct().getName() + " x" + item.getQuantity());
                    name.setFont(UIHelper.BODY_FONT);
                    Region sp = new Region();
                    HBox.setHgrow(sp, Priority.ALWAYS);
                    Label price = new Label(String.format("%,.0f₫", item.getSubtotal()));
                    price.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
                    price.setTextFill(Color.web(UIHelper.EMERALD_DARK));
                    Button remove = new Button("✕");
                    remove.setStyle("-fx-background-color: transparent; -fx-text-fill: #EF4444; -fx-cursor: hand;");
                    remove.setOnAction(e -> {
                        currentOrder.removeItem(item);
                        cartItems.remove(item);
                        updateTotal();
                    });
                    row.getChildren().addAll(name, sp, price, remove);
                    setGraphic(row);
                }
            }
        });

        totalLabel = new Label("Tổng: 0₫");
        totalLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        totalLabel.setTextFill(Color.web(UIHelper.EMERALD_DARK));

        // Customer info
        TextField customerField = new TextField();
        customerField.setPromptText("Tên khách (tuỳ chọn)");
        TextField tableField = new TextField();
        tableField.setPromptText("Số bàn (để trống nếu mang về)");

        ComboBox<String> paymentBox = new ComboBox<>(FXCollections.observableArrayList("Tiền mặt", "Thẻ", "MoMo", "Chuyển khoản"));
        paymentBox.getSelectionModel().selectFirst();

        Button checkoutBtn = UIHelper.createPrimaryButton("Thanh toán");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setOnAction(e -> {
            if (cartItems.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Giỏ hàng trống!").showAndWait();
                return;
            }
            currentOrder.setCustomerName(customerField.getText().trim());
            currentOrder.setTableNumber(tableField.getText().trim().isEmpty() ? null : tableField.getText().trim());
            try {
                Transaction txn = orderService.checkout(currentOrder, paymentBox.getValue());
                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Thanh toán thành công");
                success.setHeaderText("Mã giao dịch: " + txn.getId());
                success.setContentText(String.format("Tổng tiền: %,.0f₫\nPhương thức: %s", txn.getAmount(), txn.getPaymentMethod()));
                success.showAndWait();
                // Reset
                currentOrder = orderService.createOrder();
                cartItems.clear();
                updateTotal();
                customerField.clear();
                tableField.clear();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });

        right.getChildren().addAll(cartTitle, cartList, totalLabel,
                new Separator(), customerField, tableField, paymentBox, checkoutBtn);

        content.getChildren().addAll(left, right);
        HBox.setHgrow(left, Priority.ALWAYS);
        root.setCenter(content);
    }

    private VBox createProductCard(Product p) {
        VBox card = UIHelper.createGlassCard();
        card.setPrefWidth(150);
        card.setSpacing(6);
        card.setAlignment(Pos.CENTER);
        card.setCursor(javafx.scene.Cursor.HAND);

        Label name = new Label(p.getName());
        name.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        name.setWrapText(true);
        name.setMaxWidth(130);
        name.setAlignment(Pos.CENTER);

        Label price = new Label(String.format("%,.0f₫", p.getPrice()));
        price.setTextFill(Color.web(UIHelper.EMERALD_DARK));
        price.setFont(Font.font("System", FontWeight.BOLD, 14));

        Label stock = new Label("Còn: " + p.getStock());
        stock.setFont(UIHelper.SMALL_FONT);
        stock.setTextFill(Color.web(UIHelper.TEXT_GRAY));

        card.getChildren().addAll(name, price, stock);

        card.setOnMouseClicked(e -> {
            TextInputDialog qtyDialog = new TextInputDialog("1");
            qtyDialog.setTitle("Số lượng");
            qtyDialog.setHeaderText(p.getName());
            qtyDialog.setContentText("Nhập số lượng:");
            qtyDialog.showAndWait().ifPresent(qtyStr -> {
                try {
                    int qty = Integer.parseInt(qtyStr);
                    if (qty <= 0) return;
                    orderService.addItemToOrder(currentOrder, p, qty, "");
                    // refresh cart
                    cartItems.setAll(currentOrder.getItems());
                    updateTotal();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
                }
            });
        });

        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: rgba(80, 200, 120, 0.2);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + UIHelper.EMERALD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: " + UIHelper.GLASS_BG + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + UIHelper.GLASS_BORDER + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 20;"
        ));

        return card;
    }

    private void updateTotal() {
        totalLabel.setText(String.format("Tổng: %,.0f₫", currentOrder.getTotal()));
    }

    public BorderPane getRoot() {
        return root;
    }
}
