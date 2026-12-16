# Ruang Lingkup dan Rancangan Layar

## Tujuan dan batas versi awal

Aplikasi membantu toko komputer kecil mencatat produk, persediaan, dan transaksi penjualan pada satu komputer. Antarmuka berupa aplikasi desktop JavaFX yang dibangun dengan FXML dan controller. Fokus demonstrasi adalah alur yang dapat dipahami: produk dimasukkan, transaksi dibuat, stok berkurang dengan catatan pergerakan, lalu riwayat dan laporan dilihat.

**Termasuk:** katalog produk, kategori, pemasok, keranjang dan checkout tunai, riwayat transaksi beserta struk, pencatatan stok masuk/penyesuaian, ringkasan penjualan, serta penyimpanan lokal.

**Tidak termasuk:** multi-pengguna, sinkronisasi daring, database, pembayaran elektronik, pajak/akuntansi lengkap, retur, pemindai barcode, dan pencetakan perangkat keras. Struk cukup ditampilkan pada layar.

## Aturan desain visual

Palet warna yang dipilih menjadi acuan seluruh layar, form, tabel, tombol, dialog, dan status. Jangan menambah warna aksen baru tanpa alasan dan dokumentasi.

| Token | Nama palet | Hex | Pemakaian |
|---|---|---|---|
| `ink` | Ink Black | `#001524` | Teks utama di latar terang, sidebar/header gelap, ikon pada tombol oranye. |
| `teal` | Stormy Teal | `#15616D` | Navigasi aktif, elemen sekunder, tautan/ikon penting, status berhasil atau informasi. |
| `paper` | Papaya Whip | `#FFECD1` | Latar utama aplikasi dan permukaan lembut/kartu. |
| `accent` | Vivid Tangerine | `#FF7D00` | Aksi utama seperti Checkout/Simpan dan sorotan; gunakan teks `ink` di atasnya. |
| `brandy` | Brandy | `#78290F` | Error, aksi destruktif, dan aksen gelap; gunakan teks terang di atasnya. |

### Penggunaan konsisten

- Gunakan `paper` sebagai latar utama, dengan permukaan kartu/tabel tetap terang dan teks utama `ink` agar data mudah dibaca.
- Gunakan `ink` untuk sidebar atau header gelap. Pada area gelap, gunakan teks `paper` atau putih; jangan gunakan teks `ink`.
- Gunakan `teal` untuk navigasi terpilih dan aksi sekunder. Sisakan `accent` untuk aksi utama yang perlu terlihat menonjol.
- Tombol utama memakai latar `accent` dan teks `ink`. Tombol sekunder memakai `teal` dengan teks terang. Aksi hapus/batal permanen memakai `brandy` dan perlu konfirmasi.
- Warna status tidak boleh menjadi satu-satunya penanda. Sertakan label atau ikon: berhasil/informasi (`teal`), perhatian (`accent`), gagal (`brandy`).
- Jaga kontras: teks isi gunakan `ink` pada `paper`/permukaan terang; teks terang hanya pada permukaan gelap seperti `ink`, `teal`, atau `brandy`. Hindari teks putih kecil di atas `accent` dan teks `teal` kecil di atas `paper`.
- Pertahankan jarak, ukuran kontrol, dan gaya tombol yang konsisten antar-tab. Form harus menampilkan label tetap; jangan mengandalkan placeholder sebagai satu-satunya label.
- Sediakan tampilan fokus keyboard yang jelas, status hover/disabled, dan pesan validasi dekat dengan field terkait. Jangan menyampaikan status hanya lewat warna.
- Saat implementasi, definisikan warna sebagai token CSS JavaFX terpusat, bukan menyalin kode hex berbeda-beda di setiap FXML.

## Navigasi login, tab, dan dialog

Operator masuk melalui **Scene login** dengan satu akun demo lokal. Fungsi toko tersedia di **Scene dashboard** dengan tab, **Scene form produk**, dan beberapa dialog. Ketiga Scene memakai satu Stage.

