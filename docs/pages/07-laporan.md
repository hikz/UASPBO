# 07 — Laporan penjualan

Laporan memperlihatkan jumlah transaksi, total pendapatan, dan jumlah unit terjual untuk periode yang dipilih. Pada tab yang sama, tabel stok menipis menunjukkan persediaan produk aktif saat ini. Operator dapat melihat hasil penjualan untuk tanggal lama sekaligus mengetahui barang yang perlu diperiksa sekarang.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [LaporanView.fxml](../../src/main/resources/com/toko/view/LaporanView.fxml) | Mendefinisikan filter periode, kartu angka, pesan validasi, dan tabel stok menipis. |
| [LaporanController.java](../../src/main/java/com/toko/controller/LaporanController.java) | Menerapkan periode, menyimpan batas terakhir yang berhasil dipakai, dan memperbarui hasil. |
| [LaporanPenjualan.java](../../src/main/java/com/toko/model/LaporanPenjualan.java) | Record hasil perhitungan yang berisi jumlah transaksi, pendapatan, dan jumlah unit terjual. |
| [TokoModel.java](../../src/main/java/com/toko/model/TokoModel.java) | Memvalidasi tanggal, memilih transaksi dalam periode, dan mendapatkan produk dengan stok menipis. |
| [Penjualan.java](../../src/main/java/com/toko/model/Penjualan.java) dan [Format.java](../../src/main/java/com/toko/util/Format.java) | Menyediakan total dan kuantitas transaksi, serta format tampilan tanggal dan Rupiah. |

## Tampilan dan arti setiap angka

| Komponen | Arti |
| --- | --- |
| `tanggalAwal` dan `tanggalAkhir` | Periode awal saat tab disiapkan adalah tanggal 1 bulan berjalan sampai hari ini. Format tampilan hari/bulan/tahun. |
| **Tampilkan** | Membaca kedua nilai tanggal, memvalidasi, dan menerapkan periode. Memilih tanggal di kalender saja belum mengganti periode yang diterapkan. |
| `periodeTerpilih` | Label yang menunjukkan tanggal untuk hasil yang saat ini tampil. |
| **Jumlah transaksi** | Satu penjualan berhasil dihitung sebagai satu transaksi, terlepas dari banyaknya jenis produk di struk. |
| **Total pendapatan** | Penjumlahan total barang dalam transaksi, sesudah subtotal item dijumlahkan. Tunai dan kembalian ditampilkan di struk, sedangkan pendapatan memakai `Penjualan.getTotal()`. |
| **Unit terjual** | Kuantitas semua baris penjualan dijumlahkan. Satu unit dari produk A dan tiga unit dari produk B menghasilkan empat unit. |
| **Stok menipis saat ini** | SKU, nama, stok tersisa, dan minimum untuk produk aktif dengan `stok <= stokMinimum`. Filter tanggal penjualan tidak mengubah daftar stok saat ini. |

## Penjelasan kode

### Menerapkan dan memuat ulang periode

`LaporanController.setModel(...)` mengisi tanggal awal dan akhir, lalu menerapkan periode bawaan. Tombol **Tampilkan** di FXML terhubung ke `terapkanPeriode()`. Metode itu memanggil `model.buatLaporanPenjualan(awal, akhir)`. Model menolak tanggal kosong dan tanggal awal yang setelah tanggal akhir. Periode valid disimpan ke field `awalLaporan` dan `akhirLaporan`, kemudian label periode dan angka diperbarui.

Jika periode baru tidak valid, pesan tampil di dekat filter dan hasil terakhir tetap tampil dengan label periodenya. Jika valid tetapi tidak ada penjualan, kartu menunjukkan 0, Rp0, dan 0 unit. Ketika ada checkout atau perubahan stok, `DashboardController.muatUlangData()` memicu `LaporanController.muatUlang()`. Laporan menghitung ulang periode yang terakhir diterapkan dan menyegarkan daftar stok menipis.

### Memilih transaksi dan menghitung agregat

