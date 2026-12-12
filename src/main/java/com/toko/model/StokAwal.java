package com.toko.model;

/** Stok pertama saat produk dibuat. */
public final class StokAwal extends PergerakanStok {
    private static final long serialVersionUID = 1L;

    StokAwal(Produk produk) {
        super(produk, produk.getStok(), "Produk baru");
    }

    @Override
    public int jumlahBertanda() { return getStokSesudah(); }

    @Override
    public String deskripsi() { return "Stok awal"; }
}
