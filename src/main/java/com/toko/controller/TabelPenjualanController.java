package com.toko.controller;

import com.toko.model.Penjualan;
import com.toko.util.Format;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

/** Tabel transaksi yang dipakai di Ringkasan dan Riwayat. */
public class TabelPenjualanController {
    @FXML private TableView<Penjualan> transaksi;
    @FXML private TableColumn<Penjualan, String> nomor;
    @FXML private TableColumn<Penjualan, LocalDateTime> waktu;
    @FXML private TableColumn<Penjualan, Long> unit;
    @FXML private TableColumn<Penjualan, Long> total;

    @FXML
    private void initialize() {
        nomor.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getId()));
        waktu.setCellValueFactory(baris -> new ReadOnlyObjectWrapper<>(baris.getValue().getWaktu()));
        unit.setCellValueFactory(baris -> new ReadOnlyObjectWrapper<>(baris.getValue().getJumlahUnit()));
        total.setCellValueFactory(baris -> new ReadOnlyObjectWrapper<>(baris.getValue().getTotal()));
        aturFormat(waktu, Format::waktu);
        aturFormat(unit, Format::bilangan);
        aturFormat(total, Format::rupiah);
        transaksi.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        transaksi.setPlaceholder(new Label("Tidak ada transaksi untuk ditampilkan."));
        transaksi.setRowFactory(tabel -> {
            TableRow<Penjualan> baris = new TableRow<>();
            baris.setOnMouseClicked(event -> {
                if (!baris.isEmpty() && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                    bukaStruk(baris.getItem());
                }
            });
            return baris;
        });
        transaksi.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && pilihan().get() != null) {
                bukaPilihan();
                event.consume();
            }
        });
    }

    public void tampilkan(List<Penjualan> penjualan) {
        Penjualan terpilih = pilihan().get();
        transaksi.getSelectionModel().clearSelection();
        transaksi.getItems().setAll(penjualan);
        transaksi.sort();
        if (terpilih != null) {
            penjualan.stream().filter(item -> item.getId().equals(terpilih.getId())).findFirst()
                    .ifPresent(transaksi.getSelectionModel()::select);
        }
    }

    public ReadOnlyObjectProperty<Penjualan> pilihan() {
        return transaksi.getSelectionModel().selectedItemProperty();
    }

    public void bukaPilihan() {
        Penjualan penjualan = pilihan().get();
        if (penjualan != null) {
            bukaStruk(penjualan);
        }
    }

    private void bukaStruk(Penjualan penjualan) {
        StrukDialog.buka(transaksi.getScene().getWindow(), penjualan,
                "Transaksi " + penjualan.getId(), null);
    }

    private static <T> void aturFormat(TableColumn<Penjualan, T> kolom, Function<T, String> format) {
        kolom.setCellFactory(isi -> new TableCell<>() {
            @Override
            protected void updateItem(T nilai, boolean kosong) {
                super.updateItem(nilai, kosong);
                setText(kosong || nilai == null ? null : format.apply(nilai));
            }
        });
    }
}
