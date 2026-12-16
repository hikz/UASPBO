# Progres Proyek Sistem Informasi Toko Komputer

Dokumen ini adalah catatan serah-terima untuk pengembang atau AI yang melanjutkan proyek. Perbarui checklist dan bagian **Posisi saat ini** setiap kali satu tahap selesai. Jangan menandai pekerjaan selesai hanya karena sudah direncanakan.

## Posisi saat ini

- **Status:** Katalog, stok, kategori dan pemasok, POS, riwayat, ringkasan, serta laporan memakai satu model dengan penyimpanan lokal.
- **Bukti yang tersedia:** kode Maven/JavaFX, 29 kasus JUnit, panduan demo di README, dan dokumen rancangan serta skenario penerimaan.
- **Sudah berfungsi:** login, katalog, perubahan stok, pengelolaan kategori dan pemasok, checkout tunai, pencarian transaksi dan buka ulang struk, ringkasan toko, serta laporan penjualan per periode. Total laporan berasal dari transaksi pada periode yang dipilih. Daftar stok menipis memakai stok produk aktif saat ini.
- **Versi lingkungan:** JDK 21 dan Maven 3.9.12 tersedia. Kerangka sementara memakai Java 21/JavaFX 21.0.7; dokumen awal menyebut JDK 26, jadi versi bisa dinaikkan setelah JDK 26 tersedia.
- **Keputusan yang sudah disepakati:** aplikasi desktop JavaFX; penyimpanan lokal tanpa database menggunakan serialisasi Java dan log teks; operasi bisnis berada di `TokoModel`; riwayat stok ditampilkan dengan polymorphism; `PenyesuaianStok` mengimplementasikan dua interface; kegagalan simpan memulihkan snapshot memori dan memakai berkas sementara.
- **Arah desain visual:** `#001524` Ink Black, `#15616D` Stormy Teal, `#FFECD1` Papaya Whip, `#FF7D00` Vivid Tangerine, dan `#78290F` Brandy. Aturan penggunaan dan kontras ada di [Ruang Lingkup dan Rancangan Layar](ruang-lingkup-dan-layar.md#aturan-desain-visual).
- **Kesiapan demo:** alur utama telah diperiksa di JavaFX dengan data sementara. Urutan demonstrasi tersedia di README.

## Checklist kondisi saat ini

- [x] Ruang lingkup dan batas aplikasi sudah didokumentasikan.
- [x] Model domain dan pemetaan materi PBO sudah dirancang.
- [x] Alur checkout, perubahan stok, dan penyimpanan sudah dirancang.
- [x] Rencana tahap implementasi sudah tersedia.
- [x] Rekomendasi revisi rollback, interface, dan polymorphism sudah diterapkan pada dokumen terkait.
- [x] Palet warna dan aturan konsistensi desain UI sudah didokumentasikan.
- [x] Struktur proyek Maven/JavaFX, file Java skeleton, FXML placeholder, stylesheet, dan test placeholder dibuat.
- [x] Kompilasi Java dan pemuatan FXML katalog/form diverifikasi.
- [x] Login awal dan validasi kredensial diverifikasi melalui smoke test JavaFX.
- [x] Navigasi diperiksa lewat automasi JavaFX dan tampilan tiga tab baru diperiksa pada ukuran 900 × 600.
- [x] Model domain dan aturan bisnis untuk katalog, stok, transaksi, serta laporan diimplementasikan.
- [x] Penyimpanan serialisasi dan log teks untuk katalog, stok, referensi, dan penjualan diimplementasikan.
- [x] FXML dan controller Katalog Produk serta Form Produk diimplementasikan.
- [x] Stok awal, stok masuk, penyesuaian dan tabel riwayat pergerakan di tab Stok diimplementasikan.
- [x] Pengelolaan kategori dan pemasok terhubung ke form produk.
- [x] POS tunai menyimpan penjualan dan pergerakan stok lalu menampilkan struk.
- [x] Riwayat penjualan, buka ulang struk, ringkasan, dan laporan terhubung ke data toko.
- [x] Unit test model, penyimpanan, dan laporan dijalankan dan lulus (29 kasus).
- [x] Skenario penerimaan utama dijalankan lewat automasi JavaFX dan panduan demo ditambahkan ke README.

## Urutan pengerjaan lurus

Kerjakan tahap secara berurutan. Jangan mulai tahap berikutnya sebelum kriteria selesai tahap aktif terpenuhi. Jika ditemukan bug, perbaiki di tahap terkait, jalankan ulang pemeriksaan tahap tersebut, lalu lanjutkan.

| Urutan | Tahap | Pekerjaan | Kriteria selesai |
|---|---|---|---|
| 1 | Setup proyek | Buat proyek Maven, konfigurasi JavaFX, struktur paket `model`, `controller`, `view`, dan `test`; buat `MainApp` minimal. | Aplikasi kosong berhasil dibangun dan membuka satu `Stage`; struktur proyek terdokumentasi. |
| 2 | Model dasar | Buat `Produk`, `Kategori`, `Pemasok`, `ItemKeranjang`, `ItemPenjualan`, dan `Penjualan`; field private, constructor tervalidasi, getter, snapshot item. | Model dapat dibuat dengan data valid; input tidak valid ditolak; snapshot penjualan tidak berubah setelah produk diedit. |
| 3 | Riwayat pergerakan stok | Buat abstract `PergerakanStok` dan subclass `StokAwal`, `StokMasuk`, `PenjualanStok`, `PenyesuaianStok`; buat dua interface dan implementasikan keduanya pada `PenyesuaianStok`. | Pergerakan dapat disimpan dalam `List<PergerakanStok>` dan `deskripsi()` menghasilkan perilaku sesuai subclass. |
| 4 | `TokoModel` dan aturan bisnis | Buat koleksi `ArrayList`, indeks `HashMap`, validasi SKU, operasi produk/stok/checkout, serta custom exception. Kembalikan daftar read-only. | Aturan bisnis teruji tanpa JavaFX; operasi invalid ditolak tanpa mutasi parsial. |
| 5 | Unit test model | Tambahkan JUnit 5 dan tes untuk validasi produk, SKU duplikat, stok, checkout, snapshot, dan polymorphism. Gunakan direktori sementara untuk berkas test. | `mvn test` lulus; tes gagal secara informatif bila aturan bisnis dilanggar. |
| 6 | Penyimpanan lokal | Implementasikan serialisasi ke berkas sementara lalu penggantian berkas utama, pemulihan snapshot memori saat gagal, dan log teks. | Data tetap terbaca setelah model dibuat ulang; simulasi kegagalan tidak meninggalkan perubahan parsial di memori atau menimpa berkas valid. |
| 7 | Dashboard JavaFX | Buat dashboard FXML dan controller, injeksikan satu instance `TokoModel`, tampilkan katalog dan navigasi dasar. | FXML dimuat, tabel menampilkan model, controller tidak menyimpan aturan bisnis atau membuka berkas. |
| 8 | Form dan alur toko | Buat form produk, validasi, checkout, riwayat transaksi/pergerakan, dan stok masuk/penyesuaian. | Alur utama dapat dilakukan dari UI; error dan sukses tampil sesuai hasil model. |
| 9 | Penerimaan dan dokumentasi | Jalankan unit test, uji skenario UI, rapikan README, siapkan data demo dan panduan presentasi. | Checklist penerimaan lulus; instruksi build/run benar; progres diperbarui dan tidak ada bug penghalang yang diketahui. |

### Aturan kerja untuk AI/pengembang berikutnya

1. Baca dokumen ini dan tautan rancangan di bawah sebelum mengubah desain.
2. Kerjakan **satu tahap aktif** pada satu waktu; jangan melompati tahap hanya demi membuat UI terlihat lebih cepat.
3. Setelah perubahan, catat berkas yang dibuat/diubah, keputusan baru, pemeriksaan yang dijalankan, hasilnya, dan tahap berikutnya.
4. Jangan mengklaim test lulus jika belum dijalankan. Jika ada test gagal, perbaiki atau catat blocker dengan pesan error yang relevan.
5. Jaga agar model tidak bergantung pada `javafx.*`; controller tidak mengakses File I/O secara langsung.
6. Jika keputusan baru bertentangan dengan dokumen rancangan, perbarui dokumen terkait dan catat alasan di bagian **Riwayat progres**.

## Rencana unit test sederhana

Jalankan `mvn test` untuk menguji aturan bisnis melalui `TokoModelTest`, perilaku berkas melalui `TokoPenyimpananTest`, serta filter tanggal dan agregasi melalui `LaporanPenjualanTest`. Semua memakai direktori sementara JUnit. Tabel berikut merangkum skenario utama.

| Test | Persiapan dan aksi | Hasil yang diharapkan |
|---|---|---|
| Produk menolak harga negatif | Buat produk dengan harga `< 0`. | Constructor atau validasi melempar exception; produk tidak tersimpan. |
| SKU harus unik | Tambahkan dua produk dengan SKU sama melalui `TokoModel`. | Produk kedua ditolak; jumlah produk tetap satu. |
| Stok masuk menambah jumlah | Produk memiliki stok 5; catat stok masuk 3. | Stok menjadi 8; tercatat satu `StokMasuk`. |
| Penyesuaian tidak boleh membuat stok negatif | Produk memiliki stok 2; sesuaikan `-3`. | `StokTidakCukupException`; stok tetap 2 dan riwayat tidak bertambah. |
| Checkout berhasil | Produk stok 5, harga 100; checkout kuantitas 2 dan uang 250. | Stok 3; total 200; kembalian 50; ada penjualan dan `PenjualanStok`. |
| Checkout gagal tidak mengubah stok | Produk stok 1; checkout kuantitas 2. | Exception stok kurang; stok dan daftar penjualan tidak berubah. |
| Pembayaran kurang tidak mengubah stok | Produk stok 5; checkout total 200 dengan uang 100. | Exception pembayaran kurang; stok dan daftar penjualan tidak berubah. |
| Snapshot transaksi tidak ikut berubah | Checkout produk bernama “Mouse” harga 100; ubah produk menjadi “Mouse Baru” harga 150. | Item penjualan lama tetap berisi nama “Mouse” dan harga 100. |
| Polymorphism riwayat stok | Buat beberapa subclass pergerakan lalu panggil `deskripsi()` melalui referensi superclass. | Setiap objek menghasilkan deskripsi sesuai subclass. |
| Simpan dan muat ulang | Simpan produk/penjualan ke direktori sementara, buat model baru, muat file. | Data yang disimpan muncul kembali dan indeks pencarian terbangun. |

### Catatan implementasi test

- Pilih **JUnit 5** sebagai framework test Java.
- Pisahkan operasi inti model dari tampilan agar tes dapat berjalan tanpa membuka JavaFX.
- Berikan lokasi file data melalui constructor/config agar test bisa memakai direktori sementara dan tidak menyentuh data demo pengguna.
- Untuk tes kegagalan simpan, gunakan lokasi yang tidak dapat ditulis atau dependency penyimpanan yang dapat dipalsukan; pastikan tes tetap memeriksa bahwa stok/penjualan dipulihkan.
- Jalankan `mvn test` setelah perubahan model, lalu ulangi tes penerimaan UI setelah tahap JavaFX selesai.

## Saran tambahan

1. **Jaga target implementasi tetap kecil.** Implementasikan alur produk → stok → checkout → simpan/muat terlebih dahulu. Laporan dan metrik dashboard bisa ditunda sampai alur inti stabil.
2. **Jadikan lokasi data bisa dikonfigurasi.** Ini memudahkan unit test memakai folder sementara dan menghindari file test bercampur dengan data demo.
3. **Gunakan satuan uang Rupiah dalam `long` dan validasi overflow perhitungan.** Perkalian harga dengan kuantitas dapat melampaui batas tipe jika tidak diperiksa.
4. **Hindari menguji detail private.** Uji hasil yang terlihat melalui API publik model: stok, transaksi, exception, dan data yang dimuat ulang.
5. **Perbarui progres saat serah-terima.** Catat tahap aktif dan perintah test terakhir agar AI berikutnya bisa melanjutkan tanpa menebak.

## Dokumen acuan

- [README proyek](../README.md)
- [Ruang lingkup dan layar](ruang-lingkup-dan-layar.md)
- [Arsitektur dan model domain](arsitektur.md)
- [Alur proses](alur-proses.md)
- [Rencana pengerjaan](rencana-pengerjaan.md)
- [Analisis materi PBO](analisis-materi.md)

## Riwayat progres

| Tanggal | Perubahan | Pemeriksaan | Tahap berikutnya |
|---|---|---|---|
| 8 Desember 2026 | Kerangka Maven/JavaFX, paket Java, FXML placeholder, stylesheet palet, dan test placeholder dibuat. Belum ada logika bisnis. | `mvn -DskipTests package` dicoba, tetapi Maven gagal membuat cache plugin di `C:\Users\Hype AMD\.m2` (Access denied); build belum terverifikasi. Unit test tidak dijalankan. | Selesaikan build/run smoke check, lalu mulai model dasar (Tahap 2). |
| 11 Desember 2026 | Tambah, ubah, nonaktifkan, cari, dan filter produk melalui dua halaman. Kedua controller memakai satu `TokoModel`. | `javac --release 21` lulus. Smoke test JavaFX memuat FXML dan menguji form serta katalog tanpa membuka jendela. | Integrasikan pencatatan stok awal dan penyimpanan lokal. |
| 11 Desember 2026 | Tambahkan login awal sesuai permintaan. `MainApp` memuat `LoginView.fxml`, menyuntikkan satu `AkunOperator` demo ke `LoginController`, dan membuka dashboard pada Stage yang sama setelah login berhasil. Gaya login memakai `app.css`. README, rancangan layar, arsitektur, dan rencana pengerjaan mencatat login lokal satu operator. | `javac --release 21` dan smoke test JavaFX lulus untuk kolom kosong, nama pengguna dan kata sandi yang salah, login berhasil, serta navigasi dashboard–form produk. | Integrasikan pencatatan stok awal dan penyimpanan lokal. |
| 12 Desember 2026 | Tambahkan penyimpanan katalog dan stok, log teks, pencatatan stok awal, stok masuk, serta penyesuaian dan riwayat di tab Stok. | `javac --release 21` dan smoke test lulus untuk simpan/muat ulang, validasi stok, pemulihan setelah gagal simpan, kegagalan log, serta pemuatan FXML dan pembaruan tabel katalog/stok. Pemeriksaan visual dan klik dialog manual masih tercatat di checklist. | Pengelolaan kategori dan pemasok. |
| 12 Desember 2026 | Tambahkan pengelolaan kategori dan pemasok, POS tunai, model transaksi dan rincian struk, serta pencatatan `PenjualanStok`. Perbarui langkah menjalankan aplikasi di README. | `javac --release 21` dan smoke test lulus untuk data versi sebelumnya, referensi produk, checkout, validasi jumlah dan pembayaran, pemulihan penyimpanan, snapshot struk, serta pemuatan FXML dan aksi tambah/hapus keranjang. Dialog belum diperiksa manual. | Tab riwayat transaksi, ringkasan dashboard, dan laporan. |
| 12 Desember 2026 | Tambahkan `TokoModelTest` untuk aturan produk, referensi, stok, dan checkout, serta `TokoPenyimpananTest` untuk muat ulang, snapshot struk, dan kegagalan I/O. | `mvn test` lulus di JDK 21 dengan 24 kasus, tanpa kegagalan, error, atau kasus yang dilewati. | Tab riwayat transaksi, ringkasan dashboard, dan laporan. |
| 16 Desember 2026 | Tambahkan Riwayat, dialog struk bersama dengan POS, Ringkasan, dan Laporan. Tetapkan format tanggal hari/bulan/tahun dan tambahkan panduan demo. | `mvn test` lulus dengan 29 kasus. Automasi JavaFX memeriksa login, form, pembayaran kurang dan berhasil, pembaruan stok dan ringkasan, filter tanggal, laporan, restart, serta struk yang tetap sama setelah produk diubah. Tiga tab diperiksa pada 900 × 600. Salinan data demo lama bisa dimuat. | Demonstrasikan alur dari README. |
