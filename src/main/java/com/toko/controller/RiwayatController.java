package com.toko.controller;

import com.toko.model.TokoModel;
import com.toko.model.exception.DataTidakValidException;
import com.toko.util.Format;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Menyaring transaksi yang tersimpan dan membuka kembali struk. */
public class RiwayatController {
    @FXML private TextField cariNomor;
    @FXML private DatePicker tanggalAwal;
    @FXML private DatePicker tanggalAkhir;
    @FXML private Label pesanFilter;
    @FXML private Button bukaStruk;
    @FXML private TabelPenjualanController tabelController;

    private TokoModel model;

    @FXML
    private void initialize() {
        tanggalAwal.setConverter(Format.pilihanTanggal());
        tanggalAkhir.setConverter(Format.pilihanTanggal());
        bukaStruk.disableProperty().bind(tabelController.pilihan().isNull());
        pesanFilter.visibleProperty().bind(pesanFilter.textProperty().isNotEmpty());
        pesanFilter.managedProperty().bind(pesanFilter.visibleProperty());
    }

    public void setModel(TokoModel model) {
        this.model = model;
        cariNomor.textProperty().addListener((obs, lama, baru) -> muatUlang());
        tanggalAwal.valueProperty().addListener((obs, lama, baru) -> muatUlang());
        tanggalAkhir.valueProperty().addListener((obs, lama, baru) -> muatUlang());
        muatUlang();
    }

    public void muatUlang() {
        try {
            tabelController.tampilkan(model.cariPenjualan(
                    cariNomor.getText(), tanggalAwal.getValue(), tanggalAkhir.getValue()));
            pesanFilter.setText("");
        } catch (DataTidakValidException exception) {
            tabelController.tampilkan(List.of());
            pesanFilter.setText(exception.getMessage());
        }
    }

    @FXML
    private void hapusFilter() {
        cariNomor.clear();
        tanggalAwal.setValue(null);
        tanggalAkhir.setValue(null);
    }

    @FXML
    private void bukaStruk() {
        tabelController.bukaPilihan();
    }
}
