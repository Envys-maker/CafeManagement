package com.cafe.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Helper tạo UI theo phong cách iOS + Liquid Glass
 */
public class UIHelper {

    // Màu sắc chính
    public static final String EMERALD = "#50C878";
    public static final String EMERALD_DARK = "#3A9B5C";
    public static final String EMERALD_LIGHT = "#A8E6C1";
    public static final String WHITE = "#FFFFFF";
    public static final String BG_SOFT = "#F7FAF8";
    public static final String TEXT_DARK = "#1A1A1A";
    public static final String TEXT_GRAY = "#6B7280";
    public static final String GLASS_BG = "rgba(255, 255, 255, 0.72)";
    public static final String GLASS_BORDER = "rgba(255, 255, 255, 0.55)";

    public static final Font TITLE_FONT = Font.font("System", FontWeight.BOLD, 28);
    public static final Font HEADER_FONT = Font.font("System", FontWeight.SEMI_BOLD, 20);
    public static final Font BODY_FONT = Font.font("System", 15);
    public static final Font SMALL_FONT = Font.font("System", 13);

    /**
     * Tạo card kiểu Liquid Glass
     */
    public static VBox createGlassCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: " + GLASS_BG + ";" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: " + GLASS_BORDER + ";" +
            "-fx-border-width: 1.2;" +
            "-fx-border-radius: 20;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.08));
        shadow.setRadius(18);
        shadow.setOffsetY(6);
        card.setEffect(shadow);

        return card;
    }

    /**
     * Nút chính màu Emerald
     */
    public static Button createPrimaryButton(String text) {
        return createPrimaryButton(text, WHITE);
    }

    public static Button createPrimaryButton(String text, String textColor) {
        Button btn = new Button(text);
        btn.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        btn.setStyle(
            "-fx-background-color: " + EMERALD + ";" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 10 22 10 22;" +
            "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: " + EMERALD_DARK + ";" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 10 22 10 22;" +
            "-fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: " + EMERALD + ";" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 10 22 10 22;" +
            "-fx-cursor: hand;"
        ));
        return btn;
    }

    /**
     * Nút phụ (outline)
     */
    public static Button createSecondaryButton(String text) {
        Button btn = new Button(text);
        btn.setFont(Font.font("System", FontWeight.MEDIUM, 14));
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: " + EMERALD + ";" +
            "-fx-border-color: " + EMERALD + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-background-radius: 12;" +
            "-fx-border-radius: 12;" +
            "-fx-padding: 9 20 9 20;" +
            "-fx-cursor: hand;"
        );
        return btn;
    }

    /**
     * Nút module trên Lobby (icon + title)
     */
    public static VBox createModuleCard(String emoji, String title, String subtitle, Runnable onClick) {
        VBox card = createGlassCard();
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(180, 160);
        card.setMaxSize(180, 160);
        card.setSpacing(8);
        card.setCursor(javafx.scene.Cursor.HAND);

        Label icon = new Label(emoji);
        icon.setFont(Font.font(36));

        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 15));
        titleLbl.setTextFill(Color.web(TEXT_DARK));

        Label subLbl = new Label(subtitle);
        subLbl.setFont(SMALL_FONT);
        subLbl.setTextFill(Color.web(TEXT_GRAY));

        card.getChildren().addAll(icon, titleLbl, subLbl);

        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: rgba(80, 200, 120, 0.18);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + EMERALD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;"
            );
        });
        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-background-color: " + GLASS_BG + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + GLASS_BORDER + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 20;"
            );
        });

        card.setOnMouseClicked(e -> onClick.run());
        return card;
    }

    public static Label createTitle(String text) {
        Label lbl = new Label(text);
        lbl.setFont(TITLE_FONT);
        lbl.setTextFill(Color.web(TEXT_DARK));
        return lbl;
    }

    public static Label createHeader(String text) {
        Label lbl = new Label(text);
        lbl.setFont(HEADER_FONT);
        lbl.setTextFill(Color.web(TEXT_DARK));
        return lbl;
    }

    public static Region createSpacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static Background createSoftBackground() {
        // Gradient nhẹ từ trắng sang xanh rất nhạt
        Stop[] stops = new Stop[]{
            new Stop(0, Color.web("#FFFFFF")),
            new Stop(1, Color.web("#F0F9F4"))
        };
        LinearGradient gradient = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, stops);
        return new Background(new BackgroundFill(gradient, null, null));
    }
}
