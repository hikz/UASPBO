# Alur Proses Penjualan dan Stok

Semua operasi bisnis dijalankan oleh `TokoModel`, bukan oleh handler tombol. Controller hanya memvalidasi format input, memanggil model, lalu menampilkan hasil atau pesan kesalahan.

## Checkout

Checkout menolak keranjang kosong, kuantitas nol/negatif, produk nonaktif, jumlah melebihi stok, dan uang tunai yang kurang. Seluruh item diperiksa lebih dahulu sebelum satu pun stok diubah. Harga dan nama disalin ke `ItemPenjualan` saat transaksi dibentuk; perubahan katalog di kemudian hari tidak mengubah struk lama.

```mermaid
sequenceDiagram
    actor Kasir
    participant V as View POS
    participant C as PosController
    participant M as TokoModel
    participant F as Berkas Data
    Kasir->>V: Pilih produk dan kuantitas
    V->>C: Klik checkout
    C->>C: Validasi format input
    C->>M: checkout(keranjang, uangDiterima)
    M->>M: Validasi semua item dan aturan stok
    alt Input atau aturan tidak valid
        M-->>C: throw DataTidakValid / StokTidakCukup / PembayaranKurang / ProdukTidakDitemukan
        C-->>V: Alert WARNING, keranjang dipertahankan
    else Semua valid
        M->>M: Bentuk Penjualan + ItemPenjualan snapshot
        M->>M: Kurangi stok + tambah PenjualanStok
            M->>F: simpan ke berkas sementara, lalu ganti berkas utama
        alt Simpan berhasil
            F-->>M: OK
            M->>F: catatLog("Checkout ...")
            M-->>C: Penjualan
            C-->>V: Dialog struk
        else Simpan gagal
            F-->>M: IOException
            M->>M: pulihkan salinan keadaan di memori; bersihkan berkas sementara
            M-->>C: throw IOException
            C-->>V: Alert ERROR, jangan tampilkan struk
        end
    end
```

### Urutan aturan checkout

1. Pastikan keranjang tidak kosong dan setiap kuantitas bilangan bulat positif.
2. Temukan produk lewat `cariProduk(produkId)`; jika tidak ada, lempar `ProdukTidakDitemukanException`.
3. Pastikan produk aktif; jika tidak, lempar `DataTidakValidException`.
4. Pastikan stok cukup untuk setiap item. Jika satu item gagal, lempar `StokTidakCukupException` sebelum stok apa pun berubah.
5. Hitung subtotal `hargaSatuanSnapshot × kuantitas` dan total. Jika uang diterima kurang, lempar `PembayaranKurangException`.
6. Bentuk `Penjualan` dan `ItemPenjualan` memakai snapshot SKU, nama, dan harga saat checkout.
7. Setelah semua validasi lulus, kurangi stok tiap item dan buat satu `PenjualanStok` dengan jumlah bertanda negatif, stok sesudah, dan ID penjualan.
8. Simpan ke berkas sementara lalu ganti berkas utama. Jika berhasil, catat log dan kembalikan `Penjualan`; jika gagal, pulihkan salinan keadaan di memori lalu lempar `IOException`.

`ItemKeranjang` hanya objek sementara di controller/POS. Yang disimpan adalah `Penjualan` dan `ItemPenjualan`.

## Stok masuk dan penyesuaian

| Operasi | Subclass yang dibuat | Aturan |
|---|---|---|
| Stok awal produk baru | `StokAwal` | Hanya sekali saat produk dibuat; jumlah tidak negatif. |
| Stok masuk | `StokMasuk` | Jumlah positif; stok baru = stok lama + jumlah. |
| Penyesuaian | `PenyesuaianStok` | Perubahan bertanda; hasil tidak boleh di bawah nol; alasan wajib diisi. |
| Pengurangan karena transaksi | `PenjualanStok` | Dibuat otomatis oleh checkout; tidak bisa lewat form stok. |

Langkah operasi stok:

