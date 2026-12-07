package com.cafe.ui;

import com.cafe.MainApp;
import com.cafe.model.Product;
import com.cafe.service.DataStore;
import com.cafe.util.ProductImageStore;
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
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;

public class MenuView {

    private final MainApp app;
    private final BorderPane root;
    private final DataStore store = DataStore.getInstance();
    private final ObservableList<Product> productList;
    private TableView<Product> table;

    public MenuView(MainApp app) {
        this.app = app;
        this.root = new BorderPane();
        this.productList = FXCollections.observableArrayList(store.getAllProducts());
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

        Label title = UIHelper.createTitle("Quản lý Menu");
        Region spacer = UIHelper.createSpacer();

        Button addBtn = UIHelper.createPrimaryButton("+ Thêm món mới");
        addBtn.setOnAction(e -> showProductDialog(null));

        top.getChildren().addAll(backBtn, title, spacer, addBtn);
        root.setTop(top);

        // Table
        VBox center = new VBox(15);
        center.setPadding(new Insets(25, 0, 0, 0));

        table = new TableView<>();
        table.setItems(productList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: transparent; -fx-background-radius: 16;");

        TableColumn<Product, String> colName = new TableColumn<>("Tên món");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(200);

        TableColumn<Product, String> colCat = new TableColumn<>("Loại");
        colCat.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCat.setPrefWidth(100);

        TableColumn<Product, Double> colPrice = new TableColumn<>("Giá");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(120);
        colPrice.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("%,.0f₫", price));
            }
        });

        TableColumn<Product, Integer> colStock = new TableColumn<>("Tồn kho");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colStock.setPrefWidth(90);

        TableColumn<Product, Void> colAction = new TableColumn<>("Thao tác");
        colAction.setPrefWidth(180);
        colAction.setCellFactory(tc -> new TableCell<>() {
            private final Button editBtn = UIHelper.createSecondaryButton("Sửa");
            private final Button delBtn = new Button("Xóa");
            {
                delBtn.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #DC2626; -fx-background-radius: 8; -fx-cursor: hand;");
                editBtn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    showProductDialog(p);
                });
                delBtn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Xóa món \"" + p.getName() + "\"?", ButtonType.YES, ButtonType.NO);
                    confirm.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.YES) {
                            store.deleteProduct(p.getId());
                            refreshTable();
                        }
                    });
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(8, editBtn, delBtn);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        table.getColumns().addAll(colName, colCat, colPrice, colStock, colAction);

        // Glass container for table
        VBox tableCard = UIHelper.createGlassCard();
        tableCard.getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        center.getChildren().add(tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        root.setCenter(center);
    }

    private void showProductDialog(Product existing) {
        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Thêm món mới" : "Sửa món");
        dialog.getDialogPane().setStyle("-fx-background-color: #F7FAF8;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(existing != null ? existing.getName() : "");
        ComboBox<String> catBox = new ComboBox<>(FXCollections.observableArrayList("Coffee", "Tea", "Juice", "Food", "Dessert"));
        if (existing != null) catBox.setValue(existing.getCategory());
        else catBox.getSelectionModel().selectFirst();

        TextField priceField = new TextField(existing != null ? String.valueOf(existing.getPrice()) : "");
        TextField stockField = new TextField(existing != null ? String.valueOf(existing.getStock()) : "50");
        TextArea descArea = new TextArea(existing != null ? existing.getDescription() : "");
        descArea.setPrefRowCount(3);

        File[] selectedImage = new File[1];
        ImageView imagePreview = new ImageView();
        imagePreview.setFitWidth(150);
        imagePreview.setFitHeight(90);
        imagePreview.setPreserveRatio(true);
        Label imageStatus = new Label(existing != null && existing.getImagePath() != null
                ? "Đã có ảnh sản phẩm" : "Chưa chọn ảnh");
        if (existing != null && existing.getImagePath() != null) {
            try {
                imagePreview.setImage(ProductImageStore.loadImage(
                        new File(existing.getImagePath()), 150, 90));
            } catch (IOException ex) {
                imageStatus.setText("Không thể tải ảnh hiện tại");
            }
        }

        Button chooseImageBtn = new Button("Chọn ảnh...");
        chooseImageBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Chọn ảnh sản phẩm");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                    "Hình ảnh", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
            File file = chooser.showOpenDialog(app.getPrimaryStage());
            if (file != null) {
                try {
                    imagePreview.setImage(ProductImageStore.loadImage(file, 150, 90));
                    imageStatus.setText(file.getName());
                    selectedImage[0] = file;
                } catch (IOException ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
                }
            }
        });
        VBox imageControls = new VBox(8, imageStatus, chooseImageBtn);
        HBox imagePicker = new HBox(12, imagePreview, imageControls);
        imagePicker.setAlignment(Pos.CENTER_LEFT);

        grid.add(new Label("Tên món:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Loại:"), 0, 1);
        grid.add(catBox, 1, 1);
        grid.add(new Label("Giá (₫):"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Tồn kho:"), 0, 3);
        grid.add(stockField, 1, 3);
        grid.add(new Label("Mô tả:"), 0, 4);
        grid.add(descArea, 1, 4);
        grid.add(new Label("Hình ảnh:"), 0, 5);
        grid.add(imagePicker, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    Product p = existing != null ? existing : new Product();
                    p.setName(nameField.getText().trim());
                    p.setCategory(catBox.getValue());
                    p.setPrice(Double.parseDouble(priceField.getText().trim()));
                    p.setStock(Integer.parseInt(stockField.getText().trim()));
                    p.setDescription(descArea.getText().trim());
                    return p;
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Dữ liệu không hợp lệ!").showAndWait();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(p -> {
            try {
                if (selectedImage[0] != null) {
                    ProductImageStore.saveImage(p, selectedImage[0]);
                } else {
                    ProductImageStore.rememberImage(p);
                }
                if (existing == null) {
                    store.addProduct(p);
                } else {
                    store.updateProduct(p);
                }
                refreshTable();
            } catch (IOException ex) {
                new Alert(Alert.AlertType.ERROR,
                        "Không thể lưu ảnh sản phẩm: " + ex.getMessage()).showAndWait();
            }
        });
    }

    private void refreshTable() {
        productList.setAll(store.getAllProducts());
    }

    public BorderPane getRoot() {
        return root;
    }
}
