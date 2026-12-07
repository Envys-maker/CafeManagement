package com.cafe.ui;

import com.cafe.MainApp;
import com.cafe.model.Transaction;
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

import java.time.format.DateTimeFormatter;

public class TransactionView {

    private final MainApp app;
    private final BorderPane root;
    private final DataStore store = DataStore.getInstance();

    public TransactionView(MainApp app) {
        this.app = app;
        this.root = new BorderPane();
        root.setBackground(UIHelper.createSoftBackground());
        root.setPadding(new Insets(25, 35, 25, 35));
        buildUI();
    }

    private void buildUI() {
        HBox top = new HBox(15);
        top.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = UIHelper.createSecondaryButton("← Lobby");
        backBtn.setOnAction(e -> app.showLobby());
        Label title = UIHelper.createTitle("Lịch sử Giao dịch");
        Region spacer = UIHelper.createSpacer();

        Label totalToday = new Label(String.format("Doanh thu hôm nay: %,.0f₫", store.getTodayRevenue()));
        totalToday.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));
        totalToday.setTextFill(Color.web(UIHelper.EMERALD_DARK));

        top.getChildren().addAll(backBtn, title, spacer, totalToday);
        root.setTop(top);

        VBox center = new VBox(15);
        center.setPadding(new Insets(25, 0, 0, 0));

        ObservableList<Transaction> list = FXCollections.observableArrayList(store.getAllTransactions());
        // Sort newest first
        list.sort((a, b) -> b.getPaidAt().compareTo(a.getPaidAt()));

        TableView<Transaction> table = new TableView<>(list);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: transparent;");

        TableColumn<Transaction, String> colId = new TableColumn<>("Mã GD");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(120);

        TableColumn<Transaction, String> colOrder = new TableColumn<>("Mã đơn");
        colOrder.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getOrder().getId()));
        colOrder.setPrefWidth(120);

        TableColumn<Transaction, String> colTime = new TableColumn<>("Thời gian");
        colTime.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getPaidAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        colTime.setPrefWidth(150);

        TableColumn<Transaction, Double> colAmount = new TableColumn<>("Số tiền");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setPrefWidth(130);
        colAmount.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : String.format("%,.0f₫", amount));
                if (!empty) {
                    setTextFill(Color.web(UIHelper.EMERALD_DARK));
                    setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
                }
            }
        });

        TableColumn<Transaction, String> colMethod = new TableColumn<>("Phương thức");
        colMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colMethod.setPrefWidth(120);

        TableColumn<Transaction, String> colCustomer = new TableColumn<>("Khách hàng");
        colCustomer.setCellValueFactory(c -> {
            String name = c.getValue().getOrder().getCustomerName();
            return new javafx.beans.property.SimpleStringProperty(name == null || name.isEmpty() ? "—" : name);
        });

        table.getColumns().addAll(colId, colOrder, colTime, colAmount, colMethod, colCustomer);

        VBox tableCard = UIHelper.createGlassCard();
        tableCard.getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        if (list.isEmpty()) {
            Label empty = new Label("Chưa có giao dịch nào.\nHãy tạo đơn hàng và thanh toán trước.");
            empty.setFont(UIHelper.BODY_FONT);
            empty.setTextFill(Color.web(UIHelper.TEXT_GRAY));
            empty.setAlignment(Pos.CENTER);
            tableCard.getChildren().setAll(empty);
        }

        center.getChildren().add(tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        root.setCenter(center);
    }

    public BorderPane getRoot() {
        return root;
    }
}
