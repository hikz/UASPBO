# 08 — Kategori

Pada program, tab ini bernama **Kategori & Pemasok**. Kategori mengelompokkan produk untuk pilihan form dan filter katalog. Pemasok menyimpan nama dan kontak opsional sebagai referensi produk. Keduanya dibahas sebagai satu halaman karena dikelola dalam tab yang sama.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [ReferensiView.fxml](../../src/main/resources/com/toko/view/ReferensiView.fxml) | Mendefinisikan `SplitPane` yang berisi tabel kategori dan tabel pemasok dengan tombol Tambah, Ubah, dan Hapus masing-masing. |
| [ReferensiController.java](../../src/main/java/com/toko/controller/ReferensiController.java) | Menangani formulir dialog, konfirmasi, status tombol, pesan kesalahan, dan pemuatan ulang tabel. |
| [Kategori.java](../../src/main/java/com/toko/model/Kategori.java) dan [Pemasok.java](../../src/main/java/com/toko/model/Pemasok.java) | Objek referensi dengan ID dan nama. Pemasok juga menyimpan kontak. |
| [Produk.java](../../src/main/java/com/toko/model/Produk.java) | Menyimpan `kategoriId` dan `pemasokId` yang merujuk pada kedua daftar. |
| [TokoModel.java](../../src/main/java/com/toko/model/TokoModel.java) | Memvalidasi nama, mempertahankan hubungan berdasarkan ID, menjaga aturan penghapusan, dan menyimpan perubahan. |
| [KatalogController.java](../../src/main/java/com/toko/controller/KatalogController.java) dan [FormProdukController.java](../../src/main/java/com/toko/controller/FormProdukController.java) | Memakai daftar kategori dan pemasok terkini di filter serta form produk. |

## Aksi dan dialog

| Jenis data | Tambah atau ubah | Hapus |
| --- | --- | --- |
| **Kategori** | `TextInputDialog` meminta nama. Ketika mengubah data, dialog diisi dengan nama kategori terpilih. | `Alert.CONFIRMATION` meminta persetujuan sebelum model mengecek apakah kategori masih dipakai. |
| **Pemasok** | `Dialog<ButtonType>` dengan `GridPane` berisi nama dan kontak opsional. Ketika mengubah data, kedua kolom diisi dari baris yang dipilih. | Dialog konfirmasi bekerja sama seperti pada kategori. |

`ReferensiController.initialize()` menghubungkan kolom ke getter model. Tombol Ubah dan Hapus di kedua tabel terikat pada ketersediaan pilihan. Saat belum memilih baris, tombol tersebut nonaktif. Dialog memakai jendela utama sebagai pemilik. Menutup dialog atau menekan Batal tidak menjalankan operasi simpan.

## Penjelasan kode

### Membuat, memperbarui, dan menghapus berdasarkan ID

1. `tambahKategori(...)` dan `tambahPemasok(...)` membuat UUID dan memvalidasi nama. Nama wajib terisi, spasi tepi dibuang, dan duplikat ditolak tanpa membedakan huruf besar atau kecil dalam daftar sejenis. Kontak pemasok boleh kosong. Nilai kontak hanya dirapikan sebagai teks.
2. `ubahKategori(...)` dan `ubahPemasok(...)` mengambil objek berdasarkan ID, memvalidasi nilai baru, dan mengganti entri dengan objek baru ber-ID sama. Pemeriksaan nama duplikat mengabaikan entri itu sendiri. Karena produk menyimpan ID referensi, produk tetap terhubung setelah nama referensi diubah.
3. `hapusKategori(...)` dan `hapusPemasok(...)` memeriksa seluruh daftar produk. Jika ada produk yang masih menggunakan ID referensi, model melempar `DataTidakValidException`. Produk nonaktif tetap ikut diperiksa. Agar referensi bisa dihapus, pindahkan produk yang masih merujuknya ke kategori atau pemasok lain lewat Form Produk.

Contoh pemeriksaan pada penghapusan kategori.

```java
Kategori kategori = cariKategori(id);
if (daftarProduk.stream().anyMatch(produk -> id.equals(produk.getKategoriId()))) {
    throw new DataTidakValidException(
            "Kategori masih dipakai produk. Ubah kategori produk sebelum menghapusnya.");
}
simpanPerubahan(() -> daftarKategori.remove(kategori), "KATEGORI", "Hapus " + kategori.getNama());
```