`TokoModel.dalamPeriode(...)` memakai `Penjualan.getWaktu().toLocalDate()`. Hari awal dan akhir ikut dihitung, termasuk transaksi yang dibuat pada waktu terakhir di tanggal akhir. Fungsi yang sama dipakai Riwayat serta Ringkasan harian, sehingga aturan tanggal konsisten.

```java
BigInteger pendapatan = BigInteger.ZERO;
long unitTerjual = 0;
for (Penjualan penjualan : transaksi) {
    pendapatan = pendapatan.add(BigInteger.valueOf(penjualan.getTotal()));
    unitTerjual += penjualan.getJumlahUnit();
}
return new LaporanPenjualan(transaksi.size(), pendapatan, unitTerjual);
```

Potongan `LaporanPenjualan.dari(...)` menerima daftar transaksi yang sudah disaring. Harga dan total satu transaksi memakai `long` dalam Rupiah. Akumulasi pendapatan memakai `BigInteger` supaya penjumlahan banyak transaksi tidak melampaui batas `long`. Controller kemudian memakai `Format.rupiah(...)` dan `Format.bilangan(...)` untuk tampilan.

### Mengambil kondisi persediaan

Model memfilter daftar produk aktif berdasarkan stok minimum masing-masing. Urutan awal dimulai dari stok paling kecil, dengan SKU sebagai pembanding kedua. Tabel Laporan membaca data ini dari model yang sama dengan Katalog dan Stok. Daftar tersebut menggambarkan kondisi terkini, sehingga laporan bulan lalu tetap dapat menampilkan produk yang baru menipis hari ini.

## Diagram alur laporan

```mermaid
flowchart TD
    A["Pilih tanggal awal dan akhir"] --> B["Klik Tampilkan"]
    B --> C["Panggil buatLaporanPenjualan"]
    C --> D{"Kedua tanggal terisi dan rentangnya valid?"}
    D -->|Tidak| E["Tampilkan pesan dan pertahankan periode terakhir"]
    D -->|Ya| F["Saring transaksi dengan kedua batas tanggal inklusif"]
    F --> G["Hitung jumlah transaksi, pendapatan, dan unit"]
    G --> H["Tampilkan hasil dan label periode"]
    I["Checkout atau perubahan stok berhasil"] --> J["Dashboard memuat ulang laporan"]
    J --> K["Hitung ulang memakai periode yang sudah diterapkan"]
    K --> H
    J --> L["Ambil produk aktif pada atau di bawah stok minimum"]
    L --> M["Perbarui tabel stok menipis saat ini"]
```

## Contoh demonstrasi

Dalam satu tanggal contoh terdapat dua transaksi. Transaksi pertama menjual dua unit dengan total Rp200.000. Transaksi kedua menjual satu unit dengan total Rp150.000. Pilih tanggal tersebut sebagai awal dan akhir, lalu klik **Tampilkan**. Kartu seharusnya menunjukkan **2 transaksi**, **Rp350.000 pendapatan**, dan **3 unit terjual**.

| Uji tambahan | Hasil yang diharapkan |
| --- | --- |
| Pilih periode valid tanpa penjualan. | Kartu menjadi nol. Tabel stok tetap menampilkan kondisi saat ini. |
| Pilih awal setelah akhir. | Pesan kesalahan muncul. Label periode hasil sebelumnya tetap terlihat. |
| Tambah stok produk dari 3 ke 5 dengan batas minimum 4. | Produk keluar dari daftar stok menipis setelah tab menyegarkan data. |

**Poin presentasi.** Model menyediakan hasil agregasi dan controller menampilkannya. Jelaskan perbedaan transaksi, unit terjual, dan nilai pendapatan. Gunakan [LaporanPenjualanTest](../../src/test/java/com/toko/model/LaporanPenjualanTest.java) sebagai acuan untuk batas tanggal, periode kosong, akumulasi, dan aturan stok minimum.

Lihat [Ringkasan](02-ringkasan.md), [Riwayat](05-riwayat.md), dan [Stok](06-stok.md).
