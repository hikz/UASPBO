package com.toko.controller;

import com.toko.model.LaporanPenjualan;
import com.toko.model.Produk;
import com.toko.model.TokoModel;
import com.toko.model.exception.DataTidakValidException;
import com.toko.util.Format;
import java.time.LocalDate;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Menampilkan laporan penjualan per periode dan stok rendah saat ini. */
public class LaporanController {
    @FXML private DatePicker tanggalAwal;
    @FXML private DatePicker tanggalAkhir;
    @FXML private Label pesanPeriode;
    @FXML private Label periodeTerpilih;
    @FXML private Label jumlahTransaksi;
    @FXML private Label totalPendapatan;
    @FXML private Label unitTerjual;
    @FXML private TableView<Produk> stokMenipis;
    @FXML private TableColumn<Produk, String> sku;
    @FXML private TableColumn<Produk, String> nama;
    @FXML private TableColumn<Produk, Number> stok;
    @FXML private TableColumn<Produk, Number> minimum;

    private TokoModel model;
    private LocalDate awalLaporan;
    private LocalDate akhirLaporan;

    @FXML
    private void initialize() {
        tanggalAwal.setConverter(Format.pilihanTanggal());
        tanggalAkhir.setConverter(Format.pilihanTanggal());
        sku.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getSku()));
        nama.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getNama()));
        stok.setCellValueFactory(baris -> new ReadOnlyIntegerWrapper(baris.getValue().getStok()));
        minimum.setCellValueFactory(baris -> new ReadOnlyIntegerWrapper(baris.getValue().getStokMinimum()));
        stokMenipis.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        stokMenipis.setPlaceholder(new Label("Semua produk aktif memiliki stok di atas batas minimum."));
        pesanPeriode.visibleProperty().bind(pesanPeriode.textProperty().isNotEmpty());
        pesanPeriode.managedProperty().bind(pesanPeriode.visibleProperty());
    }

    public void setModel(TokoModel model) {
        this.model = model;
        LocalDate hariIni = LocalDate.now();
        tanggalAwal.setValue(hariIni.withDayOfMonth(1));
        tanggalAkhir.setValue(hariIni);
        terapkanPeriode();
        muatUlangStok();
    }

    public void muatUlang() {
        try {
            tampilkanPenjualan(model.buatLaporanPenjualan(awalLaporan, akhirLaporan));
        } catch (DataTidakValidException exception) {
            pesanPeriode.setText(exception.getMessage());
        }
        muatUlangStok();
    }

    @FXML
    private void terapkanPeriode() {
        LocalDate awal = tanggalAwal.getValue();
        LocalDate akhir = tanggalAkhir.getValue();
        try {
            LaporanPenjualan laporan = model.buatLaporanPenjualan(awal, akhir);
            awalLaporan = awal;
            akhirLaporan = akhir;
            periodeTerpilih.setText(Format.tanggal(awal) + " – " + Format.tanggal(akhir));
            tampilkanPenjualan(laporan);
            pesanPeriode.setText("");
        } catch (DataTidakValidException exception) {
            pesanPeriode.setText(exception.getMessage());
        }
    }

    private void tampilkanPenjualan(LaporanPenjualan penjualan) {
        jumlahTransaksi.setText(Format.bilangan(penjualan.jumlahTransaksi()));
        totalPendapatan.setText(Format.rupiah(penjualan.pendapatan()));
        unitTerjual.setText(Format.bilangan(penjualan.unitTerjual()));
    }

    private void muatUlangStok() {
        stokMenipis.getItems().setAll(model.getProdukStokMenipis());
        stokMenipis.sort();
    }
}
