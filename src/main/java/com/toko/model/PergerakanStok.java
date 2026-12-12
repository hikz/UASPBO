package com.toko.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/** Catatan historis perubahan stok suatu produk. */
public abstract class PergerakanStok implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int jumlahDibuat;

    private final String id;
    private final String produkId;
    private final String skuProduk;
    private final LocalDateTime waktu;
    private final String alasan;
    private final int stokSesudah;

    protected PergerakanStok(Produk produk, int stokSesudah, String alasan) {
        this.id = UUID.randomUUID().toString();
        this.produkId = produk.getId();
        this.skuProduk = produk.getSku();
        this.waktu = LocalDateTime.now();
        this.alasan = alasan;
        this.stokSesudah = stokSesudah;
        jumlahDibuat++;
    }

    public String getId() { return id; }
    public String getProdukId() { return produkId; }
    public String getSkuProduk() { return skuProduk; }
    public LocalDateTime getWaktu() { return waktu; }
    public String getAlasan() { return alasan; }
    public int getStokSebelum() { return stokSesudah - jumlahBertanda(); }
    public int getStokSesudah() { return stokSesudah; }
    public static int getJumlahDibuat() { return jumlahDibuat; }

    public abstract int jumlahBertanda();
    public abstract String deskripsi();
}
