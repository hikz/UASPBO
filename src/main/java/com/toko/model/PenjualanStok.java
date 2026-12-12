package com.toko.model;

/** Pergerakan stok untuk satu produk dalam transaksi penjualan. */
public final class PenjualanStok extends PergerakanStok {
    private static final long serialVersionUID = 1L;
    private final String penjualanId;
    private final int kuantitas;

    PenjualanStok(Produk produk, int kuantitas, int stokSesudah, String penjualanId) {
        super(produk, stokSesudah, "Transaksi " + penjualanId);
        this.penjualanId = penjualanId;
        this.kuantitas = kuantitas;
    }

    public String getPenjualanId() { return penjualanId; }

    @Override
    public int jumlahBertanda() { return -kuantitas; }

    @Override
    public String deskripsi() { return "Penjualan"; }
}
