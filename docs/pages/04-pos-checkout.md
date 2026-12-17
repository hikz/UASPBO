# 04 — POS / Checkout

POS membantu operator mencari produk aktif, menyusun keranjang, dan menerima uang tunai. Penjualan sukses dibuat sebagai satu operasi simpan bersama perubahan stok dan catatan pergerakannya. Aplikasi kemudian menampilkan struk dan menyegarkan tab yang memakai model yang sama.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [PosView.fxml](../../src/main/resources/com/toko/view/PosView.fxml) | Mendefinisikan tabel produk, keranjang, input kuantitas, input tunai, dan ringkasan pembayaran. |
| [PosController.java](../../src/main/java/com/toko/controller/PosController.java) | Memegang keranjang sementara, menangani input dan dialog, meminta checkout, dan menyegarkan tampilan setelah berhasil. |
| [ItemKeranjang.java](../../src/main/java/com/toko/model/ItemKeranjang.java) | Record sementara berisi ID produk dan kuantitas. |
| [ItemPenjualan.java](../../src/main/java/com/toko/model/ItemPenjualan.java) dan [Penjualan.java](../../src/main/java/com/toko/model/Penjualan.java) | Menyimpan snapshot item serta nomor, waktu, total, tunai, dan kembalian transaksi. |
| [TokoModel.java](../../src/main/java/com/toko/model/TokoModel.java) | Menggabungkan kuantitas, memvalidasi stok dan pembayaran, membentuk transaksi, serta menangani penyimpanan. |
| [PenjualanStok.java](../../src/main/java/com/toko/model/PenjualanStok.java) dan [StrukDialog.java](../../src/main/java/com/toko/controller/StrukDialog.java) | Mencatat pengurangan per produk dan menampilkan struk dari snapshot penjualan. |

## Komponen antarmuka

| Area | Cara kerja |
| --- | --- |
| **Produk** | `pencarian` menyaring SKU atau nama. Tabel menampilkan SKU, nama, harga, dan stok terkini untuk produk aktif. |
| **Jumlah** dan **Tambah ke keranjang** | Tombol meminta produk dipilih dan menambah kuantitas positif. Enter di kolom jumlah juga memanggil handler tambah. Penambahan produk yang sama digabung pada baris yang sama. |
| **Keranjang** | Menampilkan nama dan SKU, kuantitas, harga satuan, dan subtotal. Operator dapat memilih satu baris untuk **Ubah jumlah** atau **Hapus item**. |
| **Uang tunai** | Menerima nominal bulat tanpa pemisah ribuan, misalnya `250000`. Perkiraan kembalian tampil jika nilai dapat dibaca dan setidaknya sebesar total. |
| **Bayar dan simpan** | Membuka konfirmasi checkout saat keranjang berisi dan total valid. |

## Penjelasan kode

### Keranjang sementara dan pratinjau

`PosController` memakai `LinkedHashMap<String, ItemKeranjang>` dengan ID produk sebagai kunci. Map mempertahankan urutan penambahan dan memungkinkan perubahan kuantitas pada produk yang sama. Saat jumlah diganti, controller membuat salinan map dan meminta model menghitung rincian baru. Map asli baru diperbarui jika rincian dan total bisa dihitung.

`TokoModel.rincianKeranjang(...)` mencari produk berdasarkan ID, menggabungkan entri ber-ID sama, lalu membuat daftar `ItemPenjualan` dari SKU, nama, dan harga katalog saat itu. Pratinjau dapat menampilkan kuantitas yang melebihi stok. Pemeriksaan ulang ketersediaan dan status aktif dilakukan saat checkout. Keranjang berada di memori controller dan tidak ikut diserialisasi.

### Validasi dan pembentukan transaksi

