# 02 — Ringkasan

Ringkasan adalah tab pertama Dashboard. Operator memperoleh gambaran toko dari tiga angka utama dan paling banyak lima transaksi terbaru. Tab ini juga menyediakan pintasan ke Katalog, POS, dan Laporan.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [RingkasanView.fxml](../../src/main/resources/com/toko/view/RingkasanView.fxml) | Mendefinisikan kartu indikator, tombol navigasi, dan bagian transaksi terbaru. |
| [RingkasanController.java](../../src/main/java/com/toko/controller/RingkasanController.java) | Mengambil data ringkasan, mengisi label, dan menghubungkan tombol dengan tab tujuan. |
| [DashboardController.java](../../src/main/java/com/toko/controller/DashboardController.java) | Menyuntikkan model yang sama ke semua tab, memasang navigasi, dan memicu pembaruan antartab. |
| [TokoModel.java](../../src/main/java/com/toko/model/TokoModel.java) | Menyediakan penjualan per hari, daftar produk, produk dengan stok menipis, dan transaksi terbaru. |
| [TabelPenjualan.fxml](../../src/main/resources/com/toko/view/TabelPenjualan.fxml) dan [TabelPenjualanController.java](../../src/main/java/com/toko/controller/TabelPenjualanController.java) | Menyediakan tabel transaksi yang juga dipakai halaman Riwayat. |
| [Format.java](../../src/main/java/com/toko/util/Format.java) | Memformat Rupiah, jumlah, dan tanggal untuk tampilan. |

## Isi tab dan aturan perhitungan

| Bagian | Sumber dan arti |
| --- | --- |
| **Penjualan hari ini** | Jumlah `Penjualan.getTotal()` untuk transaksi bertanggal sama dengan `LocalDate.now()` pada komputer aplikasi. Ini merupakan nilai barang terjual, sehingga uang tunai yang lebih dan kemudian dikembalikan tidak menaikkan pendapatan. |
| **Jumlah produk** | `getDaftarProduk().size()`. Indikator menghitung entri produk aktif dan nonaktif. |
| **Produk stok menipis** | Jumlah produk **aktif** dengan `stok <= stokMinimum`. Stok tepat pada batas minimum ikut dihitung. |
| **Transaksi terbaru** | `transaksiTerbaru(5)` mengambil sampai lima transaksi dengan waktu terbaru dari semua tanggal. Kolomnya nomor, tanggal dan waktu, jumlah unit, dan total. |
| **Buka katalog**, **Buka POS**, **Buka laporan** | Memilih tab tujuan pada `TabPane` Dashboard. |
| **Buka struk** | Aktif saat baris transaksi dipilih. Tabel juga mendukung klik ganda atau Enter untuk membuka struk. |

## Penjelasan kode

### Satu model untuk seluruh Dashboard

Setelah login, `DashboardController.setModel(...)` mengirim objek `TokoModel` yang sama ke setiap controller. Ringkasan menerima tiga callback. Ketika tombol dipencet, callback memilih `Tab` tujuan menggunakan `navigasi.getSelectionModel().select(...)`. Kartu dan tabel tetap berada pada satu scene Dashboard.

Di FXML, `<fx:include fx:id="tabel" source="TabelPenjualan.fxml" />` memuat tabel yang bisa dipakai kembali. JavaFX menyediakan controller include tersebut melalui field `tabelController`. `initialize()` mengikat status tombol struk ke properti pemilihan tabel menggunakan `bind(...)`, sehingga tombol otomatis nonaktif saat belum ada pilihan.

### Pengisian indikator

```java
LaporanPenjualan hariIni = model.ringkasanPenjualanHari(LocalDate.now());
nilaiPenjualan.setText(Format.rupiah(hariIni.pendapatan()));
nilaiProduk.setText(Format.bilangan(model.getDaftarProduk().size()));
nilaiStokMenipis.setText(Format.bilangan(model.getProdukStokMenipis().size()));
tabelController.tampilkan(model.transaksiTerbaru(5));
```

Potongan `RingkasanController.muatUlang()` ini menunjukkan pembagian tugas. Model menyeleksi, menghitung, dan mengurutkan. Controller hanya memformat hasil dan memasangnya ke JavaFX. Untuk penjualan hari ini, model memakai tanggal awal dan akhir yang sama. Jika belum ada transaksi hari ini, kartu menampilkan Rp0. Tabel masih bisa memuat transaksi hari sebelumnya.

### Kapan angka diperbarui?

Ringkasan dimuat ketika model pertama kali dipasang dan ketika operator memilih kembali tab Ringkasan. Saat produk atau stok berubah atau checkout berhasil, alur tersebut memanggil callback `DashboardController.muatUlangData()`. Callback membuat Ringkasan dan tab terkait membaca keadaan terbaru. Pemanggilan berdasarkan event ini menjaga tampilan konsisten tanpa harus membaca ulang berkas pada tiap perpindahan tab.

## Diagram pembaruan Ringkasan

```mermaid
flowchart TD
    A["Dashboard dibuka"] --> D["RingkasanController.muatUlang"]
    B["Operator memilih tab Ringkasan"] --> D
    C["Checkout atau perubahan produk dan stok berhasil"] --> R["DashboardController.muatUlangData"]
    R --> D
    D --> M["Baca TokoModel yang sama"]
    M --> P["Hitung pendapatan hari ini dari transaksi"]
    M --> Q["Hitung semua entri produk dan stok menipis"]
    M --> T["Ambil paling banyak lima transaksi terbaru"]
    P --> K["Perbarui tiga kartu"]
    Q --> K
    T --> U["Isi TabelPenjualan"]
    U --> V["Pilih transaksi dan buka struk"]
```

## Contoh demonstrasi

1. Buka **Ringkasan** dan sebutkan angka awal. Bila data demo dibuat pada hari lain, kartu penjualan hari ini dapat menunjukkan Rp0 sementara tabel tetap terisi.
2. Pilih **Buka POS** dan buat checkout dua unit senilai Rp200.000.
3. Kembali ke **Ringkasan**. Pendapatan untuk tanggal transaksi bertambah Rp200.000 dan transaksi baru muncul di atas.
4. Tunjukkan produk yang stoknya turun dari 5 menjadi 3 dengan batas minimum 4. Produk tersebut masuk hitungan stok menipis.
5. Pilih baris transaksi dan buka struk. Tunjukkan bahwa dialog sama dengan dialog dari Riwayat dan POS.

**Poin presentasi.** Ringkasan membaca transaksi yang sudah tersimpan dan stok saat ini dari satu sumber. Penjualan hari ini dan transaksi terbaru memiliki cakupan tanggal yang berbeda. Kartu berubah setelah data berhasil diperbarui.

Lihat [POS / Checkout](04-pos-checkout.md), [Riwayat](05-riwayat.md), dan [Laporan](07-laporan.md).
