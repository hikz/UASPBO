# 05 — Riwayat penjualan

Riwayat adalah tab untuk mencari transaksi yang sudah tersimpan dan membuka kembali struknya. Setelah aplikasi dibuka ulang, nomor transaksi dan rincian struk dibaca dari data toko yang dimuat. Perubahan nama, SKU, atau harga di Katalog tidak mengubah bukti penjualan lama.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [RiwayatView.fxml](../../src/main/resources/com/toko/view/RiwayatView.fxml) | Mendefinisikan kotak pencarian, dua pemilih tanggal, pesan filter, tabel, dan tombol buka struk. |
| [RiwayatController.java](../../src/main/java/com/toko/controller/RiwayatController.java) | Menanggapi perubahan filter, memanggil pencarian model, dan menampilkan hasil. |
| [TabelPenjualan.fxml](../../src/main/resources/com/toko/view/TabelPenjualan.fxml) dan [TabelPenjualanController.java](../../src/main/java/com/toko/controller/TabelPenjualanController.java) | Mengisi kolom transaksi, menyimpan pilihan bila masih cocok, dan menangani aksi membuka struk. |
| [TokoModel.java](../../src/main/java/com/toko/model/TokoModel.java) | Menyimpan transaksi bersama data toko dan menyediakan `cariPenjualan(...)`. |
| [Penjualan.java](../../src/main/java/com/toko/model/Penjualan.java), [ItemPenjualan.java](../../src/main/java/com/toko/model/ItemPenjualan.java), dan [StrukDialog.java](../../src/main/java/com/toko/controller/StrukDialog.java) | Menyediakan dan merender nomor, waktu, snapshot barang, serta nilai pembayaran. |

## Kontrol dan aturan pencarian

| Kontrol | Perilaku |
| --- | --- |
| `TextField cariNomor` | Menerima potongan nomor. Contoh `pj-0001` dan `0001` sama-sama dapat menemukan `PJ-0001`. Huruf besar dan kecil diperlakukan sama dan spasi di tepi dibuang. |
| `DatePicker tanggalAwal` dan `tanggalAkhir` | Nilai opsional dan inklusif. Tanggal awal saja berarti mulai tanggal tersebut. Tanggal akhir saja berarti sampai tanggal tersebut. Jika kedua tanggal kosong, pencarian mencakup seluruh waktu. |
| **Reset filter** | Mengosongkan nomor dan kedua tanggal. Listener akan memuat hasil lagi. |
| **Tabel transaksi** | Memuat nomor, tanggal dan waktu, jumlah unit, dan total. Jumlah unit adalah penjumlahan kuantitas semua item, sehingga satu baris barang dengan kuantitas 3 dihitung sebagai 3 unit. |
| **Buka struk** | Aktif bila ada transaksi dipilih. Klik ganda pada baris atau Enter ketika tabel sedang fokus juga membuka struk. |

## Penjelasan kode

### Filter pada controller dan model

`RiwayatController.setModel(...)` memasang listener pada `cariNomor.textProperty()` dan dua `valueProperty()` milik pemilih tanggal. Perubahan salah satu filter menjalankan `muatUlang()`. Kedua tanggal ditampilkan dengan format `dd/MM/uuuu`. Controller menyerahkan nilai mentah yang dipilih ke model.

```java
tabelController.tampilkan(model.cariPenjualan(
        cariNomor.getText(), tanggalAwal.getValue(), tanggalAkhir.getValue()));
pesanFilter.setText("");
```

Di `TokoModel.cariPenjualan(...)`, pasangan tanggal terbalik ditolak dengan `DataTidakValidException`. Model membandingkan `penjualan.getWaktu().toLocalDate()` dengan batas yang terisi. Karena perbandingan dilakukan pada tanggal, transaksi pukul 23.59 pada tanggal akhir masih termasuk. Nomor transaksi difilter dengan `contains(...)` setelah normalisasi. Model mengembalikan hasil yang diurutkan dari transaksi terbaru. Pengguna masih dapat mengurutkan tabel lewat judul kolom.

Jika tanggal terbalik, controller mengosongkan tabel dan menampilkan pesan dekat filter. Jika periode valid tetapi tidak memiliki hasil, tabel menampilkan placeholder tanpa pesan kesalahan. Ketika filter diperbarui, `TabelPenjualanController.tampilkan(...)` berusaha mempertahankan pilihan hanya jika nomor transaksi yang sama masih ada di hasil. Jika pilihan hilang, tombol buka struk menjadi nonaktif.

### Mengapa struk lama tetap sama?

`Penjualan` menyimpan ID transaksi, waktu, daftar item, total, tunai, dan kembalian. Setiap `ItemPenjualan` menyimpan SKU, nama, harga satuan, kuantitas, dan subtotal pada saat penjualan. `StrukDialog.buka(...)` membaca field snapshot ini dan menulis isi struk pada `TextArea` yang hanya bisa dibaca. Ia tidak mencari nama atau harga dari produk terkini. Riwayat juga membuka dialog tanpa ikut menampilkan peringatan log dari operasi lain.

Saat login berikutnya, `MainApp` memanggil `TokoModel.muatDariFile()` sebelum Dashboard aktif. Riwayat menggunakan model yang telah dimuat, sehingga pengguna dapat membuka transaksi lama setelah restart tanpa mengulangi checkout.

## Diagram pencarian dan buka ulang struk

```mermaid
sequenceDiagram
    actor O as Operator
    participant R as RiwayatController
    participant M as TokoModel
    participant T as TabelPenjualanController
    participant S as StrukDialog
    O->>R: Cari nomor atau pilih tanggal
    R->>M: cariPenjualan dengan nomor dan batas tanggal
    alt Tanggal awal setelah tanggal akhir
        M-->>R: DataTidakValidException
        R->>T: Kosongkan tabel
        R-->>O: Tampilkan pesan perbaikan
    else Filter valid
        M-->>R: Daftar Penjualan sesuai filter
        R->>T: tampilkan hasil
        O->>T: Pilih transaksi dan buka struk
        T->>S: Buka Penjualan yang dipilih
        S-->>O: Tampilkan snapshot barang dan pembayaran
    end
```

## Contoh demonstrasi

1. Buat transaksi untuk **Mouse Demo** dengan harga Rp100.000 sebanyak dua unit. Catat nomor transaksi.
2. Ubah nama produk menjadi **Mouse Baru** dan harga menjadi Rp150.000 melalui Katalog.
3. Tutup dan buka kembali aplikasi. Cari sebagian nomor transaksi, lalu pilih tanggal transaksi yang sama di kedua pemilih tanggal.
4. Buka struk. Nama yang tampil masih **Mouse Demo**, harga satuan masih Rp100.000, dan total masih Rp200.000. Bandingkan dengan harga baru yang terlihat di Katalog.
5. Geser tanggal awal melewati tanggal akhir untuk memperlihatkan pesan validasi. Tekan **Reset filter** untuk mengembalikan daftar.

**Poin presentasi.** Tabel Riwayat merupakan tampilan baca atas transaksi yang sudah tersimpan. Hubungan `Penjualan` dengan `ItemPenjualan` memperlihatkan komposisi dan menjaga isi struk tetap dapat dipercaya. Skenario tersebut juga diperiksa dalam [TokoPenyimpananTest](../../src/test/java/com/toko/model/TokoPenyimpananTest.java) dan [LaporanPenjualanTest](../../src/test/java/com/toko/model/LaporanPenjualanTest.java).

Lihat [POS / Checkout](04-pos-checkout.md), [Ringkasan](02-ringkasan.md), dan [Laporan](07-laporan.md).