```mermaid
flowchart TD
    L["LoginView.fxml"] -->|Kredensial benar| S1["DashboardView.fxml<br/>BorderPane + sidebar + TabPane"]
    S1 --> T1["Tab Ringkasan"]
    S1 --> T2["Tab Katalog Produk"]
    S1 --> T3["Tab POS / Checkout"]
    S1 --> T4["Tab Riwayat Penjualan"]
    S1 --> T5["Tab Stok"]
    S1 --> T6["Tab Laporan"]
    S1 --> T7["Tab Kategori & Pemasok"]
    T2 --> S2["FormProdukView.fxml<br/>tambah/ubah produk"]
    S2 --> S1
    T3 --> D1["Dialog Struk"]
    T4 --> D1
    T5 --> D2["TextInputDialog alasan"]
    T3 --> D3["Alert konfirmasi"]
    T1 --> T2
    T1 --> T3
```

- **Login** memakai `BorderPane` dan `VBox` dengan `TextField`, `PasswordField`, serta pesan validasi di dekat kolom input. Dashboard terbuka setelah kredensial benar.
- **Dashboard** memakai `BorderPane`: `top` untuk header (`HBox`), `left` untuk sidebar (`VBox`), `center` untuk `TabPane`. Tombol sidebar memilih tab yang sesuai.
- **Form Produk** memakai `VBox` berisi `GridPane` form dan `HBox` tombol Simpan/Batal. Dibuka dari tab Katalog dan kembali ke dashboard setelah simpan/batal.
- **Dialog** dipakai untuk struk, konfirmasi, dan input alasan. Dialog bukan scene tambahan.
- `MainApp` menangani pergantian Scene pada Stage yang sama.

## Fungsi per area

| Area | Data yang ditampilkan | Aksi utama | Bentuk UI |
|---|---|---|---|
| **Ringkasan** | Penjualan hari ini, jumlah produk, stok menipis, transaksi terbaru. | Pintasan ke Katalog, POS, atau Laporan. | Tab berisi `HBox` kartu ringkasan dan `TableView` transaksi terbaru. |
| **Katalog Produk** | SKU, nama, kategori, harga, stok; pencarian dan filter kategori. | Cari/filter, tambah, edit, nonaktifkan. | `TableView` + `TextField` pencarian + `ComboBox` filter + tombol. |
| **Form Produk** | SKU, nama, kategori, pemasok, harga, stok awal, stok minimum, aktif. | Validasi, simpan, batal. | `GridPane` + `TextField`/`ComboBox`/`CheckBox` + `HBox` tombol. |
| **Kategori & Pemasok** | Daftar kategori dan pemasok. | Tambah/ubah; cegah hapus jika masih dipakai produk. | Dua `TableView` dalam `HBox` atau `SplitPane`. |
| **POS / Checkout** | Pencarian produk, stok, keranjang, kuantitas, subtotal, total, uang tunai, kembalian. | Tambah/hapus item, ubah kuantitas, checkout. | `TableView` keranjang + `TextField` uang + tombol; `Spinner`/`TextField` kuantitas. |
| **Riwayat Penjualan** | Nomor, tanggal, total, dan jumlah unit per transaksi. | Saring tanggal atau nomor, lalu buka struk. | `TableView` + `DatePicker` + `TextField`. |
| **Detail / Struk** | Nomor/waktu, item snapshot, kuantitas, total, uang diterima, kembalian. | Tutup dialog. | `Dialog`/`Alert` dengan `GridPane` atau `TextArea` read-only. |
| **Stok** | Form produk, jenis perubahan, jumlah, alasan, stok sebelum/sesudah, riwayat pergerakan. | Catat stok masuk/penyesuaian. | `ComboBox` produk/jenis + `TextField` jumlah + tombol; `TableView` riwayat. |
| **Laporan** | Jumlah transaksi, total pendapatan, dan unit terjual sesuai periode, serta stok menipis saat ini. | Pilih tanggal awal dan akhir, lalu tampilkan laporan. | `DatePicker` awal/akhir + `Button` + `TableView`/label ringkasan. |

## Pemetaan tuntutan JavaFX

