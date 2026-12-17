# 06 — Stok

Tab Stok dipakai untuk mencatat penambahan persediaan, mengoreksi jumlah hasil pemeriksaan fisik, dan melihat perubahan historis. Riwayat menggabungkan perubahan dari tiga lokasi. Katalog membuat stok awal, tab Stok membuat penerimaan dan penyesuaian, sedangkan POS mencatat pengurangan karena penjualan.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [StokView.fxml](../../src/main/resources/com/toko/view/StokView.fxml) | Mendefinisikan pilihan produk dan jenis tindakan, jumlah, catatan, serta tabel pergerakan. |
| [StokController.java](../../src/main/java/com/toko/controller/StokController.java) | Mengatur kontrol, memvalidasi format jumlah, meminta alasan penyesuaian, dan memanggil model. |
| [TokoModel.java](../../src/main/java/com/toko/model/TokoModel.java) | Menghitung stok setelah perubahan, menolak mutasi tidak valid, dan menyimpan produk bersama catatan pergerakan. |
| [PergerakanStok.java](../../src/main/java/com/toko/model/PergerakanStok.java) | Kelas abstrak yang menyimpan ID, ID produk, SKU historis, waktu, alasan, dan stok sesudah. |
| [StokAwal](../../src/main/java/com/toko/model/StokAwal.java), [StokMasuk](../../src/main/java/com/toko/model/StokMasuk.java), [PenyesuaianStok](../../src/main/java/com/toko/model/PenyesuaianStok.java), dan [PenjualanStok](../../src/main/java/com/toko/model/PenjualanStok.java) | Menentukan tanda kuantitas dan deskripsi untuk jenis pergerakan masing-masing. |

## Penggunaan form

- **Produk** menampilkan SKU dan nama produk menggunakan `StringConverter<Produk>`. Saat pilihan berubah, label **Stok saat ini** mengambil jumlah stok dari produk yang dipilih.
- **Stok masuk** menerima bilangan bulat positif. Catatan penerimaan opsional. Bila kosong, model memakai `Pembelian`.
- **Penyesuaian stok** menerima bilangan bulat bertanda selain nol. Form menyembunyikan catatan penerimaan dan meminta alasan melalui `TextInputDialog` ketika operator menekan Simpan. Jika dialog dibatalkan, model tidak dipanggil.
- **Riwayat pergerakan** menampilkan waktu, SKU, jenis, nilai perubahan, stok sebelum, stok sesudah, dan alasan. Data awal ditampilkan dari catatan yang terakhir ditambahkan.

## Penjelasan kode

### Validasi dan penyimpanan

1. `StokController.simpan()` memastikan produk dipilih dan membaca teks jumlah dengan `Integer.parseInt(...)`. Format yang gagal menghasilkan `Alert.WARNING`.
2. Jika jenisnya penerimaan, controller memanggil `tambahStok(produkId, jumlah, catatan)`. Model menolak jumlah nol atau negatif, mengambil produk, dan menghitung `stok lama + jumlah`.
3. Jika jenisnya penyesuaian, controller meminta alasan lalu memanggil `sesuaikanStok(produkId, perubahan, alasan)`. Model menolak perubahan nol, alasan kosong, produk hilang, nilai akhir negatif, atau stok yang melampaui batas `int`. Penjumlahan stok dilakukan sebagai `long` sebelum diperiksa agar kelebihan batas tidak berputar menjadi angka lain.
4. `simpanStok(...)` membuat objek produk pengganti dengan ID yang sama, memperbarui indeks SKU, dan menambahkan objek pergerakan pada operasi `simpanPerubahan(...)`. Jika penyimpanan gagal, keadaan sebelumnya dipulihkan dan controller menampilkan `Alert.ERROR`.
5. Ketika berhasil, form membersihkan jumlah dan catatan, memanggil callback untuk menyegarkan Dashboard, lalu menampilkan informasi sukses atau peringatan bahwa log gagal ditulis. `muatUlang()` mencoba memilih kembali objek produk baru berdasarkan ID lama.