1. Controller membaca tunai dengan `Long.parseLong(...)` dan meminta konfirmasi. Setelah OK, controller memanggil `model.checkout(...)`.
2. Model menolak keranjang kosong atau uang negatif, memeriksa kuantitas positif, dan membuat rincian berdasarkan harga katalog yang berlaku saat metode dipanggil.
3. Untuk setiap produk, model memeriksa apakah produk ditemukan, masih aktif, dan memiliki stok cukup untuk kuantitas gabungan. Stok pengganti disiapkan tanpa mengubah daftar produk pada tahap ini.
4. `ItemPenjualan` menghitung subtotal dengan `Math.multiplyExact(...)`. `Penjualan.hitungTotal(...)` menjumlahkan subtotal melalui `Math.addExact(...)`. Keduanya mendeteksi nilai Rupiah yang melampaui kapasitas `long`. Jika uang diterima kurang dari total, model menolak transaksi.
5. Model membuat ID berformat `PJ-%04d` berdasarkan jumlah transaksi tersimpan ditambah satu, lalu membuat `Penjualan`. Kembalian adalah uang diterima dikurangi total.
6. Dalam satu `simpanPerubahan(...)`, model mengganti stok, membuat `PenjualanStok` untuk tiap produk, dan menambahkan transaksi. Setelah data berhasil tersimpan, model menulis log aktivitas `JUAL`.

### Sukses, penolakan, dan kegagalan simpan

```java
Penjualan penjualan = model.checkout(List.copyOf(keranjang.values()), uang);
keranjang.clear();
tunai.clear();
setelahCheckout.run();
StrukDialog.buka(tabelKeranjang.getScene().getWindow(), penjualan,
        "Pembayaran tersimpan", model.getPeringatanLog());
```

Potongan di atas menunjukkan bahwa keranjang baru dikosongkan setelah model mengembalikan penjualan. Validasi bisnis menampilkan `Alert.WARNING` dan mempertahankan keranjang. Bila berkas data gagal disimpan, model memulihkan stok, indeks SKU, daftar transaksi, serta riwayat pergerakan. Controller menampilkan `Alert.ERROR`. Jika hanya penulisan log yang gagal setelah data utama tersimpan, transaksi tetap sah dan peringatannya tampil pada struk checkout.

## Diagram urutan checkout

```mermaid
sequenceDiagram
    actor O as Operator
    participant P as PosController
    participant M as TokoModel
    participant F as Berkas data toko
    participant D as StrukDialog
    O->>P: Susun keranjang dan masukkan uang tunai
    P-->>O: Tampilkan total dan konfirmasi
    O->>P: Setujui pembayaran
    P->>M: checkout dengan daftar item dan uang
    M->>M: Validasi item, status, stok, subtotal, dan pembayaran
    alt Validasi ditolak
        M-->>P: Exception aturan bisnis
        P-->>O: Peringatan, keranjang tetap tersedia
    else Semua input valid
        M->>M: Susun penjualan dan pergerakan stok
        M->>F: Tulis ke berkas sementara dan ganti data utama
        alt Berkas utama gagal disimpan
            F-->>M: IOException
            M->>M: Pulihkan stok, transaksi, indeks, dan riwayat
            M-->>P: IOException
            P-->>O: Tampilkan kesalahan
        else Berkas utama tersimpan
            M->>M: Coba catat log JUAL
            M-->>P: Penjualan tersimpan
            P->>P: Kosongkan keranjang dan muat ulang tab
            P->>D: Buka struk dari Penjualan
            D-->>O: Tampilkan item, total, tunai, dan kembalian
        end
    end
```

## Contoh demonstrasi

Gunakan produk stok 5 dan harga Rp100.000. Tambahkan dua unit dengan menekan tombol Tambah dua kali. Tunjukkan bahwa keranjang memiliki satu baris berkuantitas 2 dan total Rp200.000.

| Aksi | Hasil yang dapat ditunjukkan |
| --- | --- |
| Bayar Rp100.000 dan konfirmasi. | Peringatan uang kurang. Stok masih 5 dan keranjang tetap terisi. |
| Bayar Rp250.000 dan konfirmasi. | Struk menampilkan total Rp200.000 dan kembalian Rp50.000. Stok menjadi 3. |
| Buka **Stok** dan **Riwayat**. | Stok mencatat perubahan −2. Riwayat mempunyai satu transaksi yang bisa dibuka kembali. |

**Poin presentasi.** Keranjang adalah pilihan sementara, sedangkan penjualan menyimpan bukti historis. Seluruh aturan bisnis diperiksa sebelum mutasi tersimpan. Gunakan [TokoModelTest](../../src/test/java/com/toko/model/TokoModelTest.java) dan [TokoPenyimpananTest](../../src/test/java/com/toko/model/TokoPenyimpananTest.java) untuk menunjukkan skenario pembayaran kurang, stok kurang, dan pemulihan setelah gagal simpan.

Lanjut ke [Riwayat](05-riwayat.md) dan [Stok](06-stok.md).
