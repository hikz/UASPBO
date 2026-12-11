package com.toko.model;

import com.toko.model.exception.DataTidakValidException;
import java.io.Serializable;

/** Data produk yang diganti melalui TokoModel ketika katalog diedit. */
public final class Produk implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String sku;
    private final String nama;
    private final String kategoriId;
    private final String pemasokId;
    private final long hargaJual;
    private final int stok;
    private final int stokMinimum;
    private final boolean aktif;

    Produk(String id, String sku, String nama, String kategoriId, String pemasokId,
            long hargaJual, int stok, int stokMinimum, boolean aktif) throws DataTidakValidException {
        if (sku == null || sku.isBlank() || nama == null || nama.isBlank()) {
            throw new DataTidakValidException("SKU dan nama produk wajib diisi.");
        }
        if (hargaJual < 0 || stok < 0 || stokMinimum < 0) {
            throw new DataTidakValidException("Harga, stok awal, dan stok minimum harus nol atau lebih.");
        }
        this.id = id;
        this.sku = sku.strip();
        this.nama = nama.strip();
        this.kategoriId = kategoriId;
        this.pemasokId = pemasokId;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = aktif;
    }

    public String getId() { return id; }
    public String getSku() { return sku; }
    public String getNama() { return nama; }
    public String getKategoriId() { return kategoriId; }
    public String getPemasokId() { return pemasokId; }
    public long getHargaJual() { return hargaJual; }
    public int getStok() { return stok; }
    public int getStokMinimum() { return stokMinimum; }
    public boolean isAktif() { return aktif; }
}
