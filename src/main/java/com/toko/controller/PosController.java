package com.toko.controller;

import com.toko.model.ItemKeranjang;
import com.toko.model.ItemPenjualan;
import com.toko.model.Penjualan;
import com.toko.model.Produk;
import com.toko.model.TokoModel;
import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.PembayaranKurangException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import com.toko.model.exception.StokTidakCukupException;
import com.toko.util.Format;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

/** Menampilkan keranjang dan meneruskan checkout tunai ke model. */
public class PosController {
    private static final DateTimeFormatter WAKTU_STRUK = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML private TextField pencarian;
    @FXML private TextField jumlah;
    @FXML private TableView<Produk> tabelProduk;
    @FXML private TableColumn<Produk, String> skuProduk;
    @FXML private TableColumn<Produk, String> namaProduk;
    @FXML private TableColumn<Produk, String> hargaProduk;
    @FXML private TableColumn<Produk, Number> stokProduk;
    @FXML private Button tambahItem;
    @FXML private TableView<ItemPenjualan> tabelKeranjang;
    @FXML private TableColumn<ItemPenjualan, String> namaItem;
    @FXML private TableColumn<ItemPenjualan, Number> jumlahItem;
    @FXML private TableColumn<ItemPenjualan, String> hargaItem;
    @FXML private TableColumn<ItemPenjualan, String> subtotalItem;
    @FXML private Button ubahJumlah;
    @FXML private Button hapusItem;
    @FXML private TextField tunai;
    @FXML private Label labelTotal;
    @FXML private Label labelKembalian;
    @FXML private Label pesanKeranjang;
    @FXML private Button tombolCheckout;

    private final Map<String, ItemKeranjang> keranjang = new LinkedHashMap<>();
    private TokoModel model;
    private Runnable setelahCheckout;
    private Long totalKeranjang;

