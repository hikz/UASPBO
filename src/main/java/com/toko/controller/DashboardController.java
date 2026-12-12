package com.toko.controller;

import com.toko.model.Produk;
import com.toko.model.TokoModel;
import java.util.function.Consumer;
import javafx.fxml.FXML;

/** Menghubungkan model aplikasi dengan controller pada tab dashboard. */
public class DashboardController {
    @FXML private KatalogController katalogController;
    @FXML private StokController stokController;
    @FXML private PosController posController;
    @FXML private ReferensiController referensiController;

    public void setModel(TokoModel model, Consumer<Produk> bukaForm) {
        katalogController.setModel(model, bukaForm, this::muatUlangData);
        stokController.setModel(model, this::muatUlangData);
        posController.setModel(model, this::muatUlangData);
        referensiController.setModel(model, this::muatUlangData);
    }

    public void muatUlangData() {
        katalogController.muatUlangKategori();
        katalogController.muatUlang();
        stokController.muatUlang();
        posController.muatUlang();
    }
}
