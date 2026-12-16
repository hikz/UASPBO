package com.toko.model;

import com.toko.model.exception.DataTidakValidException;
import com.toko.model.exception.PembayaranKurangException;
import com.toko.model.exception.ProdukTidakDitemukanException;
import com.toko.model.exception.StokTidakCukupException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

/** Mengelola katalog, stok, penjualan, dan penyimpanan lokal. */
public class TokoModel implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String NAMA_DATA = "toko-komputer.dat";
    private static final String NAMA_LOG = "log-transaksi.txt";

    private final transient Path direktoriData;
    private transient Map<String, Produk> indeksSku = new HashMap<>();
    private transient String peringatanLog;
    private List<Produk> daftarProduk = new ArrayList<>();
    private List<PergerakanStok> daftarPergerakan = new ArrayList<>();
    private List<Penjualan> daftarPenjualan = new ArrayList<>();
    private List<Kategori> daftarKategori;
    private List<Pemasok> daftarPemasok;

    public TokoModel(List<Kategori> daftarKategori, List<Pemasok> daftarPemasok) {
        this(daftarKategori, daftarPemasok, Path.of("data"));
    }

    public TokoModel(List<Kategori> daftarKategori, List<Pemasok> daftarPemasok, Path direktoriData) {
        this.daftarKategori = new ArrayList<>(daftarKategori);
        this.daftarPemasok = new ArrayList<>(daftarPemasok);
        this.direktoriData = direktoriData.toAbsolutePath();
    }

    public List<Produk> getDaftarProduk() {
        return List.copyOf(daftarProduk);
    }

    public List<Kategori> getDaftarKategori() {
        return List.copyOf(daftarKategori);
    }

    public List<Pemasok> getDaftarPemasok() {
        return List.copyOf(daftarPemasok);
    }

    public List<PergerakanStok> getRiwayatPergerakan() {
        return List.copyOf(daftarPergerakan);
    }

    public List<Penjualan> getDaftarPenjualan() {
        return List.copyOf(daftarPenjualan);
    }

    /** Kedua tanggal, jika diisi, termasuk dalam hasil pencarian. */
    public List<Penjualan> cariPenjualan(String nomor, LocalDate awal, LocalDate akhir)
            throws DataTidakValidException {
        if (awal != null && akhir != null && awal.isAfter(akhir)) {
            throw new DataTidakValidException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        String kataKunci = nomor == null ? "" : nomor.strip().toUpperCase(Locale.ROOT);
        return dalamPeriode(awal, akhir)
                .filter(penjualan -> penjualan.getId().toUpperCase(Locale.ROOT).contains(kataKunci))
                .sorted(Comparator.comparing(Penjualan::getWaktu).reversed())
                .toList();
    }

    public List<Penjualan> transaksiTerbaru(int batas) {
        return daftarPenjualan.reversed().stream()
                .sorted(Comparator.comparing(Penjualan::getWaktu).reversed())
                .limit(batas)
                .toList();
    }

    public LaporanPenjualan ringkasanPenjualanHari(LocalDate hari) {
        return LaporanPenjualan.dari(dalamPeriode(hari, hari).toList());
    }

    public LaporanPenjualan buatLaporanPenjualan(LocalDate awal, LocalDate akhir) throws DataTidakValidException {
        if (awal == null || akhir == null) {
            throw new DataTidakValidException("Pilih tanggal awal dan akhir.");
        }
        if (awal.isAfter(akhir)) {
            throw new DataTidakValidException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        return LaporanPenjualan.dari(dalamPeriode(awal, akhir).toList());
    }

    private Stream<Penjualan> dalamPeriode(LocalDate awal, LocalDate akhir) {
        return daftarPenjualan.reversed().stream().filter(penjualan -> {
            LocalDate tanggal = penjualan.getWaktu().toLocalDate();
            return (awal == null || !tanggal.isBefore(awal)) && (akhir == null || !tanggal.isAfter(akhir));
        });
    }

    public List<Produk> getProdukStokMenipis() {
        return daftarProduk.stream()
                .filter(produk -> produk.isAktif() && produk.getStok() <= produk.getStokMinimum())
                .sorted(Comparator.comparingInt(Produk::getStok).thenComparing(Produk::getSku))
                .toList();
    }

    public String getPeringatanLog() {
        return peringatanLog;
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

    public Kategori tambahKategori(String nama) throws DataTidakValidException, IOException {
        Kategori kategori = buatKategori(UUID.randomUUID().toString(), nama);
        simpanPerubahan(() -> daftarKategori.add(kategori), "KATEGORI", "Tambah " + kategori.getNama());
        return kategori;
    }

    public Kategori ubahKategori(String id, String nama) throws DataTidakValidException, IOException {
        Kategori lama = cariKategori(id);
        Kategori kategori = buatKategori(id, nama);
        simpanPerubahan(() -> daftarKategori.set(daftarKategori.indexOf(lama), kategori), "KATEGORI",
                "Ubah " + lama.getNama() + " menjadi " + kategori.getNama());
        return kategori;
    }

    public void hapusKategori(String id) throws DataTidakValidException, IOException {
        Kategori kategori = cariKategori(id);
        if (daftarProduk.stream().anyMatch(produk -> id.equals(produk.getKategoriId()))) {
            throw new DataTidakValidException("Kategori masih dipakai produk. Ubah kategori produk sebelum menghapusnya.");
        }
        simpanPerubahan(() -> daftarKategori.remove(kategori), "KATEGORI", "Hapus " + kategori.getNama());
    }

    private Kategori cariKategori(String id) throws DataTidakValidException {
        return daftarKategori.stream().filter(kategori -> kategori.getId().equals(id)).findFirst()
                .orElseThrow(() -> new DataTidakValidException("Kategori tidak ditemukan."));
    }

    private Kategori buatKategori(String id, String nama) throws DataTidakValidException {
        String namaBersih = namaReferensi(nama, "kategori");
        if (daftarKategori.stream().anyMatch(kategori -> !kategori.getId().equals(id)
                && kategori.getNama().equalsIgnoreCase(namaBersih))) {
            throw new DataTidakValidException("Nama kategori sudah dipakai.");
        }
        return new Kategori(id, namaBersih);
    }

    public Pemasok tambahPemasok(String nama, String kontak) throws DataTidakValidException, IOException {
        Pemasok pemasok = buatPemasok(UUID.randomUUID().toString(), nama, kontak);
        simpanPerubahan(() -> daftarPemasok.add(pemasok), "PEMASOK", "Tambah " + pemasok.getNama());
        return pemasok;
    }

    public Pemasok ubahPemasok(String id, String nama, String kontak) throws DataTidakValidException, IOException {
        Pemasok lama = cariPemasok(id);
        Pemasok pemasok = buatPemasok(id, nama, kontak);
        simpanPerubahan(() -> daftarPemasok.set(daftarPemasok.indexOf(lama), pemasok), "PEMASOK",
                "Ubah " + lama.getNama() + " menjadi " + pemasok.getNama());
        return pemasok;
    }

    public void hapusPemasok(String id) throws DataTidakValidException, IOException {
        Pemasok pemasok = cariPemasok(id);
        if (daftarProduk.stream().anyMatch(produk -> id.equals(produk.getPemasokId()))) {
            throw new DataTidakValidException("Pemasok masih dipakai produk. Ubah pemasok produk sebelum menghapusnya.");
        }
        simpanPerubahan(() -> daftarPemasok.remove(pemasok), "PEMASOK", "Hapus " + pemasok.getNama());
    }

    private Pemasok cariPemasok(String id) throws DataTidakValidException {
        return daftarPemasok.stream().filter(pemasok -> pemasok.getId().equals(id)).findFirst()
                .orElseThrow(() -> new DataTidakValidException("Pemasok tidak ditemukan."));
    }

    private Pemasok buatPemasok(String id, String nama, String kontak) throws DataTidakValidException {
        String namaBersih = namaReferensi(nama, "pemasok");
        if (daftarPemasok.stream().anyMatch(pemasok -> !pemasok.getId().equals(id)
                && pemasok.getNama().equalsIgnoreCase(namaBersih))) {
            throw new DataTidakValidException("Nama pemasok sudah dipakai.");
        }
        return new Pemasok(id, namaBersih, kontak == null ? "" : kontak.strip());
    }

    private static String namaReferensi(String nama, String jenis) throws DataTidakValidException {
        if (nama == null || nama.isBlank()) {
            throw new DataTidakValidException("Nama " + jenis + " wajib diisi.");
        }
        return nama.strip();
    }

    public Produk tambahProduk(String sku, String nama, String kategoriId, String pemasokId,
            long hargaJual, int stokAwal, int stokMinimum, boolean aktif)
            throws DataTidakValidException, IOException {
        Produk produk = new Produk(UUID.randomUUID().toString(), sku, nama, kategoriId, pemasokId,
                hargaJual, stokAwal, stokMinimum, aktif);
        validasiProduk(produk);
        StokAwal pergerakan = new StokAwal(produk);
        simpanPerubahan(() -> {
            daftarProduk.add(produk);
            indeksSku.put(kunciSku(produk.getSku()), produk);
            daftarPergerakan.add(pergerakan);
        }, "PRODUK", "Tambah produk SKU=" + produk.getSku() + " stok awal=" + stokAwal);
        return produk;
    }

    public Produk ubahProduk(String id, String sku, String nama, String kategoriId, String pemasokId,
            long hargaJual, int stokMinimum, boolean aktif)
            throws ProdukTidakDitemukanException, DataTidakValidException, IOException {
        Produk lama = cariProdukBerdasarkanId(id);
        Produk produk = new Produk(id, sku, nama, kategoriId, pemasokId,
                hargaJual, lama.getStok(), stokMinimum, aktif);
        validasiProduk(produk);
        simpanPerubahan(() -> gantiProduk(lama, produk), "PRODUK",
                "Ubah produk SKU=" + lama.getSku() + " menjadi " + produk.getSku());
        return produk;
    }

    public void nonaktifkanProduk(String id)
            throws ProdukTidakDitemukanException, DataTidakValidException, IOException {
        Produk lama = cariProdukBerdasarkanId(id);
        if (!lama.isAktif()) {
            return;
        }
        Produk produk = new Produk(id, lama.getSku(), lama.getNama(), lama.getKategoriId(),
                lama.getPemasokId(), lama.getHargaJual(), lama.getStok(), lama.getStokMinimum(), false);
        simpanPerubahan(() -> gantiProduk(lama, produk), "PRODUK", "Nonaktifkan SKU=" + lama.getSku());
    }

    public void tambahStok(String produkId, int jumlah)
            throws ProdukTidakDitemukanException, DataTidakValidException, IOException {
        tambahStok(produkId, jumlah, "Pembelian");
    }

    public void tambahStok(String produkId, int jumlah, String alasan)
            throws ProdukTidakDitemukanException, DataTidakValidException, IOException {
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah stok masuk harus lebih dari nol.");
        }
        Produk produk = cariProdukBerdasarkanId(produkId);
        int stokSesudah = cekBatasAtasStok((long) produk.getStok() + jumlah);
        String catatan = alasan == null || alasan.isBlank() ? "Pembelian" : alasan.strip();
        simpanStok(produk, new StokMasuk(produk, jumlah, stokSesudah, catatan));
    }

    public void sesuaikanStok(String produkId, int perubahan, String alasan)
            throws ProdukTidakDitemukanException, DataTidakValidException, StokTidakCukupException, IOException {
        if (perubahan == 0) {
            throw new DataTidakValidException("Perubahan stok harus berbeda dari nol.");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new DataTidakValidException("Alasan penyesuaian wajib diisi.");
        }
        Produk produk = cariProdukBerdasarkanId(produkId);
        long stokSesudah = (long) produk.getStok() + perubahan;
        if (stokSesudah < 0) {
            throw new StokTidakCukupException("Penyesuaian membuat stok kurang dari nol. Stok saat ini: "
                    + produk.getStok() + ".");
        }
        simpanStok(produk, new PenyesuaianStok(produk, perubahan, cekBatasAtasStok(stokSesudah), alasan.strip()));
    }

    private static int cekBatasAtasStok(long stok) throws DataTidakValidException {
        if (stok > Integer.MAX_VALUE) {
            throw new DataTidakValidException("Stok melebihi jumlah maksimum yang dapat dicatat.");
        }
        return (int) stok;
    }

    private void simpanStok(Produk lama, PergerakanStok pergerakan) throws DataTidakValidException, IOException {
        Produk produk = produkDenganStok(lama, pergerakan.getStokSesudah());
        simpanPerubahan(() -> {
            gantiProduk(lama, produk);
            daftarPergerakan.add(pergerakan);
        }, "STOK", "%s SKU=%s (%+d) stok=%d alasan=%s".formatted(pergerakan.deskripsi(),
                produk.getSku(), pergerakan.jumlahBertanda(), produk.getStok(), pergerakan.getAlasan()));
    }

    private static Produk produkDenganStok(Produk produk, int stok) throws DataTidakValidException {
        return new Produk(produk.getId(), produk.getSku(), produk.getNama(), produk.getKategoriId(),
                produk.getPemasokId(), produk.getHargaJual(), stok, produk.getStokMinimum(), produk.isAktif());
    }

    /** Mengambil harga katalog saat ini untuk menampilkan rincian keranjang. */
    public List<ItemPenjualan> rincianKeranjang(List<ItemKeranjang> keranjang)
            throws ProdukTidakDitemukanException, DataTidakValidException {
        if (keranjang == null) {
            throw new DataTidakValidException("Keranjang tidak tersedia.");
        }
        Map<String, Integer> jumlahPerProduk = new LinkedHashMap<>();
        for (ItemKeranjang item : keranjang) {
            if (item == null || item.kuantitas() <= 0) {
                throw new DataTidakValidException("Kuantitas setiap item harus lebih dari nol.");
            }
            try {
                jumlahPerProduk.merge(item.produkId(), item.kuantitas(), Math::addExact);
            } catch (ArithmeticException exception) {
                throw new DataTidakValidException("Kuantitas gabungan produk melebihi batas.");
            }
        }
        List<ItemPenjualan> rincian = new ArrayList<>();
        for (Map.Entry<String, Integer> item : jumlahPerProduk.entrySet()) {
            rincian.add(new ItemPenjualan(cariProdukBerdasarkanId(item.getKey()), item.getValue()));
        }
        return List.copyOf(rincian);
    }

    public Penjualan checkout(List<ItemKeranjang> keranjang, long uangDiterima)
            throws ProdukTidakDitemukanException, DataTidakValidException, StokTidakCukupException,
            PembayaranKurangException, IOException {
        if (keranjang == null || keranjang.isEmpty()) {
            throw new DataTidakValidException("Keranjang masih kosong.");
        }
        if (uangDiterima < 0) {
            throw new DataTidakValidException("Uang tunai harus nol atau lebih.");
        }

        List<ItemPenjualan> rincian = rincianKeranjang(keranjang);
        Map<Produk, Produk> perubahanStok = new LinkedHashMap<>();
        for (ItemPenjualan item : rincian) {
            Produk produk = cariProdukBerdasarkanId(item.getProdukId());
            if (!produk.isAktif()) {
                throw new DataTidakValidException("Produk " + produk.getSku() + " sudah nonaktif.");
            }
            if (item.getKuantitas() > produk.getStok()) {
                throw new StokTidakCukupException(
                        "Stok " + produk.getSku() + " tidak cukup. Tersedia " + produk.getStok() + ".");
            }
            perubahanStok.put(produk, produkDenganStok(produk, produk.getStok() - item.getKuantitas()));
        }

        long total = Penjualan.hitungTotal(rincian);
        if (uangDiterima < total) {
            throw new PembayaranKurangException("Uang tunai kurang dari total transaksi.");
        }

        String id = String.format(Locale.ROOT, "PJ-%04d", daftarPenjualan.size() + 1L);
        Penjualan penjualan = new Penjualan(id, rincian, total, uangDiterima);
        simpanPerubahan(() -> {
            perubahanStok.forEach((lama, baru) -> {
                gantiProduk(lama, baru);
                daftarPergerakan.add(new PenjualanStok(lama, lama.getStok() - baru.getStok(),
                        baru.getStok(), id));
            });
            daftarPenjualan.add(penjualan);
        }, "JUAL", "Checkout " + id + " total=" + total + " item=" + rincian.size());
        return penjualan;
    }

    public void muatDariFile() throws IOException {
        InputStream input;
        try {
            input = Files.newInputStream(direktoriData.resolve(NAMA_DATA));
        } catch (NoSuchFileException exception) {
            return;
        }
        try (input; ObjectInputStream stream = new ObjectInputStream(input)) {
            stream.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "com.toko.model.*;java.util.ArrayList;java.lang.Object;java.time.Ser;java.time.LocalDateTime;!*"));
            if (!(stream.readObject() instanceof TokoModel data)
                    || data.daftarProduk == null || data.daftarPergerakan == null
                    || data.daftarKategori == null || data.daftarPemasok == null) {
                throw new IOException("Format berkas data toko tidak valid.");
            }
            Map<String, Produk> indeksBaru = bangunIndeks(data.daftarProduk);
            daftarProduk = data.daftarProduk;
            daftarPergerakan = data.daftarPergerakan;
            // Berkas dari versi katalog dan stok belum memiliki daftar penjualan.
            daftarPenjualan = data.daftarPenjualan == null ? new ArrayList<>() : data.daftarPenjualan;
            daftarKategori = data.daftarKategori;
            daftarPemasok = data.daftarPemasok;
            indeksSku = indeksBaru;
        } catch (ClassNotFoundException | RuntimeException exception) {
            throw new IOException("Format berkas data toko tidak dapat dibaca.", exception);
        }
    }

    private void simpanKeFile() throws IOException {
        Files.createDirectories(direktoriData);
        Path sementara = Files.createTempFile(direktoriData, "toko-komputer-", ".tmp");
        Path tujuan = direktoriData.resolve(NAMA_DATA);
        try {
            try (OutputStream output = Files.newOutputStream(sementara);
                    ObjectOutputStream stream = new ObjectOutputStream(output)) {
                stream.writeObject(this);
            }
            try {
                Files.move(sementara, tujuan, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(sementara);
            } catch (IOException gagalBersihkan) {
                exception.addSuppressed(gagalBersihkan);
            }
            throw exception;
        }
    }

    private void simpanPerubahan(Runnable perubahan, String jenis, String catatan) throws IOException {
        // Entri tidak dapat diubah. Riwayat dan penjualan hanya ditambah.
        List<Produk> produkSebelum = new ArrayList<>(daftarProduk);
        List<Kategori> kategoriSebelum = new ArrayList<>(daftarKategori);
        List<Pemasok> pemasokSebelum = new ArrayList<>(daftarPemasok);
        int jumlahPergerakanSebelum = daftarPergerakan.size();
        int jumlahPenjualanSebelum = daftarPenjualan.size();
        perubahan.run();
        try {
            simpanKeFile();
        } catch (IOException exception) {
            daftarProduk = produkSebelum;
            daftarKategori = kategoriSebelum;
            daftarPemasok = pemasokSebelum;
            indeksSku = bangunIndeks(daftarProduk);
            daftarPergerakan.subList(jumlahPergerakanSebelum, daftarPergerakan.size()).clear();
            daftarPenjualan.subList(jumlahPenjualanSebelum, daftarPenjualan.size()).clear();
            throw exception;
        }

        peringatanLog = null;
        try (FileWriter log = new FileWriter(direktoriData.resolve(NAMA_LOG).toFile(), StandardCharsets.UTF_8, true)) {
            String satuBaris = catatan.replaceAll("\\R", " ");
            log.write(LocalDateTime.now() + " | " + jenis + " | " + satuBaris + System.lineSeparator());
        } catch (IOException exception) {
            peringatanLog = "Data tersimpan, tetapi log aktivitas gagal ditulis.";
        }
    }

    private static Map<String, Produk> bangunIndeks(List<Produk> daftarProduk) {
        Map<String, Produk> indeks = new HashMap<>();
        for (Produk produk : daftarProduk) {
            if (indeks.put(kunciSku(produk.getSku()), produk) != null) {
                throw new IllegalArgumentException("SKU duplikat dalam data toko.");
            }
        }
        return indeks;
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
