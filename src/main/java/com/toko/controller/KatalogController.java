package com.toko.controller;

import com.toko.model.Kategori;
import com.toko.model.Produk;
import com.toko.model.TokoModel;
import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import com.toko.util.Format;
import java.io.IOException;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;

/** Menampilkan dan memfilter katalog, serta membuka form untuk produk yang dipilih. */
public class KatalogController {
    @FXML private TextField pencarian;
    @FXML private ComboBox<Kategori> filterKategori;
    @FXML private TableView<Produk> tabel;
    @FXML private TableColumn<Produk, String> kolomSku;
    @FXML private TableColumn<Produk, String> kolomNama;
    @FXML private TableColumn<Produk, String> kolomKategori;
    @FXML private TableColumn<Produk, Number> kolomHarga;
    @FXML private TableColumn<Produk, Number> kolomStok;
    @FXML private TableColumn<Produk, String> kolomStatus;
    @FXML private Button tombolUbah;
    @FXML private Button tombolNonaktifkan;

    private TokoModel model;
    private Consumer<Produk> bukaForm;
    private Runnable setelahPerubahan;

    @FXML
    private void initialize() {
        kolomSku.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getSku()));
        kolomNama.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getNama()));
        kolomKategori.setCellValueFactory(baris ->
                new ReadOnlyStringWrapper(namaKategori(baris.getValue())));
        kolomHarga.setCellValueFactory(baris -> new ReadOnlyLongWrapper(baris.getValue().getHargaJual()));
        kolomHarga.setCellFactory(kolom -> new TableCell<>() {
            @Override
            protected void updateItem(Number harga, boolean kosong) {
                super.updateItem(harga, kosong);
                setText(kosong || harga == null ? null : Format.rupiah(harga.longValue()));
            }
        });
        kolomStok.setCellValueFactory(baris -> new ReadOnlyIntegerWrapper(baris.getValue().getStok()));
        kolomStatus.setCellValueFactory(baris ->
                new ReadOnlyStringWrapper(baris.getValue().isAktif() ? "Aktif" : "Nonaktif"));
        tabel.setPlaceholder(new Label("Tidak ada produk yang cocok."));
        tombolUbah.disableProperty().bind(tabel.getSelectionModel().selectedItemProperty().isNull());
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, produk) ->
                tombolNonaktifkan.setDisable(produk == null || !produk.isAktif()));
        tabel.setRowFactory(view -> {
            TableRow<Produk> baris = new TableRow<>();
            baris.setOnMouseClicked(event -> {
                if (!baris.isEmpty() && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                    bukaForm.accept(baris.getItem());
                }
            });
            return baris;
        });
    }

    public void setModel(TokoModel model, Consumer<Produk> bukaForm, Runnable setelahPerubahan) {
        this.model = model;
        this.bukaForm = bukaForm;
        this.setelahPerubahan = setelahPerubahan;
        filterKategori.getItems().setAll(model.getDaftarKategori());
        pencarian.textProperty().addListener((obs, lama, baru) -> muatUlang());
        filterKategori.valueProperty().addListener((obs, lama, baru) -> muatUlang());
        muatUlang();
    }

    public void muatUlang() {
        Kategori kategori = filterKategori.getValue();
        tabel.getItems().setAll(model.cariProduk(pencarian.getText(), false).stream()
                .filter(produk -> kategori == null || kategori.getId().equals(produk.getKategoriId()))
                .toList());
        tabel.sort();
    }

    public void muatUlangKategori() {
        if (filterKategori.getItems().equals(model.getDaftarKategori())) {
            return;
        }
        Kategori terpilih = filterKategori.getValue();
        filterKategori.getItems().setAll(model.getDaftarKategori());
        filterKategori.setValue(terpilih == null ? null : filterKategori.getItems().stream()
                .filter(kategori -> kategori.getId().equals(terpilih.getId()))
                .findFirst().orElse(null));
    }

    private String namaKategori(Produk produk) {
        return model.getDaftarKategori().stream()
                .filter(kategori -> kategori.getId().equals(produk.getKategoriId()))
                .map(Kategori::getNama)
                .findFirst()
                .orElse(produk.getKategoriId());
    }

    @FXML
    private void resetFilter() {
        pencarian.clear();
        filterKategori.setValue(null);
    }

    @FXML
    private void tambah() {
        bukaForm.accept(null);
    }

    @FXML
    private void ubah() {
        Produk produk = tabel.getSelectionModel().getSelectedItem();
        if (produk != null) {
            bukaForm.accept(produk);
        }
    }

    @FXML
    private void nonaktifkan() {
        Produk produk = tabel.getSelectionModel().getSelectedItem();
        if (produk == null || !produk.isAktif()) {
            return;
        }
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Nonaktifkan " + produk.getNama() + "?", ButtonType.OK, ButtonType.CANCEL);
        konfirmasi.initOwner(tabel.getScene().getWindow());
        if (konfirmasi.showAndWait().filter(ButtonType.OK::equals).isEmpty()) {
            return;
        }
        try {
            model.nonaktifkanProduk(produk.getId());
            setelahPerubahan.run();
            if (model.getPeringatanLog() != null) {
                tampilkanPesan(Alert.AlertType.WARNING, model.getPeringatanLog());
            }
        } catch (DataTidakValidException | ProdukTidakDitemukanException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, exception.getMessage());
        } catch (IOException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Produk gagal dinonaktifkan. Perubahan dibatalkan.");
        }
    }

    private void tampilkanPesan(Alert.AlertType tipe, String teks) {
        Alert pesan = new Alert(tipe, teks);
        pesan.initOwner(tabel.getScene().getWindow());
        pesan.showAndWait();
    }
}