### Polimorfisme di tabel stok

Semua jenis disimpan pada `List<PergerakanStok>`. Controller memanggil metode yang sama untuk seluruh baris. Implementasi yang dipakai ditentukan oleh kelas objek pada saat program berjalan.

```java
kolomJenis.setCellValueFactory(baris ->
        new ReadOnlyStringWrapper(baris.getValue().deskripsi()));
```

`getStokSebelum()` pada kelas induk menghitung `stokSesudah - jumlahBertanda()`. Contohnya, penjualan dua unit mencatat perubahan −2. Jika stok setelahnya 3, stok sebelum dihitung menjadi `3 - (-2) = 5`. SKU dan stok adalah nilai historis yang dibaca dari catatan. `PenyesuaianStok` juga mengimplementasikan `DapatDihitung` dan `DapatDitampilkan`, dengan metode `hitungDampakStok()` dan `teksRingkasan()`.

## Diagram kelas pergerakan stok

```mermaid
classDiagram
    class PergerakanStok {
        <<abstract>>
        -String produkId
        -String skuProduk
        -int stokSesudah
        +jumlahBertanda() int
        +deskripsi() String
        +getStokSebelum() int
    }
    class DapatDihitung {
        <<interface>>
        +hitungDampakStok() int
    }
    class DapatDitampilkan {
        <<interface>>
        +teksRingkasan() String
    }
    PergerakanStok <|-- StokAwal
    PergerakanStok <|-- StokMasuk
    PergerakanStok <|-- PenyesuaianStok
    PergerakanStok <|-- PenjualanStok
    DapatDihitung <|.. PenyesuaianStok
    DapatDitampilkan <|.. PenyesuaianStok
    TokoModel "1" o-- "0..*" PergerakanStok : riwayat
```

## Diagram alur perubahan stok

```mermaid
flowchart TD
    A["Pilih produk, jenis, dan jumlah"] --> B{"Produk dan format jumlah valid?"}
    B -->|Tidak| W["Tampilkan peringatan"]
    B -->|Ya| C{"Penyesuaian stok?"}
    C -->|Tidak| D["Panggil tambahStok dengan catatan opsional"]
    C -->|Ya| N{"Perubahan berbeda dari nol?"}
    N -->|Tidak| W
    N -->|Ya| E["Minta alasan pada dialog"]
    E -->|Batal| F["Kembali ke form"]
    E -->|Diisi| G["Panggil sesuaikanStok dengan alasan"]
    D --> H{"Aturan model terpenuhi?"}
    G --> H
    H -->|Tidak| W
    H -->|Ya| I["Ganti jumlah stok dan catat pergerakan"]
    I --> J{"Data berhasil disimpan?"}
    J -->|Tidak| K["Pulihkan data dan tampilkan kesalahan"]
    J -->|Ya| L["Muat ulang tab dan tampilkan hasil"]
```

## Contoh demonstrasi

| Aksi | Stok sebelum | Perubahan | Stok setelah | Hasil |
| --- | ---: | ---: | ---: | --- |
| Tambah produk dengan stok 5 di Katalog. | 0 | +5 | 5 | `StokAwal` |
| Catat penerimaan 3 unit. | 5 | +3 | 8 | `StokMasuk` |
| Kurangi 2 unit dengan alasan **Hasil hitung ulang**. | 8 | −2 | 6 | `PenyesuaianStok` |
| Coba koreksi −7 saat stok 6. | 6 | −7 | 6 | Ditolak. Tidak ada baris baru. |
| Jual 1 unit dari POS. | 6 | −1 | 5 | `PenjualanStok` dengan nomor transaksi. |

**Poin presentasi.** Gunakan perubahan bertanda untuk menjelaskan perbedaan setiap subclass. Tunjukkan satu tabel yang dapat menampilkan semua jenis melalui metode abstrak kelas induk, lalu bedakan validasi format di controller dari aturan stok di model.

Lihat [Katalog Produk](03-katalog-produk.md), [POS / Checkout](04-pos-checkout.md), dan [Laporan](07-laporan.md).