1. Controller meminta jumlah/perubahan dan alasan (dialog `TextInputDialog` untuk alasan penyesuaian).
2. Model mencari produk; jika tidak ada, lempar `ProdukTidakDitemukanException`.
3. Model memvalidasi jumlah dan hasil akhir; jika negatif, lempar `StokTidakCukupException`.
4. Model membuat subclass `PergerakanStok` yang sesuai dan menambahkan ke `daftarPergerakan`.
5. Model memperbarui stok produk, menyimpan, dan mencatat log.
6. Controller memperbarui tabel riwayat dan menampilkan Alert `INFORMATION`.
7. Jika simpan gagal, model memulihkan salinan keadaan di memori dan controller menampilkan Alert `ERROR`.

Stok awal dicatat satu kali ketika produk dibuat. Koreksi berikutnya harus melalui layar stok agar memiliki alasan dan jejak.

## Riwayat dan struk

Riwayat menampilkan transaksi yang tersimpan. Detail mengambil data dari `Penjualan` dan `ItemPenjualan`, bukan dari harga/nama katalog saat ini.

Riwayat pergerakan stok menampilkan `List<PergerakanStok>` secara polimorfis. Setiap subclass mengatur ringkasannya melalui `deskripsi()`, sehingga controller tidak perlu mengetahui tipe konkretnya:

```java
for (PergerakanStok p : model.getRiwayatPergerakan()) {
    tabelRiwayat.getItems().add(p.deskripsi()); // dynamic binding
}
```

Pemeriksaan `instanceof` untuk memenuhi materi dilakukan pada demonstrasi atau pengujian model, bukan sebagai percabangan penyajian di controller.

`produkId` boleh dipakai untuk navigasi ke katalog, tetapi bukan sumber nilai historis. Mengubah nama atau harga produk tidak mengubah total, rincian item, maupun struk lama.

## Validasi dan exception handling

Validasi dibagi dua lapis:

| Lapis | Contoh | Penanganan |
|---|---|---|
| Format (controller) | Kolom kosong, angka bukan bilangan, tanggal tidak valid | `DataTidakValidException` atau pesan langsung; Alert `WARNING`. |
| Bisnis (model) | SKU duplikat, stok kurang, uang kurang, produk nonaktif | Custom exception dari `TokoModel`; Alert `WARNING`. |
| Penyimpanan (model) | Gagal tulis/baca berkas | `IOException`; Alert `ERROR`, operasi tidak diklaim berhasil. |

Controller memakai `try-catch` untuk menangkap exception dan `finally` (atau try-with-resources) untuk menutup stream di lapisan penyimpanan. Contoh pemetaan:

```java
try {
    Penjualan penjualan = model.checkout(keranjang, uangDiterima);
    tampilkanStruk(penjualan);
} catch (StokTidakCukupException | PembayaranKurangException
         | ProdukTidakDitemukanException | DataTidakValidException e) {
    new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
} catch (IOException e) {
    new Alert(Alert.AlertType.ERROR,
            "Transaksi gagal disimpan. Perubahan dibatalkan.").showAndWait();
}
```

Tiga jenis Alert yang dipakai:

- `INFORMATION` — operasi berhasil.
- `WARNING` — input/aturan bisnis tidak valid.
- `ERROR` — kegagalan baca/tulis atau kesalahan tak terduga.

Satu dialog tambahan: `TextInputDialog` untuk alasan penyesuaian stok. Konfirmasi checkout/hapus memakai `Alert.CONFIRMATION` dan `Optional<ButtonType>`.

Log teks mencatat aktivitas berhasil, misalnya:

```text
2026-12-08 10:15:22 | PRODUK | Tambah produk SKU=KB-001 nama=Keyboard Mekanik
2026-12-08 10:20:10 | STOK | Stok masuk KB-001 +10 alasan=Pembelian
2026-12-08 10:25:44 | JUAL | Checkout PJ-0001 total=350000 item=2
```

Jika pencatatan log gagal setelah transaksi tersimpan, transaksi tetap dianggap berhasil dan controller menampilkan peringatan bahwa log tidak tertulis.