| Tuntutan materi | Pemenuhan dalam rancangan |
|---|---|
| Minimal 2 Scene dalam 1 Stage | `LoginView.fxml`, `DashboardView.fxml`, dan `FormProdukView.fxml` pada `Stage` utama. |
| 3–4 layout | `BorderPane` (root dashboard), `VBox` (sidebar dan form), `HBox` (header/toolbar/tombol), `GridPane` (form produk dan form checkout). |
| Minimal 4 controls | `Label`, `TextField`, `ComboBox`, `Button`, `TableView`, `DatePicker`, `TextArea`, `CheckBox`, `Spinner`, `TabPane`. |
| 2–3 jenis event | `ActionEvent` (tombol simpan/checkout), `KeyEvent` (Enter di pencarian, `Ctrl+S`), `MouseEvent` (double-click baris tabel), `WindowEvent` (konfirmasi saat jendela ditutup). |
| FXML + controller | FXML layar dengan `fx:controller`, `fx:id`, dan `onAction`; controller memakai `@FXML` dan `initialize()` sesuai kebutuhan. |
| Integrasi dengan model/data | `MainApp` menyuntikkan `TokoModel` ke controller; tabel membaca daftar read-only; data contoh 3–5 produk. |
| Form input 4–5 jenis | `TextField`, `ComboBox`, `CheckBox`, `Spinner`/`TextField` angka, `DatePicker`, `TextArea` (alasan). |
| 3 jenis validasi | Presence (wajib isi), format/range (angka, non-negatif), aturan bisnis (SKU unik, stok cukup, uang cukup). |
| 3 Alert + 1 Dialog | `INFORMATION`, `WARNING`, `ERROR`, plus `TextInputDialog` untuk alasan penyesuaian. |
| Error handling | `try-catch` untuk custom exception dan `IOException`; `finally`/try-with-resources saat menutup stream. |
| MVC | Paket `model`, `view` (FXML), `controller`; model bebas `javafx.*`; controller bebas File I/O. |

### Konfigurasi FXML

- `LoginView.fxml` memakai `LoginController` dan meneruskan aksi Masuk ke `#masuk`.
- `DashboardView.fxml`: root `BorderPane` dengan `fx:controller="com.toko.controller.DashboardController"`. Sidebar berisi tombol dengan `onAction="#tampilkanTab"`; `TabPane` memiliki `fx:id="tabUtama"`.
- `FormProdukView.fxml`: root `VBox` dengan `fx:controller="com.toko.controller.FormProdukController"`. Field memiliki `fx:id`; tombol memakai `onAction="#simpan"` dan `onAction="#batal"`.
- Controller memakai `@FXML private TextField txtSku;` dan `@FXML public void initialize() { ... }`. `initialize()` hanya menyiapkan kolom, pilihan, dan event; `setModel(TokoModel)` dipanggil `MainApp` setelah `load()` untuk mengisi data.
- Jika memakai `module-info.java`, tambahkan `opens com.toko.controller to javafx.fxml;`.
- `MainApp` memuat FXML dengan `FXMLLoader`, mengambil controller, lalu memanggil `setModel(model)` sebelum menampilkan stage.

## Aturan formulir dan aksi

- Wajib diisi: SKU unik, nama, kategori, pemasok, harga jual tidak negatif, dan stok minimum tidak negatif.
- Kuantitas transaksi harus bilangan bulat positif dan tidak melebihi stok saat checkout.
- Stok awal hanya dimasukkan saat produk baru dibuat dan dicatat sebagai `StokAwal`. Perubahan berikutnya lewat tab Stok agar dapat ditelusuri.
- Produk yang sudah memiliki riwayat transaksi/pergerakan tidak dihapus; tandai nonaktif agar catatan lama tetap terbaca.
- Setiap kesalahan input atau kegagalan baca/tulis ditampilkan dengan pesan yang menjelaskan tindakan berikutnya. Jangan menampilkan pesan sukses jika penyimpanan gagal.
- Form produk memvalidasi sebelum memanggil model; model tetap memvalidasi ulang aturan bisnis. Validasi tidak boleh hanya bergantung pada UI.

## Di luar cakupan demonstrasi awal

Pengelolaan akun dan peran, banyak kasir serentak, database relasional, modul pembelian penuh, garansi/nomor seri, retur, dan laporan akuntansi berada di luar cakupan.
