package com.toko.model;

import com.toko.model.exception.DataTidakValidException;
import java.io.Serializable;

/** Rincian barang dengan SKU, nama, dan harga pada saat transaksi. */
public final class ItemPenjualan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String produkId;
    private final String skuSnapshot;
    private final String namaSnapshot;
    private final long hargaSatuanSnapshot;
    private final int kuantitas;
    private final long subtotal;

    ItemPenjualan(Produk produk, int kuantitas) throws DataTidakValidException {
        this.produkId = produk.getId();
        this.skuSnapshot = produk.getSku();
        this.namaSnapshot = produk.getNama();
        this.hargaSatuanSnapshot = produk.getHargaJual();
        this.kuantitas = kuantitas;
        try {
            this.subtotal = Math.multiplyExact(hargaSatuanSnapshot, kuantitas);
        } catch (ArithmeticException exception) {
            throw new DataTidakValidException("Subtotal melebihi batas nilai Rupiah untuk " + skuSnapshot + ".");
        }
    }

    public String getProdukId() { return produkId; }
    public String getSkuSnapshot() { return skuSnapshot; }
    public String getNamaSnapshot() { return namaSnapshot; }
    public long getHargaSatuanSnapshot() { return hargaSatuanSnapshot; }
    public int getKuantitas() { return kuantitas; }
    public long getSubtotal() { return subtotal; }
}
