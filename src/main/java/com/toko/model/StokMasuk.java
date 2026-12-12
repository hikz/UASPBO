package com.toko.model;

/** Penambahan stok untuk produk yang sudah ada. */
public final class StokMasuk extends PergerakanStok {
    private static final long serialVersionUID = 1L;
    private final int jumlah;

    StokMasuk(Produk produk, int jumlah, int stokSesudah, String alasan) {
        super(produk, stokSesudah, alasan);
        this.jumlah = jumlah;
    }

    @Override
    public int jumlahBertanda() { return jumlah; }

    @Override
    public String deskripsi() { return "Stok masuk"; }
}
