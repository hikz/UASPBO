package com.toko.model;

/** Koreksi stok berdasarkan selisih dan alasan operator. */
public final class PenyesuaianStok extends PergerakanStok implements DapatDihitung, DapatDitampilkan {
    private static final long serialVersionUID = 1L;
    private final int perubahan;

    PenyesuaianStok(Produk produk, int perubahan, int stokSesudah, String alasan) {
        super(produk, stokSesudah, alasan);
        this.perubahan = perubahan;
    }

    @Override
    public int jumlahBertanda() { return perubahan; }

    @Override
    public String deskripsi() { return "Penyesuaian stok"; }

    @Override
    public int hitungDampakStok() { return jumlahBertanda(); }

    @Override
    public String teksRingkasan() { return deskripsi() + ": " + getAlasan(); }
}
