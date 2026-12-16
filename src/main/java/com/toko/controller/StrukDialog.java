package com.toko.controller;

import com.toko.model.ItemPenjualan;
import com.toko.model.Penjualan;
import com.toko.util.Format;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.stage.Window;

/** Menampilkan struk yang sama dari POS dan riwayat penjualan. */
final class StrukDialog {
    private StrukDialog() {}

    static void buka(Window pemilik, Penjualan penjualan, String judul, String peringatanLog) {
        StringBuilder teks = new StringBuilder("Sistem Informasi Toko Komputer\n")
                .append(penjualan.getId()).append(" | ").append(Format.waktu(penjualan.getWaktu())).append("\n");
        for (ItemPenjualan item : penjualan.getDaftarItem()) {
            teks.append("\n").append(item.getSkuSnapshot()).append("  ").append(item.getNamaSnapshot())
                    .append("\n  ").append(item.getKuantitas()).append(" × ")
                    .append(Format.rupiah(item.getHargaSatuanSnapshot())).append(" = ")
                    .append(Format.rupiah(item.getSubtotal())).append("\n");
        }
        teks.append("\nTotal       ").append(Format.rupiah(penjualan.getTotal()))
                .append("\nTunai       ").append(Format.rupiah(penjualan.getUangDiterima()))
                .append("\nKembalian   ").append(Format.rupiah(penjualan.getKembalian()));
        if (peringatanLog != null) {
            teks.append("\n\n").append(peringatanLog);
        }

        TextArea struk = new TextArea(teks.toString());
        struk.setEditable(false);
        struk.setWrapText(true);
        struk.setPrefColumnCount(42);
        struk.setPrefRowCount(13);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(pemilik);
        alert.setTitle("Struk penjualan");
        alert.setHeaderText(judul);
        alert.getDialogPane().setContent(struk);
        alert.setResizable(true);
        alert.showAndWait();
    }
}
