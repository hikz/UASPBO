package com.toko.controller;

import com.toko.model.Kategori;
import com.toko.model.Pemasok;
import com.toko.model.TokoModel;
import com.toko.model.exception.DataTidakValidException;
import java.io.IOException;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;

/** Mengelola daftar kategori dan pemasok yang dipakai form produk. */
public class ReferensiController {
    @FXML private TableView<Kategori> tabelKategori;
    @FXML private TableColumn<Kategori, String> kolomKategori;
    @FXML private Button ubahKategori;
    @FXML private Button hapusKategori;
    @FXML private TableView<Pemasok> tabelPemasok;
    @FXML private TableColumn<Pemasok, String> kolomPemasok;
    @FXML private TableColumn<Pemasok, String> kolomKontak;
    @FXML private Button ubahPemasok;
    @FXML private Button hapusPemasok;

    private TokoModel model;
    private Runnable setelahPerubahan;

    @FunctionalInterface
    private interface Perubahan {
        void simpan() throws DataTidakValidException, IOException;
    }

    @FXML
    private void initialize() {
        kolomKategori.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getNama()));
        kolomPemasok.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getNama()));
        kolomKontak.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getKontak()));
        tabelKategori.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelPemasok.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelKategori.setPlaceholder(new Label("Belum ada kategori."));
        tabelPemasok.setPlaceholder(new Label("Belum ada pemasok."));
        ubahKategori.disableProperty().bind(tabelKategori.getSelectionModel().selectedItemProperty().isNull());
        hapusKategori.disableProperty().bind(ubahKategori.disableProperty());
        ubahPemasok.disableProperty().bind(tabelPemasok.getSelectionModel().selectedItemProperty().isNull());
        hapusPemasok.disableProperty().bind(ubahPemasok.disableProperty());
    }

    public void setModel(TokoModel model, Runnable setelahPerubahan) {
        this.model = model;
        this.setelahPerubahan = setelahPerubahan;
        muatUlang();
    }

    private void muatUlang() {
        tabelKategori.getItems().setAll(model.getDaftarKategori());
        tabelPemasok.getItems().setAll(model.getDaftarPemasok());
        tabelKategori.sort();
        tabelPemasok.sort();
    }

    @FXML
    private void tambahKategori() {
        editKategori(null);
    }

    @FXML
    private void ubahKategori() {
        editKategori(tabelKategori.getSelectionModel().getSelectedItem());
    }

    private void editKategori(Kategori kategori) {
        String judul = kategori == null ? "Tambah kategori" : "Ubah kategori";
        TextInputDialog dialog = new TextInputDialog(kategori == null ? "" : kategori.getNama());
        dialog.initOwner(tabelKategori.getScene().getWindow());
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.setContentText("Nama");
        dialog.showAndWait().ifPresent(nama -> simpan(() -> {
            if (kategori == null) {
                model.tambahKategori(nama);
            } else {
                model.ubahKategori(kategori.getId(), nama);
            }
        }));
    }

    @FXML
    private void hapusKategori() {
        Kategori kategori = tabelKategori.getSelectionModel().getSelectedItem();
        if (kategori != null && konfirmasiHapus("kategori", kategori.getNama())) {
            simpan(() -> model.hapusKategori(kategori.getId()));
        }
    }

    @FXML
    private void tambahPemasok() {
        editPemasok(null);
    }

    @FXML
    private void ubahPemasok() {
        editPemasok(tabelPemasok.getSelectionModel().getSelectedItem());
    }

    private void editPemasok(Pemasok pemasok) {
        String judul = pemasok == null ? "Tambah pemasok" : "Ubah pemasok";
        TextField nama = new TextField(pemasok == null ? "" : pemasok.getNama());
        TextField kontak = new TextField(pemasok == null ? "" : pemasok.getKontak());
        Label labelNama = new Label("Nama");
        labelNama.setLabelFor(nama);
        Label labelKontak = new Label("Kontak (opsional)");
        labelKontak.setLabelFor(kontak);
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.addRow(0, labelNama, nama);
        form.addRow(1, labelKontak, kontak);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(tabelPemasok.getScene().getWindow());
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        if (dialog.showAndWait().filter(ButtonType.OK::equals).isPresent()) {
            simpan(() -> {
                if (pemasok == null) {
                    model.tambahPemasok(nama.getText(), kontak.getText());
                } else {
                    model.ubahPemasok(pemasok.getId(), nama.getText(), kontak.getText());
                }
            });
        }
    }

    @FXML
    private void hapusPemasok() {
        Pemasok pemasok = tabelPemasok.getSelectionModel().getSelectedItem();
        if (pemasok != null && konfirmasiHapus("pemasok", pemasok.getNama())) {
            simpan(() -> model.hapusPemasok(pemasok.getId()));
        }
    }

    private boolean konfirmasiHapus(String jenis, String nama) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Hapus " + jenis + " " + nama + "?", ButtonType.OK, ButtonType.CANCEL);
        konfirmasi.initOwner(tabelKategori.getScene().getWindow());
        return konfirmasi.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private void simpan(Perubahan perubahan) {
        try {
            perubahan.simpan();
            muatUlang();
            setelahPerubahan.run();
            if (model.getPeringatanLog() != null) {
                tampilkanPesan(Alert.AlertType.WARNING, model.getPeringatanLog());
            }
        } catch (DataTidakValidException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, exception.getMessage());
        } catch (IOException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Perubahan kategori atau pemasok gagal disimpan.");
        }
    }

    private void tampilkanPesan(Alert.AlertType tipe, String teks) {
        Alert alert = new Alert(tipe, teks);
        alert.initOwner(tabelKategori.getScene().getWindow());
        alert.showAndWait();
    }
}
