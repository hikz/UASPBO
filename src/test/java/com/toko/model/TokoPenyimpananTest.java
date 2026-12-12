package com.toko.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TokoPenyimpananTest {
    @TempDir Path sementara;

    @Test
    void muatUlangMempertahankanKatalogRiwayatDanSnapshotStruk() throws Exception {
        TokoModel toko = buatToko(sementara);
        Kategori kategori = toko.tambahKategori("Aksesori");
        Pemasok pemasok = toko.tambahPemasok("Mitra Uji", "mitra@example.com");
        Produk produk = toko.tambahProduk("MS-01", "Mouse", kategori.getId(), pemasok.getId(), 100, 5, 0, true);
        Penjualan awal = toko.checkout(List.of(new ItemKeranjang(produk.getId(), 2)), 250);
        toko.ubahProduk(produk.getId(), "MS-02", "Mouse Baru", kategori.getId(), pemasok.getId(), 150, 0, true);

        TokoModel dimuat = new TokoModel(List.of(), List.of(), sementara);
        dimuat.muatDariFile();
        Produk katalog = dimuat.cariProduk(" ms-02 ");
        assertEquals("Aksesori", dimuat.getDaftarKategori().getLast().getNama());
        assertEquals("Mitra Uji", dimuat.getDaftarPemasok().getLast().getNama());
        assertEquals(kategori.getId(), katalog.getKategoriId());
        assertEquals(pemasok.getId(), katalog.getPemasokId());
        assertEquals(3, katalog.getStok());
        assertEquals("Mouse Baru", katalog.getNama());
        assertThrows(ProdukTidakDitemukanException.class, () -> dimuat.cariProduk("MS-01"));

        assertEquals(1, dimuat.getDaftarPenjualan().size());
        Penjualan penjualan = dimuat.getDaftarPenjualan().getFirst();
        ItemPenjualan item = penjualan.getDaftarItem().getFirst();
        assertAll(
                () -> assertEquals(awal.getId(), penjualan.getId()),
                () -> assertEquals("MS-01", item.getSkuSnapshot()),
                () -> assertEquals("Mouse", item.getNamaSnapshot()),
                () -> assertEquals(100, item.getHargaSatuanSnapshot()),
                () -> assertEquals(2, item.getKuantitas()),
                () -> assertEquals(200, penjualan.getTotal()),
                () -> assertEquals(50, penjualan.getKembalian()));
        assertEquals(2, dimuat.getRiwayatPergerakan().size());
        PenjualanStok pergerakan = assertInstanceOf(PenjualanStok.class, dimuat.getRiwayatPergerakan().getLast());
        assertEquals(penjualan.getId(), pergerakan.getPenjualanId());
        assertEquals(3, pergerakan.getStokSesudah());

        Penjualan berikutnya = dimuat.checkout(List.of(new ItemKeranjang(katalog.getId(), 1)), 150);
        assertNotEquals(awal.getId(), berikutnya.getId());
        assertEquals(150, berikutnya.getTotal());
    }

    @Test
    void gagalMembuatBerkasPertamaMembatalkanProdukDanStokAwal() throws Exception {
        Path penghalang = Files.writeString(sementara.resolve("data"), "bukan folder");
        TokoModel toko = buatToko(penghalang);

        assertThrows(IOException.class, () -> tambahProduk(toko));

        assertTrue(toko.getDaftarProduk().isEmpty());
        assertTrue(toko.getRiwayatPergerakan().isEmpty());
        assertThrows(ProdukTidakDitemukanException.class, () -> toko.cariProduk("MS-01"));
        assertEquals("bukan folder", Files.readString(penghalang));
    }

    @Test
    void gagalSimpanSaatCheckoutMemulihkanStokTransaksiDanRiwayatTanpaMenulisLog() throws Exception {
        TokoModel toko = buatToko(sementara);
        Produk awal = tambahProduk(toko);
        Path data = sementara.resolve("toko-komputer.dat");
        Path log = sementara.resolve("log-transaksi.txt");
        byte[] logSebelum = Files.readAllBytes(log);
        Path simpanan = Files.move(data, sementara.resolve("simpan-sebelum.dat"));
        // Target berupa folder berisi file agar penggantian gagal di berbagai sistem berkas.
        Files.createDirectory(data);
        Files.writeString(data.resolve("penghalang.txt"), "penghalang");

        assertThrows(IOException.class, () -> toko.checkout(List.of(new ItemKeranjang(awal.getId(), 2)), 250));

        assertEquals(5, toko.cariProduk("MS-01").getStok());
        assertTrue(toko.getDaftarPenjualan().isEmpty());
        assertEquals(1, toko.getRiwayatPergerakan().size());
        assertArrayEquals(logSebelum, Files.readAllBytes(log));
        try (Stream<Path> berkas = Files.list(sementara)) {
            assertFalse(berkas.anyMatch(path -> path.getFileName().toString().endsWith(".tmp")));
        }

        Files.delete(data.resolve("penghalang.txt"));
        Files.delete(data);
        Files.move(simpanan, data);
        TokoModel dimuat = buatToko(sementara);
        dimuat.muatDariFile();
        assertEquals(5, dimuat.cariProduk("MS-01").getStok());
        assertTrue(dimuat.getDaftarPenjualan().isEmpty());
        assertEquals(1, dimuat.checkout(List.of(new ItemKeranjang(awal.getId(), 2)), 250).getDaftarItem().size());
    }

    @Test
    void gagalMenulisLogTetapMenyimpanTransaksiDanMenampilkanPeringatan() throws Exception {
        TokoModel toko = buatToko(sementara);
        Produk awal = tambahProduk(toko);
        Path log = sementara.resolve("log-transaksi.txt");
        Files.delete(log);
        Files.createDirectory(log);

        Penjualan penjualan = toko.checkout(List.of(new ItemKeranjang(awal.getId(), 2)), 250);

        assertNotNull(toko.getPeringatanLog());
        TokoModel dimuat = buatToko(sementara);
        dimuat.muatDariFile();
        assertEquals(3, dimuat.cariProduk("MS-01").getStok());
        assertEquals(1, dimuat.getDaftarPenjualan().size());
        assertEquals(penjualan.getId(), dimuat.getDaftarPenjualan().getFirst().getId());
    }

    @Test
    void berkasRusakDilaporkanDanTidakDitimpa() throws Exception {
        Path data = Files.writeString(sementara.resolve("toko-komputer.dat"), "bukan berkas serialisasi");
        TokoModel toko = buatToko(sementara);

        assertThrows(IOException.class, toko::muatDariFile);

        assertEquals("bukan berkas serialisasi", Files.readString(data));
        assertTrue(toko.getDaftarProduk().isEmpty());
    }

    private static TokoModel buatToko(Path folder) {
        return new TokoModel(List.of(new Kategori("periferal", "Periferal")),
                List.of(new Pemasok("pemasok", "Pemasok Uji")), folder);
    }

    private static Produk tambahProduk(TokoModel toko) throws DataTidakValidException, IOException {
        return toko.tambahProduk("MS-01", "Mouse", "periferal", "pemasok", 100, 5, 0, true);
    }
}