### Menjalankan aksi simpan dan menyegarkan tampilan

Controller membungkus keenam operasi tambah, ubah, dan hapus melalui `simpan(Perubahan perubahan)`. `Perubahan` adalah functional interface yang memungkinkan lambda meneruskan operasi dengan kemungkinan `DataTidakValidException` atau `IOException`. Setelah operasi model berhasil, controller memuat ulang kedua tabel lalu memanggil callback Dashboard.

Dashboard menyegarkan pilihan kategori pada Katalog. Filter mempertahankan pilihan berdasarkan ID jika referensi masih tersedia. Saat Form Produk dibuka, daftar kategori dan pemasok diambil lagi dari model yang sudah diperbarui. Pada penyimpanan berhasil, model mencatat operasi dengan jenis log `KATEGORI` atau `PEMASOK`. Kontak pemasok disimpan bersama objek pemasok di berkas data.

| Kondisi | Respons |
| --- | --- |
| Nama kosong, nama duplikat, atau referensi masih dipakai. | `Alert.WARNING` berisi pesan dari model. |
| Berkas utama gagal disimpan. | Model memulihkan daftar referensi dan controller menampilkan `Alert.ERROR`. |
| Berkas utama tersimpan tetapi log gagal ditulis. | Tabel tetap menampilkan data baru dan controller menampilkan peringatan log. |

## Diagram hubungan data

```mermaid
erDiagram
    KATEGORI ||--o{ PRODUK : mengelompokkan
    PEMASOK ||--o{ PRODUK : memasok
    KATEGORI {
        string id
        string nama
    }
    PEMASOK {
        string id
        string nama
        string kontak
    }
    PRODUK {
        string id
        string sku
        string kategoriId
        string pemasokId
    }
```

Diagram menunjukkan hubungan logis antarobjek Java. Produk memakai satu kategori dan satu pemasok. Satu kategori atau pemasok dapat dipakai oleh banyak produk, atau belum dipakai sama sekali.

## Diagram alur pemeliharaan referensi

```mermaid
flowchart TD
    A["Pilih aksi di tabel kategori atau pemasok"] --> B{"Aksi hapus?"}
    B -->|Tidak| C["Isi nama dan kontak opsional untuk pemasok"]
    B -->|Ya| D["Tampilkan konfirmasi hapus"]
    C -->|Batal| X["Kembali ke tabel"]
    D -->|Batal| X
    C -->|OK| E["Model memeriksa nama dan duplikat"]
    D -->|OK| F["Model memeriksa pemakaian ID pada semua produk"]
    E --> G{"Aturan terpenuhi?"}
    F --> G
    G -->|Tidak| H["Tampilkan peringatan"]
    G -->|Ya| I["Simpan data referensi"]
    I -->|Gagal| J["Pulihkan daftar dan tampilkan kesalahan"]
    I -->|Berhasil| K["Muat ulang tabel dan filter katalog"]
```

## Contoh demonstrasi

1. Buat kategori **Aksesori Demo** dan pemasok **Mitra Demo**. Biarkan kontak pemasok kosong untuk menunjukkan bahwa kolom itu opsional.
2. Buka Form Produk dan pilih kedua nilai baru. Simpan satu produk untuk membuat hubungan referensi.
3. Ubah nama kategori menjadi **Aksesori Komputer**. Kembali ke Katalog dan lihat produk tetap terkait dengan kategori tersebut.
4. Coba hapus kategori atau pemasok yang masih dirujuk produk. Jelaskan pesan model dan mengapa aturan ini juga berlaku untuk produk nonaktif.
5. Tambahkan satu kategori cadangan tanpa produk, lalu hapus. Bandingkan hasilnya dengan kategori yang sedang dipakai.

**Poin presentasi.** ID menjaga hubungan antarobjek, sedangkan nama dapat diperbarui. Validasi penghapusan ada di model sehingga melewati dialog saja tidak cukup untuk menghapus referensi yang masih diperlukan. Lihat pengujian terkait di [TokoModelTest](../../src/test/java/com/toko/model/TokoModelTest.java).

Kembali ke [Katalog Produk](03-katalog-produk.md).
