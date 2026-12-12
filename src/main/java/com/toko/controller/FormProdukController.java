package com.toko.controller;

import com.toko.model.Kategori;
import com.toko.model.Pemasok;
import com.toko.model.Produk;
import com.toko.model.TokoModel;
import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Membaca input form dan meneruskan perubahan produk ke model. */
public class FormProdukController {
    @FXML private Label judulForm;
    @FXML private TextField sku;
    @FXML private TextField nama;
    @FXML private ComboBox<Kategori> kategori;
    @FXML private ComboBox<Pemasok> pemasok;
    @FXML private TextField harga;
    @FXML private Label labelStok;
    @FXML private TextField stok;
    @FXML private TextField stokMinimum;
    @FXML private CheckBox aktif;
    @FXML private Label pesanValidasi;

    private TokoModel model;
    private Produk produk;
    private Runnable kembali;

    public void setModel(TokoModel model, Produk produk, Runnable kembali) {
        this.model = model;
        this.produk = produk;
        this.kembali = kembali;
        kategori.getItems().setAll(model.getDaftarKategori());
        pemasok.getItems().setAll(model.getDaftarPemasok());

        if (produk != null) {
            judulForm.setText("Ubah Produk");
            sku.setText(produk.getSku());
            nama.setText(produk.getNama());
            kategori.getItems().stream()
                    .filter(item -> item.getId().equals(produk.getKategoriId()))
                    .findFirst().ifPresent(kategori::setValue);
            pemasok.getItems().stream()
                    .filter(item -> item.getId().equals(produk.getPemasokId()))
                    .findFirst().ifPresent(pemasok::setValue);
            harga.setText(Long.toString(produk.getHargaJual()));
            labelStok.setText("Stok saat ini");
            stok.setText(Integer.toString(produk.getStok()));
            stok.setEditable(false);
            stokMinimum.setText(Integer.toString(produk.getStokMinimum()));
            aktif.setSelected(produk.isAktif());
        }
    }

    @FXML
    private void simpan() {
        pesanValidasi.setText("");
        if (sku.getText().isBlank() || nama.getText().isBlank()
                || kategori.getValue() == null || pemasok.getValue() == null) {
            pesanValidasi.setText("Isi SKU dan nama, lalu pilih kategori dan pemasok.");
            return;
        }

        try {
            long hargaJual = Long.parseLong(harga.getText().strip());
            int minimum = Integer.parseInt(stokMinimum.getText().strip());
            String kategoriId = kategori.getValue().getId();
            String pemasokId = pemasok.getValue().getId();
            if (produk == null) {
                int stokAwal = Integer.parseInt(stok.getText().strip());
                model.tambahProduk(sku.getText(), nama.getText(), kategoriId, pemasokId,
                        hargaJual, stokAwal, minimum, aktif.isSelected());
            } else {
                model.ubahProduk(produk.getId(), sku.getText(), nama.getText(), kategoriId,
                        pemasokId, hargaJual, minimum, aktif.isSelected());
            }
            if (model.getPeringatanLog() != null) {
                tampilkanPesan(Alert.AlertType.WARNING, model.getPeringatanLog());
            }
            kembali.run();
        } catch (NumberFormatException exception) {
            pesanValidasi.setText("Isi harga dan stok dengan bilangan bulat tanpa pemisah ribuan.");
        } catch (DataTidakValidException | ProdukTidakDitemukanException exception) {
            pesanValidasi.setText(exception.getMessage());
        } catch (IOException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Produk gagal disimpan. Perubahan dibatalkan.");
        }
    }

    private void tampilkanPesan(Alert.AlertType tipe, String teks) {
        Alert pesan = new Alert(tipe, teks);
        pesan.initOwner(sku.getScene().getWindow());
        pesan.showAndWait();
    }

    @FXML
    private void batal() {
        kembali.run();
    }
}
