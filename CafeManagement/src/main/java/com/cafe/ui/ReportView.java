package com.cafe.ui;

import com.cafe.MainApp;
import com.cafe.model.OrderItem;
import com.cafe.model.Transaction;
import com.cafe.service.DataStore;
import com.cafe.util.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.*;
import java.util.stream.Collectors;

public class ReportView {

    private final MainApp app;
    private final BorderPane root;
    private final DataStore store = DataStore.getInstance();

    public ReportView(MainApp app) {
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
        Label title = UIHelper.createTitle("Báo cáo & Thống kê");
        top.getChildren().addAll(backBtn, title);
        root.setTop(top);

        VBox center = new VBox(22);
        center.setPadding(new Insets(25, 0, 0, 0));
        center.setAlignment(Pos.TOP_CENTER);

        // Summary cards
        HBox summary = new HBox(20);
        summary.setAlignment(Pos.CENTER);

        double totalRevenue = store.getAllTransactions().stream().mapToDouble(Transaction::getAmount).sum();
        int totalOrders = store.getAllTransactions().size();

        summary.getChildren().addAll(
                createBigStat("Tổng doanh thu", String.format("%,.0f₫", totalRevenue), "💰"),
                createBigStat("Tổng đơn đã TT", String.valueOf(totalOrders), "🧾"),
                createBigStat("Doanh thu hôm nay", String.format("%,.0f₫", store.getTodayRevenue()), "📅")
        );

        // Top products
        VBox topProductsCard = UIHelper.createGlassCard();
        topProductsCard.setPrefWidth(700);
        topProductsCard.setSpacing(12);

        Label topTitle = UIHelper.createHeader("Top món bán chạy");
        topProductsCard.getChildren().add(topTitle);
        topProductsCard.getChildren().add(new Separator());

        Map<String, Integer> soldCount = new HashMap<>();
        Map<String, Double> soldRevenue = new HashMap<>();

        for (Transaction t : store.getAllTransactions()) {
            for (OrderItem item : t.getOrder().getItems()) {
                String name = item.getProduct().getName();
                soldCount.merge(name, item.getQuantity(), Integer::sum);
                soldRevenue.merge(name, item.getSubtotal(), Double::sum);
            }
        }

        List<Map.Entry<String, Integer>> sorted = soldCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(8)
                .collect(Collectors.toList());

        if (sorted.isEmpty()) {
            Label empty = new Label("Chưa có dữ liệu bán hàng.");
            empty.setTextFill(Color.web(UIHelper.TEXT_GRAY));
            topProductsCard.getChildren().add(empty);
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> e : sorted) {
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);

                Label rankLbl = new Label("#" + rank++);
                rankLbl.setFont(Font.font("System", FontWeight.BOLD, 14));
                rankLbl.setTextFill(Color.web(UIHelper.EMERALD));
                rankLbl.setPrefWidth(35);

                Label nameLbl = new Label(e.getKey());
                nameLbl.setFont(UIHelper.BODY_FONT);
                nameLbl.setPrefWidth(250);

                Label qtyLbl = new Label(e.getValue() + " ly/phần");
                qtyLbl.setFont(UIHelper.BODY_FONT);
                qtyLbl.setTextFill(Color.web(UIHelper.TEXT_GRAY));
                qtyLbl.setPrefWidth(100);

                Label revLbl = new Label(String.format("%,.0f₫", soldRevenue.getOrDefault(e.getKey(), 0.0)));
                revLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
                revLbl.setTextFill(Color.web(UIHelper.EMERALD_DARK));

                row.getChildren().addAll(rankLbl, nameLbl, qtyLbl, revLbl);
                topProductsCard.getChildren().add(row);
            }
        }

        center.getChildren().addAll(summary, topProductsCard);
        root.setCenter(center);
    }

    private VBox createBigStat(String title, String value, String emoji) {
        VBox card = UIHelper.createGlassCard();
        card.setPrefWidth(220);
        card.setAlignment(Pos.CENTER);
        card.setSpacing(8);

        Label icon = new Label(emoji);
        icon.setFont(Font.font(28));

        Label titleLbl = new Label(title);
        titleLbl.setFont(UIHelper.SMALL_FONT);
        titleLbl.setTextFill(Color.web(UIHelper.TEXT_GRAY));

        Label valueLbl = new Label(value);
        valueLbl.setFont(Font.font("System", FontWeight.BOLD, 22));
        valueLbl.setTextFill(Color.web(UIHelper.EMERALD_DARK));

        card.getChildren().addAll(icon, titleLbl, valueLbl);
        return card;
    }

    public BorderPane getRoot() {
        return root;
    }
}
