package com.toko.model;

import com.toko.model.exception.DataTidakValidException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Transaksi tunai yang menyimpan salinan rincian barang. */
public final class Penjualan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final LocalDateTime waktu;
    private final List<ItemPenjualan> daftarItem;
    private final long total;
    private final long uangDiterima;
    private final long kembalian;

    Penjualan(String id, List<ItemPenjualan> daftarItem, long total, long uangDiterima) {
        this.id = id;
        this.waktu = LocalDateTime.now();
        this.daftarItem = new ArrayList<>(daftarItem);
        this.total = total;
        this.uangDiterima = uangDiterima;
        this.kembalian = uangDiterima - total;
    }

    public static long hitungTotal(List<ItemPenjualan> daftarItem) throws DataTidakValidException {
        long total = 0;
        try {
            for (ItemPenjualan item : daftarItem) {
                total = Math.addExact(total, item.getSubtotal());
            }
        } catch (ArithmeticException exception) {
            throw new DataTidakValidException("Total transaksi melebihi batas nilai Rupiah.");
        }
        return total;
    }

    public String getId() { return id; }
    public LocalDateTime getWaktu() { return waktu; }
    public List<ItemPenjualan> getDaftarItem() { return List.copyOf(daftarItem); }
    public long getJumlahUnit() { return daftarItem.stream().mapToLong(ItemPenjualan::getKuantitas).sum(); }
    public long getTotal() { return total; }
    public long getUangDiterima() { return uangDiterima; }
    public long getKembalian() { return kembalian; }
}