    @FXML
    private void initialize() {
        skuProduk.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getSku()));
        namaProduk.setCellValueFactory(baris -> new ReadOnlyStringWrapper(baris.getValue().getNama()));
        hargaProduk.setCellValueFactory(baris -> new ReadOnlyStringWrapper(Format.rupiah(baris.getValue().getHargaJual())));
        stokProduk.setCellValueFactory(baris -> new ReadOnlyIntegerWrapper(baris.getValue().getStok()));
        namaItem.setCellValueFactory(baris -> new ReadOnlyStringWrapper(
                baris.getValue().getSkuSnapshot() + " — " + baris.getValue().getNamaSnapshot()));
        jumlahItem.setCellValueFactory(baris -> new ReadOnlyIntegerWrapper(baris.getValue().getKuantitas()));
        hargaItem.setCellValueFactory(baris -> new ReadOnlyStringWrapper(
                Format.rupiah(baris.getValue().getHargaSatuanSnapshot())));
        subtotalItem.setCellValueFactory(baris -> new ReadOnlyStringWrapper(
                Format.rupiah(baris.getValue().getSubtotal())));
        tabelProduk.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelKeranjang.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelProduk.setPlaceholder(new Label("Tidak ada produk aktif yang cocok."));
        tabelKeranjang.setPlaceholder(new Label("Keranjang masih kosong."));
        tambahItem.disableProperty().bind(tabelProduk.getSelectionModel().selectedItemProperty().isNull());
        ubahJumlah.disableProperty().bind(tabelKeranjang.getSelectionModel().selectedItemProperty().isNull());
        hapusItem.disableProperty().bind(ubahJumlah.disableProperty());
        pesanKeranjang.visibleProperty().bind(pesanKeranjang.textProperty().isNotEmpty());
        pesanKeranjang.managedProperty().bind(pesanKeranjang.visibleProperty());
        tunai.textProperty().addListener((obs, lama, baru) -> perbaruiKembalian());
    }

    public void setModel(TokoModel model, Runnable setelahCheckout) {
        this.model = model;
        this.setelahCheckout = setelahCheckout;
        pencarian.textProperty().addListener((obs, lama, baru) -> muatUlangProduk());
        muatUlang();
    }

    public void muatUlang() {
        muatUlangProduk();
        muatUlangKeranjang();
    }

    private void muatUlangProduk() {
        tabelProduk.getItems().setAll(model.cariProduk(pencarian.getText(), true));
        tabelProduk.sort();
    }

    private void muatUlangKeranjang() {
        try {
            List<ItemPenjualan> rincian = model.rincianKeranjang(List.copyOf(keranjang.values()));
            totalKeranjang = Penjualan.hitungTotal(rincian);
            tabelKeranjang.getItems().setAll(rincian);
            tabelKeranjang.sort();
            pesanKeranjang.setText("");
        } catch (DataTidakValidException | ProdukTidakDitemukanException exception) {
            totalKeranjang = null;
            // Pertahankan baris yang masih bisa dipilih untuk dikoreksi atau dihapus.
            tabelKeranjang.getItems().removeIf(item -> !keranjang.containsKey(item.getProdukId()));
            pesanKeranjang.setText(exception.getMessage());
        }
        labelTotal.setText(totalKeranjang == null ? "—" : Format.rupiah(totalKeranjang));
        tombolCheckout.setDisable(keranjang.isEmpty() || totalKeranjang == null);
        perbaruiKembalian();
    }

    private void perbaruiKembalian() {
        String teks = "—";
        if (!keranjang.isEmpty() && totalKeranjang != null && !tunai.getText().isBlank()) {
            try {
                long uang = Long.parseLong(tunai.getText().strip());
                if (uang >= totalKeranjang) {
                    teks = Format.rupiah(uang - totalKeranjang);
                }
            } catch (NumberFormatException exception) {
                // Saat mengetik, format yang belum valid belum menampilkan kembalian.
            }
        }
        labelKembalian.setText(teks);
    }

    @FXML
    private void tambahItem() {
        Produk produk = tabelProduk.getSelectionModel().getSelectedItem();
        if (produk == null) {
            return;
        }
        try {
            int tambahan = bacaKuantitas(jumlah.getText());
            ItemKeranjang item = keranjang.get(produk.getId());
            int sebelumnya = item == null ? 0 : item.kuantitas();
            gantiJumlah(produk.getId(), Math.addExact(sebelumnya, tambahan));
            jumlah.setText("1");
        } catch (ArithmeticException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, "Kuantitas gabungan produk melebihi batas.");
        } catch (DataTidakValidException | ProdukTidakDitemukanException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, exception.getMessage());
        }
    }

    @FXML
    private void ubahJumlah() {
        ItemPenjualan item = tabelKeranjang.getSelectionModel().getSelectedItem();
        if (item == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(Integer.toString(keranjang.get(item.getProdukId()).kuantitas()));
        dialog.initOwner(tabelKeranjang.getScene().getWindow());
        dialog.setTitle("Ubah jumlah");
        dialog.setHeaderText(item.getNamaSnapshot());
        dialog.setContentText("Jumlah");
        dialog.showAndWait().ifPresent(teks -> {
            try {
                gantiJumlah(item.getProdukId(), bacaKuantitas(teks));
            } catch (DataTidakValidException | ProdukTidakDitemukanException exception) {
                tampilkanPesan(Alert.AlertType.WARNING, exception.getMessage());
            }
        });
    }

    private static int bacaKuantitas(String teks) throws DataTidakValidException {
        try {
            int nilai = Integer.parseInt(teks.strip());
            if (nilai > 0) {
                return nilai;
            }
        } catch (NumberFormatException exception) {
            // Pesan yang sama dipakai untuk angka tidak valid dan nilai di luar batas.
        }
        throw new DataTidakValidException("Jumlah harus bilangan bulat positif.");
    }

    private void gantiJumlah(String produkId, int kuantitas)
            throws DataTidakValidException, ProdukTidakDitemukanException {
        Map<String, ItemKeranjang> perubahan = new LinkedHashMap<>(keranjang);
        perubahan.put(produkId, new ItemKeranjang(produkId, kuantitas));
        Penjualan.hitungTotal(model.rincianKeranjang(List.copyOf(perubahan.values())));
        keranjang.clear();
        keranjang.putAll(perubahan);
        muatUlangKeranjang();
    }

    @FXML
    private void hapusItem() {
        ItemPenjualan item = tabelKeranjang.getSelectionModel().getSelectedItem();
        if (item != null) {
            keranjang.remove(item.getProdukId());
            muatUlangKeranjang();
        }
    }

    @FXML
    private void checkout() {
        if (keranjang.isEmpty() || totalKeranjang == null) {
            return;
        }
        long uang;
        try {
            uang = Long.parseLong(tunai.getText().strip());
        } catch (NumberFormatException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, "Isi uang tunai dengan Rupiah tanpa pemisah ribuan.");
            return;
        }
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Simpan pembayaran tunai untuk total " + Format.rupiah(totalKeranjang) + "?",
                ButtonType.OK, ButtonType.CANCEL);
        konfirmasi.initOwner(tabelKeranjang.getScene().getWindow());
        if (konfirmasi.showAndWait().filter(ButtonType.OK::equals).isEmpty()) {
            return;
        }
        try {
            Penjualan penjualan = model.checkout(List.copyOf(keranjang.values()), uang);
            keranjang.clear();
            tunai.clear();
            setelahCheckout.run();
            tampilkanStruk(penjualan);
        } catch (DataTidakValidException | ProdukTidakDitemukanException | StokTidakCukupException
                | PembayaranKurangException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, exception.getMessage());
        } catch (IOException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Transaksi gagal disimpan. Perubahan stok dibatalkan.");
        }
    }

    private void tampilkanStruk(Penjualan penjualan) {
        StringBuilder teks = new StringBuilder("Sistem Informasi Toko Komputer\n")
                .append(penjualan.getId()).append(" | ").append(WAKTU_STRUK.format(penjualan.getWaktu())).append("\n");
        for (ItemPenjualan item : penjualan.getDaftarItem()) {
            teks.append("\n").append(item.getSkuSnapshot()).append("  ").append(item.getNamaSnapshot())
                    .append("\n  ").append(item.getKuantitas()).append(" × ")
                    .append(Format.rupiah(item.getHargaSatuanSnapshot())).append(" = ")
                    .append(Format.rupiah(item.getSubtotal())).append("\n");
        }
        teks.append("\nTotal       ").append(Format.rupiah(penjualan.getTotal()))
                .append("\nTunai       ").append(Format.rupiah(penjualan.getUangDiterima()))
                .append("\nKembalian   ").append(Format.rupiah(penjualan.getKembalian()));
        if (model.getPeringatanLog() != null) {
            teks.append("\n\n").append(model.getPeringatanLog());
        }
        TextArea struk = new TextArea(teks.toString());
        struk.setEditable(false);
        struk.setWrapText(true);
        struk.setPrefColumnCount(42);
        struk.setPrefRowCount(13);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(tabelKeranjang.getScene().getWindow());
        alert.setTitle("Struk penjualan");
        alert.setHeaderText("Pembayaran tersimpan");
        alert.getDialogPane().setContent(struk);
        alert.setResizable(true);
        alert.showAndWait();
    }

    private void tampilkanPesan(Alert.AlertType tipe, String teks) {
        Alert alert = new Alert(tipe, teks);
        alert.initOwner(tabelKeranjang.getScene().getWindow());
        alert.showAndWait();
    }
}
