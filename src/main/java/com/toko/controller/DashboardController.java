package com.toko.controller;

import com.toko.model.Produk;
import com.toko.model.TokoModel;
import java.util.function.Consumer;
import javafx.fxml.FXML;

/** Menghubungkan model aplikasi dengan controller pada tab dashboard. */
public class DashboardController {
    @FXML private KatalogController katalogController;

    public void setModel(TokoModel model, Consumer<Produk> bukaForm) {
        katalogController.setModel(model, bukaForm);
    }

    public void muatUlangKatalog() {
        katalogController.muatUlang();
    }
}
