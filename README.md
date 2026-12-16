# Sistem Informasi Toko Komputer

Aplikasi desktop **Sistem Informasi Penjualan dan Inventaris Toko Komputer** untuk tugas PBO. Implementasi mengikuti materi Pertemuan 3–15, termasuk inheritance, polymorphism, exception, File I/O, JavaFX, FXML, dan MVC.

## Mulai membaca

1. [Ruang lingkup dan rancangan layar](docs/ruang-lingkup-dan-layar.md) — fitur, login, navigasi tab, dialog, dan pemetaan tuntutan JavaFX.
2. [Arsitektur dan model domain](docs/arsitektur.md) — hierarki `PergerakanStok`, `TokoModel`, MVC, dependency injection, dan penyimpanan.
3. [Alur proses](docs/alur-proses.md) — checkout, stok, riwayat, validasi, exception, dan log.
4. [Rencana pengerjaan](docs/rencana-pengerjaan.md) — urutan implementasi, pemetaan materi, dan checklist tuntutan tugas.
5. [Analisis materi PBO](docs/analisis-materi.md) — hasil unduhan 14 dokumen Drive dan alasan revisi rancangan.
6. [Indeks materi](materi/README.md) — daftar berkas teks hasil unduhan dari folder Drive.
7. [Progres proyek dan checklist](docs/progres-proyek.md) — status terkini, urutan tahap implementasi, serta rencana unit test untuk serah-terima.
8. [Aturan desain visual](docs/ruang-lingkup-dan-layar.md#aturan-desain-visual) — palet warna dan aturan UI.

## Menjalankan aplikasi

Di VS Code, buka folder proyek yang berisi pom.xml, lalu pilih **Jalankan UASPBO** di Run and Debug. Di IDE lain, impor proyek Maven dan jalankan kelas com.toko.Launcher. Dari terminal dengan JDK 21 atau lebih baru dan Maven, gunakan:

```bash
mvn javafx:run
```

Masuk dengan akun demo `operator` dan kata sandi `toko-demo`. Kelola pilihan form produk di tab **Kategori & Pemasok**, lalu buat produk dengan stok awal di **Katalog Produk**. Catat stok masuk atau koreksi di tab **Stok**.

Untuk penjualan, pilih barang di **POS / Checkout**, masukkan jumlah dan uang tunai dalam Rupiah tanpa pemisah, lalu pilih **Bayar dan simpan**. Struk muncul setelah transaksi tersimpan. Data toko dimuat kembali dari `data/toko-komputer.dat` dan aktivitas dicatat di `data/log-transaksi.txt`.

Tab **Riwayat** mencari transaksi berdasarkan nomor dan tanggal, lalu membuka ulang struk. **Ringkasan** menampilkan penjualan hari ini, jumlah produk, stok menipis, dan lima transaksi terbaru. Di **Laporan**, kedua tanggal yang dipilih termasuk dalam periode penjualan. Tabel stok menipis menampilkan produk aktif yang stoknya saat ini berada pada atau di bawah batas minimum.

Build menargetkan Java 21 dan JavaFX 21.0.7. Dokumen perkuliahan memakai JDK 26 sebagai acuan kelas.

## Asumsi rancangan

- Aplikasi dipakai oleh satu operator pada satu komputer dengan akun demo lokal. Jaringan, database, dan integrasi pembayaran berada di luar cakupan.
- Antarmuka berupa aplikasi desktop JavaFX dengan FXML dan controller.
- Alat: NetBeans 31, JDK 26, dan JavaFX SDK 26. Build memakai Maven agar dependensi JavaFX mudah dijalankan; proyek tetap bisa dibuka di NetBeans.
- Penyimpanan memakai Java File I/O: satu berkas serialisasi untuk data dan satu berkas teks untuk log.
- Seluruh materi kuliah sudah diunduh dan dibaca. Isi mentahnya ada di [`materi/`](materi/README.md).

## Konstruksi OOP yang dipakai

| Konsep | Penerapan |
|---|---|
| Encapsulation | Semua field `private`; getter/setter dengan validasi; daftar read-only. |
| Inheritance | `PergerakanStok` abstract → `StokAwal`, `StokMasuk`, `PenjualanStok`, `PenyesuaianStok`. |
| Polymorphism | `List<PergerakanStok>` dan loop `deskripsi()` dengan dynamic binding. |
| Abstract/interface | `PergerakanStok` abstract; `DapatDihitung` + `DapatDitampilkan`; multiple implements. |
| Exception | Empat custom exception, `throw`/`throws`, `try-catch-finally`. |
| Collection | `ArrayList` untuk daftar; `HashMap` untuk indeks SKU dan ID penjualan. |
| Relasi object | Composition `Penjualan`–`ItemPenjualan`, aggregation `TokoModel`, association saat checkout. |
| File I/O | Serialization `ObjectOutputStream`/`ObjectInputStream` + log teks `FileWriter`/`Scanner`. |
| JavaFX | Scene login, dashboard, dan form produk, empat layout, FXML, `@FXML`, `initialize()`, event, validasi, Alert/Dialog. |
| MVC | Paket `model`/`view`/`controller`; model bebas `javafx.*`; controller bebas File I/O; dependency injection. |
| Kualitas | Unit test model, tabel uji UI, Javadoc, README, dan riwayat Git. |

## Skenario demonstrasi

Gunakan salinan data toko untuk demonstrasi agar transaksi contoh terpisah dari data yang sedang dipakai.

1. Masuk dengan akun demo. Di **Katalog Produk**, buat produk dengan SKU yang belum dipakai, harga Rp100.000, stok awal 5, dan stok minimum 4.
2. Jual 2 unit di **POS / Checkout**. Coba dulu uang tunai Rp100.000 untuk melihat penolakan, lalu masukkan Rp250.000. Struk menunjukkan total Rp200.000 dan kembalian Rp50.000. Tab **Stok** mencatat pengurangan 2 unit dan sisa 3.
3. Ubah nama dan harga produk, tutup aplikasi, lalu buka kembali. Cari nomor transaksi di **Riwayat** dan pilih **Buka struk**. Struk tetap menampilkan nama dan harga saat penjualan.
4. Pilih tanggal penjualan di **Laporan** untuk melihat kontribusi transaksi pada total pendapatan dan unit terjual. Periksa stok menipis dan transaksi terbaru di **Ringkasan**.

Jalankan `mvn test` untuk pemeriksaan otomatis model, penyimpanan, dan laporan. [Skenario penerimaan lengkap](docs/rencana-pengerjaan.md#skenario-uji-penerimaan-demonstrasi)
