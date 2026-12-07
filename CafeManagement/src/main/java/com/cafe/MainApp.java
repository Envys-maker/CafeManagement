package com.cafe;

import com.cafe.ui.LobbyView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("Café Management • Liquid Glass");
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(720);

        showLobby();

        primaryStage.show();
    }

    public void showLobby() {
        LobbyView lobby = new LobbyView(this);
        Scene scene = new Scene(lobby.getRoot(), 1200, 780);
        scene.getStylesheets().add(getClass().getResource("/styles.css") != null
                ? getClass().getResource("/styles.css").toExternalForm()
                : "");
        primaryStage.setScene(scene);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
