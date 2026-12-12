package com.toko;

import com.toko.controller.DashboardController;
import com.toko.controller.FormProdukController;
import com.toko.controller.LoginController;
import com.toko.model.AkunOperator;
import com.toko.model.Kategori;
import com.toko.model.Pemasok;
import com.toko.model.Produk;
import com.toko.model.TokoModel;
import java.io.IOException;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/** Membuka login, dashboard, dan form produk pada Stage yang sama. */
public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/toko/view/LoginView.fxml"));
        Scene login = new Scene(loader.load(), 1100, 720);
        LoginController controller = loader.getController();
        controller.setAkun(new AkunOperator("operator", "toko-demo"), () -> bukaDashboard(stage));

        stage.setTitle("Sistem Informasi Toko Komputer");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(login);
        stage.show();
    }

    private void bukaDashboard(Stage stage) {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/toko/view/DashboardView.fxml"));
        Scene dashboard;
        try {
            dashboard = new Scene(loader.load(), stage.getScene().getWidth(), stage.getScene().getHeight());
        } catch (IOException exception) {
            tampilkanKesalahan(stage, "Dashboard gagal dibuka.");
            return;
        }

        TokoModel model = new TokoModel(
                List.of(new Kategori("komponen", "Komponen PC"),
                        new Kategori("periferal", "Periferal"),
                        new Kategori("penyimpanan", "Penyimpanan")),
                List.of(new Pemasok("pemasok-1", "Pemasok Demo A"),
                        new Pemasok("pemasok-2", "Pemasok Demo B")));
        try {
            model.muatDariFile();
        } catch (IOException exception) {
            tampilkanKesalahan(stage,
                    "Data toko gagal dibaca. Periksa data/toko-komputer.dat sebelum mencoba masuk lagi.");
            return;
        }

        DashboardController controller = loader.getController();
        Runnable kembali = () -> {
            controller.muatUlangData();
            stage.setScene(dashboard);
        };
        controller.setModel(model, produk -> bukaForm(stage, model, produk, kembali));

        stage.setScene(dashboard);
    }

    private void bukaForm(Stage stage, TokoModel model, Produk produk, Runnable kembali) {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/toko/view/FormProdukView.fxml"));
        try {
            Scene form = new Scene(loader.load(), stage.getScene().getWidth(), stage.getScene().getHeight());
            FormProdukController controller = loader.getController();
            controller.setModel(model, produk, kembali);
            stage.setScene(form);
        } catch (IOException exception) {
            tampilkanKesalahan(stage, "Form produk gagal dibuka.");
        }
    }

    private void tampilkanKesalahan(Stage stage, String teks) {
        Alert pesan = new Alert(Alert.AlertType.ERROR, teks);
        pesan.initOwner(stage);
        pesan.showAndWait();
    }
}
