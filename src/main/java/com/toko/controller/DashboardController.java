package com.toko.controller;

import com.toko.model.Produk;
import com.toko.model.TokoModel;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/** Menghubungkan model aplikasi dengan controller pada tab dashboard. */
public class DashboardController {
    @FXML private TabPane navigasi;
    @FXML private Tab tabRingkasan;
    @FXML private Tab tabKatalog;
    @FXML private Tab tabPos;
    @FXML private Tab tabLaporan;
    @FXML private RingkasanController ringkasanController;
    @FXML private KatalogController katalogController;
    @FXML private StokController stokController;
    @FXML private PosController posController;
    @FXML private ReferensiController referensiController;
    @FXML private RiwayatController riwayatController;
    @FXML private LaporanController laporanController;

    public void setModel(TokoModel model, Consumer<Produk> bukaForm) {
        katalogController.setModel(model, bukaForm, this::muatUlangData);
        stokController.setModel(model, this::muatUlangData);
        posController.setModel(model, this::muatUlangData);
        referensiController.setModel(model, this::muatUlangData);
        riwayatController.setModel(model);
        laporanController.setModel(model);
        ringkasanController.setModel(model,
                () -> navigasi.getSelectionModel().select(tabKatalog),
                () -> navigasi.getSelectionModel().select(tabPos),
                () -> navigasi.getSelectionModel().select(tabLaporan));
        navigasi.getSelectionModel().selectedItemProperty().addListener((obs, lama, terpilih) -> {
            if (terpilih == tabRingkasan) {
                ringkasanController.muatUlang();
            }
        });
    }

    public void muatUlangData() {
        katalogController.muatUlangKategori();
        katalogController.muatUlang();
        stokController.muatUlang();
        posController.muatUlang();
        riwayatController.muatUlang();
        laporanController.muatUlang();
        ringkasanController.muatUlang();
    }
}
