package com.toko.controller;

import com.toko.model.PergerakanStok;
import com.toko.model.Produk;
import com.toko.model.TokoModel;
import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import com.toko.model.exception.StokTidakCukupException;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

/** Meneruskan operasi stok ke model dan menampilkan riwayatnya. */
public class StokController {
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private enum Jenis {
        MASUK("Stok masuk"),
        PENYESUAIAN("Penyesuaian stok");

        private final String label;

        Jenis(String label) { this.label = label; }

        @Override
        public String toString() { return label; }
    }

    @FXML private ComboBox<Produk> pilihanProduk;
    @FXML private ComboBox<Jenis> pilihanJenis;
    @FXML private Label stokSaatIni;
    @FXML private Label labelJumlah;
    @FXML private TextField jumlah;
    @FXML private HBox barisCatatan;
    @FXML private TextField catatan;
    @FXML private TableView<PergerakanStok> tabel;
    @FXML private TableColumn<PergerakanStok, String> kolomWaktu;
    @FXML private TableColumn<PergerakanStok, String> kolomSku;
    @FXML private TableColumn<PergerakanStok, String> kolomJenis;
    @FXML private TableColumn<PergerakanStok, String> kolomPerubahan;
    @FXML private TableColumn<PergerakanStok, Number> kolomSebelum;
    @FXML private TableColumn<PergerakanStok, Number> kolomSesudah;
    @FXML private TableColumn<PergerakanStok, String> kolomAlasan;

    private TokoModel model;
    private Runnable setelahPerubahan;

    @FXML
    private void initialize() {
        pilihanProduk.setConverter(new StringConverter<>() {
            @Override
            public String toString(Produk produk) {
                return produk == null ? "" : produk.getSku() + " — " + produk.getNama();
            }

            @Override
            public Produk fromString(String teks) { return null; }
        });
        pilihanProduk.valueProperty().addListener((obs, lama, produk) -> stokSaatIni.setText(
                produk == null ? "Stok saat ini: —" : "Stok saat ini: " + produk.getStok()));
        pilihanJenis.getItems().setAll(Jenis.values());
        pilihanJenis.valueProperty().addListener((obs, lama, jenis) -> {
            boolean penyesuaian = jenis == Jenis.PENYESUAIAN;
            labelJumlah.setText(penyesuaian ? "Perubahan" : "Jumlah");
            jumlah.setPromptText(penyesuaian ? "Mis. -2 atau +3" : "Mis. 5");
            barisCatatan.setVisible(!penyesuaian);
        });
        barisCatatan.managedProperty().bind(barisCatatan.visibleProperty());
        pilihanJenis.setValue(Jenis.MASUK);

        kolomWaktu.setCellValueFactory(baris ->
                new ReadOnlyStringWrapper(FORMAT_WAKTU.format(baris.getValue().getWaktu())));
        kolomWaktu.setSortable(false);
        kolomSku.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getSkuProduk()));
        kolomJenis.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().deskripsi()));
        kolomPerubahan.setCellValueFactory(baris -> {
            int nilai = baris.getValue().jumlahBertanda();
            return new ReadOnlyStringWrapper(nilai > 0 ? "+" + nilai : Integer.toString(nilai));
        });
        kolomPerubahan.setSortable(false);
        kolomSebelum.setCellValueFactory(baris -> new ReadOnlyIntegerWrapper(baris.getValue().getStokSebelum()));
        kolomSesudah.setCellValueFactory(baris -> new ReadOnlyIntegerWrapper(baris.getValue().getStokSesudah()));
        kolomAlasan.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getAlasan()));
        tabel.setPlaceholder(new Label("Belum ada pergerakan stok."));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    public void setModel(TokoModel model, Runnable setelahPerubahan) {
        this.model = model;
        this.setelahPerubahan = setelahPerubahan;
        muatUlang();
    }

    public void muatUlang() {
        Produk terpilih = pilihanProduk.getValue();
        pilihanProduk.getItems().setAll(model.getDaftarProduk());
        if (terpilih != null) {
            pilihanProduk.getItems().stream()
                    .filter(produk -> produk.getId().equals(terpilih.getId()))
                    .findFirst().ifPresent(pilihanProduk::setValue);
        }
        tabel.getItems().setAll(model.getRiwayatPergerakan().reversed());
        tabel.sort();
    }

    @FXML
    private void simpan() {
        Produk produk = pilihanProduk.getValue();
        if (produk == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pilih produk yang stoknya ingin diubah.");
            return;
        }
        try {
            int nilai = Integer.parseInt(jumlah.getText().strip());
            if (pilihanJenis.getValue() == Jenis.PENYESUAIAN) {
                if (nilai == 0) {
                    tampilkanPesan(Alert.AlertType.WARNING, "Perubahan stok harus berbeda dari nol.");
                    return;
                }
                Optional<String> alasan = mintaAlasan();
                if (alasan.isEmpty()) {
                    return;
                }
                model.sesuaikanStok(produk.getId(), nilai, alasan.get());
            } else {
                model.tambahStok(produk.getId(), nilai, catatan.getText());
            }
            jumlah.clear();
            catatan.clear();
            setelahPerubahan.run();
            String peringatan = model.getPeringatanLog();
            if (peringatan == null) {
                tampilkanPesan(Alert.AlertType.INFORMATION, "Perubahan stok tersimpan.");
            } else {
                tampilkanPesan(Alert.AlertType.WARNING, peringatan);
            }
        } catch (NumberFormatException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, "Isi jumlah dengan bilangan bulat.");
        } catch (DataTidakValidException | ProdukTidakDitemukanException | StokTidakCukupException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, exception.getMessage());
        } catch (IOException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Stok gagal disimpan. Perubahan dibatalkan.");
        }
    }

    private Optional<String> mintaAlasan() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(pilihanProduk.getScene().getWindow());
        dialog.setTitle("Penyesuaian stok");
        dialog.setHeaderText("Masukkan alasan penyesuaian stok.");
        dialog.setContentText("Alasan");
        return dialog.showAndWait();
    }

    private void tampilkanPesan(Alert.AlertType tipe, String teks) {
        Alert pesan = new Alert(tipe, teks);
        pesan.initOwner(pilihanProduk.getScene().getWindow());
        pesan.showAndWait();
    }
}
