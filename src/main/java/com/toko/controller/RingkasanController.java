package com.toko.controller;

import com.toko.model.LaporanPenjualan;
import com.toko.model.TokoModel;
import com.toko.util.Format;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Menampilkan keadaan toko dan transaksi terakhir. */
public class RingkasanController {
    @FXML private Label nilaiPenjualan;
    @FXML private Label nilaiProduk;
    @FXML private Label nilaiStokMenipis;
    @FXML private Button bukaKatalog;
    @FXML private Button bukaPos;
    @FXML private Button bukaLaporan;
    @FXML private Button bukaStruk;
    @FXML private TabelPenjualanController tabelController;

    private TokoModel model;

    @FXML
    private void initialize() {
        bukaStruk.disableProperty().bind(tabelController.pilihan().isNull());
    }

    public void setModel(TokoModel model, Runnable katalog, Runnable pos, Runnable laporan) {
        this.model = model;
        bukaKatalog.setOnAction(event -> katalog.run());
        bukaPos.setOnAction(event -> pos.run());
        bukaLaporan.setOnAction(event -> laporan.run());
        muatUlang();
    }

    public void muatUlang() {
        LaporanPenjualan hariIni = model.ringkasanPenjualanHari(LocalDate.now());
        nilaiPenjualan.setText(Format.rupiah(hariIni.pendapatan()));
        nilaiProduk.setText(Format.bilangan(model.getDaftarProduk().size()));
        nilaiStokMenipis.setText(Format.bilangan(model.getProdukStokMenipis().size()));
        tabelController.tampilkan(model.transaksiTerbaru(5));
    }

    @FXML
    private void bukaStruk() {
        tabelController.bukaPilihan();
    }
}
