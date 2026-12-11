package com.toko.model;

import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Mengelola katalog dan memvalidasi perubahan produk. */
public class TokoModel {
    private final List<Produk> daftarProduk = new ArrayList<>();
    private final Map<String, Produk> indeksSku = new HashMap<>();
    private final List<Kategori> daftarKategori;
    private final List<Pemasok> daftarPemasok;

    public TokoModel(List<Kategori> daftarKategori, List<Pemasok> daftarPemasok) {
        this.daftarKategori = List.copyOf(daftarKategori);
        this.daftarPemasok = List.copyOf(daftarPemasok);
    }

    public List<Produk> getDaftarProduk() {
        return List.copyOf(daftarProduk);
    }

    public List<Kategori> getDaftarKategori() {
        return daftarKategori;
    }

    public List<Pemasok> getDaftarPemasok() {
        return daftarPemasok;
    }

    public Produk cariProduk(String sku) throws ProdukTidakDitemukanException {
        Produk produk = sku == null ? null : indeksSku.get(kunciSku(sku));
        if (produk == null) {
            throw new ProdukTidakDitemukanException("SKU tidak ditemukan: " + sku);
        }
        return produk;
    }

    public List<Produk> cariProduk(String kataKunci, boolean hanyaAktif) {
        String pencarian = kataKunci == null ? "" : kataKunci.strip().toLowerCase(Locale.ROOT);
        return daftarProduk.stream()
                .filter(produk -> !hanyaAktif || produk.isAktif())
                .filter(produk -> produk.getSku().toLowerCase(Locale.ROOT).contains(pencarian)
                        || produk.getNama().toLowerCase(Locale.ROOT).contains(pencarian))
                .toList();
    }

    public Produk cariProdukBerdasarkanId(String id) throws ProdukTidakDitemukanException {
        for (Produk produk : daftarProduk) {
            if (produk.getId().equals(id)) {
                return produk;
            }
        }
        throw new ProdukTidakDitemukanException("Produk tidak ditemukan.");
    }

    public Produk tambahProduk(String sku, String nama, String kategoriId, String pemasokId,
            long hargaJual, int stokAwal, int stokMinimum, boolean aktif) throws DataTidakValidException {
        Produk produk = new Produk(UUID.randomUUID().toString(), sku, nama, kategoriId, pemasokId,
                hargaJual, stokAwal, stokMinimum, aktif);
        validasiProduk(produk);
        daftarProduk.add(produk);
        indeksSku.put(kunciSku(produk.getSku()), produk);
        return produk;
    }

    public Produk ubahProduk(String id, String sku, String nama, String kategoriId, String pemasokId,
            long hargaJual, int stokMinimum, boolean aktif)
            throws ProdukTidakDitemukanException, DataTidakValidException {
        Produk lama = cariProdukBerdasarkanId(id);
        Produk produk = new Produk(id, sku, nama, kategoriId, pemasokId,
                hargaJual, lama.getStok(), stokMinimum, aktif);
        validasiProduk(produk);
        gantiProduk(lama, produk);
        return produk;
    }

    public void nonaktifkanProduk(String id)
            throws ProdukTidakDitemukanException, DataTidakValidException {
        Produk produk = cariProdukBerdasarkanId(id);
        ubahProduk(id, produk.getSku(), produk.getNama(), produk.getKategoriId(),
                produk.getPemasokId(), produk.getHargaJual(), produk.getStokMinimum(), false);
    }

    private void gantiProduk(Produk lama, Produk baru) {
        daftarProduk.set(daftarProduk.indexOf(lama), baru);
        indeksSku.remove(kunciSku(lama.getSku()));
        indeksSku.put(kunciSku(baru.getSku()), baru);
    }

    private void validasiProduk(Produk produk) throws DataTidakValidException {
        Produk pemilikSku = indeksSku.get(kunciSku(produk.getSku()));
        if (pemilikSku != null && !pemilikSku.getId().equals(produk.getId())) {
            throw new DataTidakValidException("SKU sudah dipakai oleh produk lain.");
        }
        if (daftarKategori.stream().noneMatch(kategori -> kategori.getId().equals(produk.getKategoriId()))) {
            throw new DataTidakValidException("Pilih kategori yang tersedia.");
        }
        if (daftarPemasok.stream().noneMatch(pemasok -> pemasok.getId().equals(produk.getPemasokId()))) {
            throw new DataTidakValidException("Pilih pemasok yang tersedia.");
        }
    }

    private static String kunciSku(String sku) {
        return sku.strip().toUpperCase(Locale.ROOT);
    }
}
