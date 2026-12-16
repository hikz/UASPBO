package com.toko.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toko.model.exception.DataTidakValidException;
import java.math.BigInteger;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LaporanPenjualanTest {
    @TempDir Path direktoriData;

    private TokoModel model;

    @BeforeEach
    void siapkanToko() {
        model = new TokoModel(List.of(new Kategori("periferal", "Periferal")),
                List.of(new Pemasok("pemasok", "Pemasok Uji")), direktoriData);
    }

    @Test
    void riwayatMencariNomorDanMenyertakanKeduaTanggalBatas() throws Exception {
        Produk mouse = model.tambahProduk("MS-01", "Mouse", "periferal", "pemasok", 100, 8, 2, true);
        Penjualan pertama = jual(mouse, 1, 100);
        Penjualan kedua = jual(mouse, 2, 200);
        LocalDate hariPertama = pertama.getWaktu().toLocalDate();
        LocalDate hariKedua = kedua.getWaktu().toLocalDate();

        assertAll(
                () -> assertEquals(List.of(kedua, pertama), model.cariPenjualan(null, hariPertama, hariKedua)),
                () -> assertEquals(List.of(pertama), model.cariPenjualan(" pj-0001 ", null, hariPertama)),
                () -> assertEquals(List.of(kedua), model.cariPenjualan("0002", hariKedua, null)),
                () -> assertTrue(model.cariPenjualan(null, null, hariPertama.minusDays(1)).isEmpty()),
                () -> assertTrue(model.cariPenjualan(null, hariKedua.plusDays(1), null).isEmpty()),
                () -> assertEquals(List.of(kedua), model.transaksiTerbaru(1)));
    }

    @Test
    void laporanMenghitungTransaksiPendapatanDanJumlahUnit() throws Exception {
        Produk mouse = model.tambahProduk("MS-01", "Mouse", "periferal", "pemasok", 100, 8, 2, true);
        Penjualan pertama = jual(mouse, 2, 250);
        Penjualan kedua = jual(mouse, 3, 500);
        LocalDate hariPertama = pertama.getWaktu().toLocalDate();
        LocalDate hariKedua = kedua.getWaktu().toLocalDate();

        assertEquals(new LaporanPenjualan(2, BigInteger.valueOf(500), 5),
                model.buatLaporanPenjualan(hariPertama, hariKedua));
        assertEquals(new LaporanPenjualan(0, BigInteger.ZERO, 0),
                model.buatLaporanPenjualan(hariKedua.plusDays(1), hariKedua.plusDays(2)));
        LaporanPenjualan laporanHariPertama = hariPertama.equals(hariKedua)
                ? new LaporanPenjualan(2, BigInteger.valueOf(500), 5)
                : new LaporanPenjualan(1, BigInteger.valueOf(200), 2);
        assertEquals(laporanHariPertama, model.ringkasanPenjualanHari(hariPertama));
    }

    @Test
    void laporanMenolakPeriodeYangKosongAtauTerbalik() {
        LocalDate hari = LocalDate.of(2026, 12, 16);

        assertAll(
                () -> assertThrows(DataTidakValidException.class, () -> model.buatLaporanPenjualan(null, hari)),
                () -> assertThrows(DataTidakValidException.class, () -> model.buatLaporanPenjualan(hari, null)),
                () -> assertThrows(DataTidakValidException.class,
                        () -> model.buatLaporanPenjualan(hari, hari.minusDays(1))),
                () -> assertThrows(DataTidakValidException.class,
                        () -> model.cariPenjualan("", hari, hari.minusDays(1))));
    }

    @Test
    void pendapatanTetapTepatJikaMelebihiBatasTotalSatuTransaksi() throws Exception {
        Produk mouse = model.tambahProduk("MS-01", "Mouse", "periferal", "pemasok", Long.MAX_VALUE, 5, 2, true);
        Penjualan pertama = jual(mouse, 1, Long.MAX_VALUE);
        Penjualan kedua = jual(mouse, 1, Long.MAX_VALUE);

        LaporanPenjualan laporan = model.buatLaporanPenjualan(
                pertama.getWaktu().toLocalDate(), kedua.getWaktu().toLocalDate());

        assertEquals(BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.valueOf(Long.MAX_VALUE)), laporan.pendapatan());
    }

    @Test
    void stokMenipisMemuatProdukAktifPadaAtauDiBawahBatasMinimum() throws Exception {
        Produk batas = model.tambahProduk("BATAS", "Batas", "periferal", "pemasok", 100, 3, 3, true);
        model.tambahProduk("RENDAH", "Rendah", "periferal", "pemasok", 100, 1, 3, true);
        model.tambahProduk("AMAN", "Aman", "periferal", "pemasok", 100, 4, 3, true);
        model.tambahProduk("NONAKTIF", "Nonaktif", "periferal", "pemasok", 100, 0, 3, false);

        assertEquals(List.of("RENDAH", "BATAS"), model.getProdukStokMenipis().stream().map(Produk::getSku).toList());

        model.tambahStok(batas.getId(), 1);
        assertEquals(List.of("RENDAH"), model.getProdukStokMenipis().stream().map(Produk::getSku).toList());
    }

    private Penjualan jual(Produk produk, int jumlah, long tunai) throws Exception {
        return model.checkout(List.of(new ItemKeranjang(produk.getId(), jumlah)), tunai);
    }
}
