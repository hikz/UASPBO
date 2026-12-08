package com.toko;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Entry point JavaFX. Inisialisasi model dan dependency injection akan ditambahkan nanti. */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/toko/view/DashboardView.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 720);
        stage.setTitle("Sistem Informasi Toko Komputer");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
