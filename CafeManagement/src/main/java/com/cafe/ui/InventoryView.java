package com.cafe.ui;

import com.cafe.MainApp;
import com.cafe.model.Product;
import com.cafe.service.DataStore;
import com.cafe.util.UIHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class InventoryView {

    private final MainApp app;
    private final BorderPane root;
    private final DataStore store = DataStore.getInstance();
    private final ObservableList<Product> productList;

    public InventoryView(MainApp app) {
        this.app = app;
        this.root = new BorderPane();
        this.productList = FXCollections.observableArrayList(store.getAllProducts());
        root.setBackground(UIHelper.createSoftBackground());
        root.setPadding(new Insets(25, 35, 25, 35));
        buildUI();
    }

    private void buildUI() {
        HBox top = new HBox(15);
        top.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = UIHelper.createSecondaryButton("← Lobby");
        backBtn.setOnAction(e -> app.showLobby());
        Label title = UIHelper.createTitle("Quản lý Kho");
        Region spacer = UIHelper.createSpacer();

        long lowStock = productList.stream().filter(p -> p.getStock() <= 10).count();
        Label warning = new Label(lowStock > 0 ? "⚠ " + lowStock + " món sắp hết hàng" : "✓ Kho ổn định");
        warning.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        warning.setTextFill(Color.web(lowStock > 0 ? "#DC2626" : UIHelper.EMERALD_DARK));

        top.getChildren().addAll(backBtn, title, spacer, warning);
        root.setTop(top);

        VBox center = new VBox(15);
        center.setPadding(new Insets(25, 0, 0, 0));

        TableView<Product> table = new TableView<>(productList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: transparent;");

        TableColumn<Product, String> colName = new TableColumn<>("Tên món");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, String> colCat = new TableColumn<>("Loại");
        colCat.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCat.setPrefWidth(100);

        TableColumn<Product, Integer> colStock = new TableColumn<>("Tồn kho");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colStock.setPrefWidth(100);
        colStock.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Integer stock, boolean empty) {
                super.updateItem(stock, empty);
                if (empty || stock == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.valueOf(stock));
                    if (stock <= 5) {
                        setTextFill(Color.web("#DC2626"));
                        setFont(Font.font("System", FontWeight.BOLD, 13));
                    } else if (stock <= 15) {
                        setTextFill(Color.web("#D97706"));
                    } else {
                        setTextFill(Color.web(UIHelper.EMERALD_DARK));
                    }
                }
            }
        });

        TableColumn<Product, Void> colAction = new TableColumn<>("Cập nhật tồn");
        colAction.setPrefWidth(160);
        colAction.setCellFactory(tc -> new TableCell<>() {
            private final Button btn = UIHelper.createSecondaryButton("Nhập / Điều chỉnh");
            {
                btn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    TextInputDialog dialog = new TextInputDialog(String.valueOf(p.getStock()));
                    dialog.setTitle("Cập nhật tồn kho");
                    dialog.setHeaderText(p.getName());
                    dialog.setContentText("Số lượng mới:");
                    dialog.showAndWait().ifPresent(val -> {
                        try {
                            int newStock = Integer.parseInt(val);
                            p.setStock(newStock);
                            store.updateProduct(p);
                            productList.setAll(store.getAllProducts());
                        } catch (NumberFormatException ex) {
                            new Alert(Alert.AlertType.ERROR, "Số không hợp lệ").showAndWait();
                        }
                    });
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(colName, colCat, colStock, colAction);

        VBox tableCard = UIHelper.createGlassCard();
        tableCard.getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        center.getChildren().add(tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        root.setCenter(center);
    }

    public BorderPane getRoot() {
        return root;
    }
}
