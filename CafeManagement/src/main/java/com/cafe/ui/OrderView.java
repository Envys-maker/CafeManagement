package com.cafe.ui;

import com.cafe.MainApp;
import com.cafe.model.Order;
import com.cafe.model.OrderItem;
import com.cafe.model.Product;
import com.cafe.model.Transaction;
import com.cafe.service.DataStore;
import com.cafe.service.OrderService;
import com.cafe.util.ProductImageStore;
import com.cafe.util.UIHelper;

import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class OrderView {

    private static final Logger LOGGER = Logger.getLogger(OrderView.class.getName());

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
        root.setStyle("-fx-background-color: #F3F7F4;");
        buildUI();
    }

    private void buildUI() {
        HBox top = new HBox(18);
        top.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = UIHelper.createSecondaryButton("← Lobby");
        backBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-border-color: rgba(255,255,255,0.65);" +
                "-fx-border-width: 1;" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 9 18;" +
                "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> app.showLobby());
        Label title = UIHelper.createTitle("Đặt hàng");
        title.setTextFill(Color.WHITE);
        Region spacer = UIHelper.createSpacer();
        Label orderId = new Label("Mã đơn: " + currentOrder.getId());
        orderId.setFont(UIHelper.BODY_FONT);
        orderId.setTextFill(Color.web("#E2F3E9"));
        top.getChildren().addAll(backBtn, title, spacer, orderId);
        top.setPadding(new Insets(20, 32, 20, 32));
        top.setStyle("-fx-background-color: #006241;");
        root.setTop(top);

        HBox content = new HBox(24);
        content.setPadding(new Insets(24, 32, 28, 32));

        VBox left = new VBox(14);
        left.setPrefWidth(600);

        Label prodTitle = UIHelper.createHeader("Chọn món");
        prodTitle.setTextFill(Color.BLACK);
        prodTitle.setStyle("-fx-text-fill: #000000;");
        Label prodSubtitle = new Label("Thưởng thức món yêu thích của bạn");
        prodSubtitle.setFont(UIHelper.SMALL_FONT);
        prodSubtitle.setTextFill(Color.BLACK);
        prodSubtitle.setStyle("-fx-text-fill: #000000;");
        FlowPane productGrid = new FlowPane(12, 12);
        productGrid.setPrefWrapLength(620);

        for (Product p : store.getAvailableProducts()) {
            productGrid.getChildren().add(createProductCard(p));
        }

        ScrollPane scroll = new ScrollPane(productGrid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        left.getChildren().addAll(prodTitle, prodSubtitle, scroll);

        // Cart
        VBox right = UIHelper.createGlassCard();
        right.setPrefWidth(360);
        right.setMinWidth(330);
        right.setSpacing(14);
        right.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: #E5ECE7;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 20;"
        );

        Label cartTitle = UIHelper.createHeader("Giỏ hàng");
        cartList = new ListView<>(cartItems);
        cartList.setPrefHeight(260);
        cartList.setStyle(
                "-fx-background-color: #F8FAF8;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: transparent;"
        );
        cartList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(OrderItem item, boolean empty) {
                super.updateItem(item, empty);
                setStyle("-fx-background-color: transparent; -fx-padding: 8 10;");
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    Label name = new Label(item.getProduct().getName() + " x" + item.getQuantity());
                    name.setFont(UIHelper.BODY_FONT);
                    name.setTextFill(Color.web(UIHelper.TEXT_DARK));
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

        TextField customerField = new TextField();
        customerField.setPromptText("Tên khách (tuỳ chọn)");
        styleOrderInput(customerField);
        TextField tableField = new TextField();
        tableField.setPromptText("Số bàn (để trống nếu mang về)");
        styleOrderInput(tableField);

        ComboBox<String> paymentBox = new ComboBox<>(FXCollections.observableArrayList("Tiền mặt", "Thẻ", "MoMo", "Chuyển khoản"));
        paymentBox.getSelectionModel().selectFirst();
        paymentBox.setMaxWidth(Double.MAX_VALUE);
        paymentBox.setStyle(
                "-fx-background-color: #F8FAF8;" +
                "-fx-border-color: #DCE5DF;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;"
        );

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
        VBox card = new VBox(9);
        card.setPadding(new Insets(15));
        card.setPrefSize(190, 230);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setCursor(javafx.scene.Cursor.HAND);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: #E4ECE6;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 18;"
        );

        StackPane image = createProductImage(p);
        Label category = new Label(p.getCategory() == null ? "MÓN" : p.getCategory().toUpperCase());
        category.setFont(Font.font("System", FontWeight.SEMI_BOLD, 10));
        category.setTextFill(Color.BLACK);
        category.setStyle(
                "-fx-background-color: #E8F4EC;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 4 8;" +
                "-fx-text-fill: #000000;"
        );
        Label name = new Label(p.getName());
        name.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        name.setTextFill(Color.BLACK);
        name.setStyle("-fx-text-fill: #000000;");
        name.setWrapText(true);
        name.setMaxWidth(160);
        VBox.setVgrow(name, Priority.ALWAYS);

        Label price = new Label(String.format("%,.0f₫", p.getPrice()));
        price.setTextFill(Color.BLACK);
        price.setStyle("-fx-text-fill: #000000;");
        price.setFont(Font.font("System", FontWeight.BOLD, 14));

        Label stock = new Label("Còn: " + p.getStock());
        stock.setFont(UIHelper.SMALL_FONT);
        stock.setTextFill(Color.BLACK);
        stock.setStyle("-fx-text-fill: #000000;");

        HBox details = new HBox(8, price, stock);
        details.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().addAll(image, category, name, details);

        card.setOnMouseClicked(e -> {
            TextInputDialog qtyDialog = new TextInputDialog("1");
            qtyDialog.setTitle("Số lượng");
            qtyDialog.setHeaderText(p.getName());
            qtyDialog.setContentText("Nhập số lượng:");
            qtyDialog.getDialogPane().setGraphic(createQuantityDialogImage(p));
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
                "-fx-background-color: #F1F8F3;" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: #78B892;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: #E4ECE6;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 18;"
        ));

        return card;
    }

    private StackPane createQuantityDialogImage(Product product) {
        StackPane imageContainer = new StackPane();
        imageContainer.setPrefSize(64, 64);
        imageContainer.setMinSize(64, 64);
        imageContainer.setMaxSize(64, 64);

        if (product.getImagePath() != null && !product.getImagePath().isBlank()) {
            File imageFile = new File(product.getImagePath());
            if (imageFile.isFile()) {
                try {
                    ImageView imageView = new ImageView(
                            ProductImageStore.loadImage(imageFile, 64, 64));
                    imageView.setFitWidth(64);
                    imageView.setFitHeight(64);
                    imageView.setPreserveRatio(true);
                    imageContainer.getChildren().add(imageView);
                    return imageContainer;
                } catch (IOException ex) {
                    LOGGER.warning("Could not load product image for "
                            + product.getName() + ": " + ex.getMessage());
                }
            }
        }

        Label placeholder = new Label("☕");
        placeholder.setFont(Font.font("System", 30));
        placeholder.setTextFill(Color.web("#08734D"));
        imageContainer.getChildren().add(placeholder);
        return imageContainer;
    }

    private StackPane createProductImage(Product product) {
        StackPane imageContainer = new StackPane();
        imageContainer.setPrefSize(160, 82);
        imageContainer.setMinSize(160, 82);
        imageContainer.setMaxSize(160, 82);
        imageContainer.setStyle(
                "-fx-background-color: #F1F8F3;" +
                "-fx-background-radius: 12;"
        );

        if (product.getImagePath() != null && !product.getImagePath().isBlank()) {
            File imageFile = new File(product.getImagePath());
            if (imageFile.isFile()) {
                try {
                    ImageView imageView = new ImageView(
                            ProductImageStore.loadImage(imageFile, 160, 82));
                    imageView.setFitWidth(160);
                    imageView.setFitHeight(82);
                    imageView.setPreserveRatio(true);
                    imageContainer.getChildren().add(imageView);
                    return imageContainer;
                } catch (IOException ex) {
                    LOGGER.warning("Could not load product image for "
                            + product.getName() + ": " + ex.getMessage());
                }
            }
        }

        Label placeholder = new Label("☕");
        placeholder.setFont(Font.font("System", 30));
        placeholder.setTextFill(Color.web("#08734D"));
        imageContainer.getChildren().add(placeholder);
        return imageContainer;
    }

    private void styleOrderInput(TextField field) {
        field.setStyle(
                "-fx-background-color: #F8FAF8;" +
                "-fx-border-color: #DCE5DF;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10 12;" +
                "-fx-text-fill: " + UIHelper.TEXT_DARK + ";" +
                "-fx-prompt-text-fill: #87938B;"
        );
    }

    private void updateTotal() {
        totalLabel.setText(String.format("Tổng: %,.0f₫", currentOrder.getTotal()));
    }

    public BorderPane getRoot() {
        return root;
    }
}
