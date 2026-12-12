package com.toko.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.PembayaranKurangException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import com.toko.model.exception.StokTidakCukupException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TokoModelTest {
    @TempDir Path direktoriData;

    private TokoModel toko;

    @BeforeEach
    void siapkanModel() {
        toko = new TokoModel(List.of(new Kategori("periferal", "Periferal")),
                List.of(new Pemasok("pemasok", "Pemasok Uji")), direktoriData);
    }

    @Test
    void tolakHargaNegatifTanpaMenambahProdukAtauRiwayat() {
        assertThrows(DataTidakValidException.class, () -> tambahProduk("MS-01", -1, 5));
        assertTrue(toko.getDaftarProduk().isEmpty());
        assertTrue(toko.getRiwayatPergerakan().isEmpty());
    }

    @Test
    void tolakSkuDuplikatMeskiHurufDanSpasiBerbeda() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);

        assertThrows(DataTidakValidException.class, () -> tambahProduk(" ms-01 ", 200, 8));
        assertEquals(List.of(awal), toko.getDaftarProduk());
        assertEquals(awal.getId(), toko.cariProduk(" ms-01 ").getId());
        assertEquals(1, toko.getRiwayatPergerakan().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    void catatStokAwalSekaliMeskiProdukDiubah(int stokAwal) throws Exception {
        Produk awal = tambahProduk("MS-01", 100, stokAwal);

        toko.ubahProduk(awal.getId(), "MS-02", "Mouse Baru", "periferal", "pemasok", 150, 1, true);

        assertThrows(ProdukTidakDitemukanException.class, () -> toko.cariProduk("MS-01"));
        assertEquals(stokAwal, toko.cariProduk("MS-02").getStok());
        assertEquals(1, toko.getRiwayatPergerakan().size());
        StokAwal catatan = assertInstanceOf(StokAwal.class, toko.getRiwayatPergerakan().getFirst());
        assertAll(
                () -> assertEquals(awal.getId(), catatan.getProdukId()),
                () -> assertEquals("MS-01", catatan.getSkuProduk()),
                () -> assertEquals(0, catatan.getStokSebelum()),
                () -> assertEquals(stokAwal, catatan.getStokSesudah()));
    }

    @Test
    void namaKategoriDanPemasokUnikTanpaMembedakanHurufBesar() {
        assertThrows(DataTidakValidException.class, () -> toko.tambahKategori(" periferal "));
        assertThrows(DataTidakValidException.class, () -> toko.tambahPemasok("pemasok uji", ""));
        assertEquals(1, toko.getDaftarKategori().size());
        assertEquals(1, toko.getDaftarPemasok().size());
    }

    @Test
    void ubahNamaReferensiMempertahankanIdDanCegahHapusSelamaDipakai() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);
        Kategori kategori = toko.ubahKategori("periferal", "Aksesori");
        Pemasok pemasok = toko.ubahPemasok("pemasok", "Pemasok Utama", " kontak@example.com ");
        toko.nonaktifkanProduk(awal.getId());

        assertAll(
                () -> assertEquals(awal.getKategoriId(), kategori.getId()),
                () -> assertEquals(awal.getPemasokId(), pemasok.getId()),
                () -> assertEquals("Aksesori", kategori.getNama()),
                () -> assertEquals("kontak@example.com", pemasok.getKontak()),
                () -> assertThrows(DataTidakValidException.class, () -> toko.hapusKategori(kategori.getId())),
                () -> assertThrows(DataTidakValidException.class, () -> toko.hapusPemasok(pemasok.getId())));
        assertEquals(List.of(kategori), toko.getDaftarKategori());
        assertEquals(List.of(pemasok), toko.getDaftarPemasok());
    }

    @Test
    void hapusKategoriDanPemasokYangTidakDipakai() throws Exception {
        Kategori kosong = toko.tambahKategori("Penyimpanan");
        Pemasok kosongPemasok = toko.tambahPemasok("Pemasok Cadangan", "");

        toko.hapusKategori(kosong.getId());
        toko.hapusPemasok(kosongPemasok.getId());

        assertEquals(List.of("periferal"), toko.getDaftarKategori().stream().map(Kategori::getId).toList());
        assertEquals(List.of("pemasok"), toko.getDaftarPemasok().stream().map(Pemasok::getId).toList());
    }

    @Test
    void stokMasukDanPenyesuaianMencatatPergerakanYangBerbeda() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);
        toko.tambahStok(awal.getId(), 3);
        toko.sesuaikanStok(awal.getId(), -2, " Hasil hitung ulang ");

        List<PergerakanStok> riwayat = toko.getRiwayatPergerakan();
        assertEquals(List.of("Stok awal", "Stok masuk", "Penyesuaian stok"),
                riwayat.stream().map(PergerakanStok::deskripsi).toList());
        StokMasuk masuk = assertInstanceOf(StokMasuk.class, riwayat.get(1));
        PenyesuaianStok koreksi = assertInstanceOf(PenyesuaianStok.class, riwayat.get(2));
        assertAll(
                () -> assertEquals(5, masuk.getStokSebelum()),
                () -> assertEquals(8, masuk.getStokSesudah()),
                () -> assertEquals(8, koreksi.getStokSebelum()),
                () -> assertEquals(6, koreksi.getStokSesudah()),
                () -> assertEquals("Hasil hitung ulang", koreksi.getAlasan()),
                () -> assertEquals(-2, ((DapatDihitung) koreksi).hitungDampakStok()),
                () -> assertTrue(((DapatDitampilkan) koreksi).teksRingkasan().contains("Hasil hitung ulang")),
                () -> assertEquals(6, toko.cariProduk("MS-01").getStok()));
    }

    @Test
    void tolakPenyesuaianYangMembuatStokNegatif() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 2);

        assertThrows(StokTidakCukupException.class, () -> toko.sesuaikanStok(awal.getId(), -3, "Koreksi"));
        assertEquals(2, toko.cariProduk("MS-01").getStok());
        assertEquals(1, toko.getRiwayatPergerakan().size());
    }

    @Test
    void tolakStokMasukNolDanPenyesuaianTanpaAlasan() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);

        assertThrows(DataTidakValidException.class, () -> toko.tambahStok(awal.getId(), 0));
        assertThrows(DataTidakValidException.class, () -> toko.sesuaikanStok(awal.getId(), -2, " "));
        assertEquals(5, toko.cariProduk("MS-01").getStok());
        assertEquals(1, toko.getRiwayatPergerakan().size());
    }

    @Test
    void checkoutMenggabungkanItemDanMencatatPenguranganSetiapProduk() throws Exception {
        Produk mouse = tambahProduk("MS-01", 100, 5);
        Produk kabel = tambahProduk("KB-01", 150, 4);

        Penjualan penjualan = toko.checkout(List.of(new ItemKeranjang(mouse.getId(), 1),
                new ItemKeranjang(kabel.getId(), 1), new ItemKeranjang(mouse.getId(), 1)), 400);

        assertAll(
                () -> assertEquals(350, penjualan.getTotal()),
                () -> assertEquals(400, penjualan.getUangDiterima()),
                () -> assertEquals(50, penjualan.getKembalian()),
                () -> assertEquals(2, penjualan.getDaftarItem().size()),
                () -> assertEquals(List.of(penjualan), toko.getDaftarPenjualan()),
                () -> assertEquals(3, toko.cariProduk("MS-01").getStok()),
                () -> assertEquals(3, toko.cariProduk("KB-01").getStok()));
        List<PergerakanStok> riwayat = toko.getRiwayatPergerakan();
        assertEquals(4, riwayat.size());
        PenjualanStok stokMouse = assertInstanceOf(PenjualanStok.class, riwayat.get(2));
        PenjualanStok stokKabel = assertInstanceOf(PenjualanStok.class, riwayat.get(3));
        assertEquals(-2, stokMouse.jumlahBertanda());
        assertEquals(-1, stokKabel.jumlahBertanda());
        assertEquals(penjualan.getId(), stokMouse.getPenjualanId());
        assertEquals(penjualan.getId(), stokKabel.getPenjualanId());
    }

    @Test
    void keranjangKosongDitolak() {
        assertThrows(DataTidakValidException.class, () -> toko.checkout(List.of(), 100));
        assertTrue(toko.getDaftarPenjualan().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void kuantitasCheckoutHarusPositif(int kuantitas) throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);
        assertThrows(DataTidakValidException.class,
                () -> toko.checkout(List.of(new ItemKeranjang(awal.getId(), kuantitas)), 200));
        periksaCheckoutDitolak(awal);
    }

    @Test
    void checkoutGagalJikaSalahSatuProdukKehabisanStok() throws Exception {
        Produk tersedia = tambahProduk("MS-01", 100, 5);
        Produk hampirHabis = tambahProduk("KB-01", 100, 1);

        assertThrows(StokTidakCukupException.class, () -> toko.checkout(List.of(
                new ItemKeranjang(tersedia.getId(), 2), new ItemKeranjang(hampirHabis.getId(), 2)), 500));
        periksaCheckoutDitolak(tersedia, hampirHabis);
    }

    @Test
    void checkoutMemeriksaJumlahGabunganProdukYangSama() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);

        assertThrows(StokTidakCukupException.class, () -> toko.checkout(List.of(
                new ItemKeranjang(awal.getId(), 3), new ItemKeranjang(awal.getId(), 3)), 700));
        periksaCheckoutDitolak(awal);
    }

    @Test
    void uangKurangTidakMengubahStokAtauMencatatPenjualan() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);

        assertThrows(PembayaranKurangException.class,
                () -> toko.checkout(List.of(new ItemKeranjang(awal.getId(), 2)), 100));
        periksaCheckoutDitolak(awal);
    }

    @Test
    void produkNonaktifTidakBisaDijual() throws Exception {
        Produk awal = tambahProduk("MS-01", 100, 5);
        toko.nonaktifkanProduk(awal.getId());

        assertFalse(toko.cariProduk("MS-01").isAktif());
        assertTrue(toko.cariProduk("MS-01", true).isEmpty());
        assertThrows(DataTidakValidException.class,
                () -> toko.checkout(List.of(new ItemKeranjang(awal.getId(), 1)), 100));
        periksaCheckoutDitolak(awal);
    }

    @Test
    void subtotalDanTotalYangMelebihiBatasRupiahDitolak() throws Exception {
        Produk mahal = tambahProduk("MS-01", Long.MAX_VALUE, 5);
        Produk murah = tambahProduk("KB-01", 1, 2);

        assertThrows(DataTidakValidException.class,
                () -> toko.checkout(List.of(new ItemKeranjang(mahal.getId(), 2)), Long.MAX_VALUE));
        assertThrows(DataTidakValidException.class, () -> toko.checkout(List.of(
                new ItemKeranjang(mahal.getId(), 1), new ItemKeranjang(murah.getId(), 1)), Long.MAX_VALUE));
        periksaCheckoutDitolak(mahal, murah);
    }

    private Produk tambahProduk(String sku, long harga, int stok) throws DataTidakValidException, IOException {
        return toko.tambahProduk(sku, "Produk " + sku, "periferal", "pemasok", harga, stok, 0, true);
    }

    private void periksaCheckoutDitolak(Produk... awal) throws ProdukTidakDitemukanException {
        assertTrue(toko.getDaftarPenjualan().isEmpty());
        assertEquals(awal.length, toko.getRiwayatPergerakan().size());
        for (Produk produk : awal) {
            assertEquals(produk.getStok(), toko.cariProduk(produk.getSku()).getStok(), produk.getSku());
        }
    }
}
