# 03 — Katalog Produk

Katalog menampilkan daftar barang dan menjadi pintu masuk untuk menambah, mengubah, atau menonaktifkan produk. Untuk pembagian delapan halaman presentasi, **Form Produk** dibahas sebagai alur dari Katalog. Secara teknis form memiliki scene sendiri dan kembali ke scene Dashboard ketika operator menyimpan atau membatalkan.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [KatalogView.fxml](../../src/main/resources/com/toko/view/KatalogView.fxml) dan [KatalogController.java](../../src/main/java/com/toko/controller/KatalogController.java) | Mendefinisikan tabel, pencarian, filter kategori, pemilihan baris, dan aksi produk. |
| [FormProdukView.fxml](../../src/main/resources/com/toko/view/FormProdukView.fxml) dan [FormProdukController.java](../../src/main/java/com/toko/controller/FormProdukController.java) | Menyediakan satu form untuk mode tambah dan ubah, serta memvalidasi format input. |
| [Produk.java](../../src/main/java/com/toko/model/Produk.java) | Menyimpan ID, SKU, nama, referensi kategori dan pemasok, harga jual, stok, stok minimum, dan status aktif. |
| [TokoModel.java](../../src/main/java/com/toko/model/TokoModel.java) | Mencari produk, memvalidasi aturan bisnis, memelihara indeks SKU, dan menyimpan perubahan. |
| [MainApp.java](../../src/main/java/com/toko/MainApp.java) | Membuka Form Produk di stage yang sama dan menyiapkan alur kembali ke Dashboard. |

## Kontrol dan aksi pengguna

| Kontrol | Perilaku |
| --- | --- |
| `pencarian` | Menyaring produk ketika teks berubah. Kata kunci bisa berupa bagian SKU atau nama tanpa membedakan huruf besar dan kecil. |
| `filterKategori` | Membatasi hasil berdasarkan ID kategori. Pilihan kosong berarti semua kategori. **Reset filter** mengosongkan kata kunci dan pilihan. |
| `TableView<Produk> tabel` | Menampilkan SKU, nama, kategori, harga Rupiah, stok, dan status. Produk nonaktif tetap terlihat di sini. |
| **Tambah produk** | Memanggil callback dengan nilai `null` sehingga form dibuka dalam mode tambah. |
| **Ubah** atau klik ganda pada baris | Mengirim objek produk terpilih ke form untuk mengisi data yang sudah ada. Tombol Ubah aktif setelah baris dipilih. |
| **Nonaktifkan** | Meminta konfirmasi. Aksi tersedia untuk produk aktif yang sedang dipilih. Produk tetap tersimpan dan menjadi nonaktif. |

## Penjelasan kode

### Pencarian dan pengisian kolom

`KatalogController.initialize()` memasang `cellValueFactory` pada kolom. Kolom kategori membaca nama dari daftar kategori menggunakan `kategoriId` milik produk. Nilai harga tetap berupa angka di kolom, sedangkan `TableCell` menampilkan hasil `Format.rupiah(...)`. `muatUlang()` menggabungkan pencarian model dengan filter kategori di view.

```java
Kategori kategori = filterKategori.getValue();
tabel.getItems().setAll(model.cariProduk(pencarian.getText(), false).stream()
        .filter(produk -> kategori == null || kategori.getId().equals(produk.getKategoriId()))
        .toList());
tabel.sort();
```

Pemanggilan `cariProduk(kataKunci, false)` mencari sebagian nama atau SKU dan mengikutsertakan produk nonaktif. Metode overload `cariProduk(String sku)` punya tujuan berbeda. Metode tersebut mencari satu SKU melalui `HashMap` dengan kunci yang dirapikan dan diubah ke huruf besar. Saat nama kategori berubah, `muatUlangKategori()` mengganti isi pilihan dan mencoba mempertahankan pilihan sebelumnya melalui ID.

### Mode tambah dan ubah

`FormProdukController.setModel(...)` mengambil pilihan kategori dan pemasok dari model. Dalam mode tambah, operator mengisi stok awal. Dalam mode ubah, form mengisi data lama dan kolom stok berubah menjadi **Stok saat ini** yang hanya bisa dibaca. Form masih mengizinkan pembaruan stok minimum dan status aktif. Koreksi kuantitas stok dilakukan di tab Stok.

1. `simpan()` memeriksa SKU, nama, kategori, dan pemasok. Harga dibaca dengan `Long.parseLong(...)`. Stok dan stok minimum dibaca dengan `Integer.parseInt(...)`.
2. Konstruktor `Produk` menolak SKU atau nama kosong dan angka negatif. `TokoModel.validasiProduk(...)` memastikan SKU unik dan referensi kategori serta pemasok tersedia.
3. Mode tambah memanggil `tambahProduk(...)`. Model membuat UUID baru, menambah produk dan indeks SKU, serta merekam satu `StokAwal` termasuk jika nilainya nol.
4. Mode ubah memanggil `ubahProduk(...)`. Model membuat objek pengganti dengan ID dan stok yang sama. Jika SKU berubah, indeks menghapus kunci lama dan memasukkan kunci baru.
5. Jika simpan berhasil, callback memuat ulang tab dan mengembalikan operator ke Dashboard. **Batal** memakai callback kembali tanpa menjalankan operasi tulis.

### Nonaktifkan dan penyimpanan

`nonaktifkan()` membuka `Alert.CONFIRMATION`. Setelah operator memilih OK, model mengganti produk dengan objek berstatus `aktif = false`. Riwayat tetap terhubung melalui ID produk. Produk tidak ditawarkan dalam pencarian POS, yang meminta hanya produk aktif. Form Ubah dapat mengaktifkan produk kembali melalui kotak centang **Produk aktif**.

Operasi tambah, ubah, dan nonaktifkan menggunakan `simpanPerubahan(...)`. Jika data utama gagal disimpan, model memulihkan daftar dan indeks. Form menampilkan dialog kesalahan penyimpanan. Kesalahan isian atau aturan bisnis ditampilkan pada label validasi di form.

## Diagram alur tambah dan ubah

```mermaid
flowchart TD
    A["Pilih tambah atau ubah di Katalog"] --> B["MainApp membuka Form Produk"]
    B --> C["Isi data dan tekan Simpan"]
    C --> D{"Isian lengkap dan format angka valid?"}
    D -->|Tidak| E["Tampilkan pesan pada form"]
    E --> C
    D -->|Ya| F{"Produk sudah ada?"}
    F -->|Tidak| G["tambahProduk membuat ID baru dan StokAwal"]
    F -->|Ya| H["ubahProduk memakai ID dan stok lama"]
    G --> I{"Aturan bisnis dan simpan berhasil?"}
    H --> I
    I -->|Tidak| J["Tampilkan pesan dan biarkan form terbuka"]
    J --> C
    I -->|Ya| K["Muat ulang tab dan kembali ke Dashboard"]
```

## Contoh demonstrasi

1. Buat produk dengan SKU `DEMO-KB-01`, nama **Keyboard Demo**, harga `100000`, stok awal 5, dan stok minimum 4.
2. Cari `demo-kb` dan pilih kategori yang sesuai. Gunakan **Reset filter** untuk melihat seluruh produk.
3. Coba menambahkan `demo-kb-01` lagi untuk menunjukkan validasi SKU. Tambahkan spasi di sekeliling SKU untuk memperagakan normalisasi.
4. Ubah harga menjadi `125000`. Tunjukkan bahwa stok masih 5 dan tab Stok tidak menambah catatan stok awal kedua.
5. Nonaktifkan produk, lalu lihat statusnya di Katalog dan hasil pencariannya di POS.

**Poin presentasi.** FXML dipakai kembali dalam dua mode. ID internal menjaga identitas produk ketika SKU atau nama berubah. JavaFX memeriksa kelengkapan serta format, sementara model menjaga keunikan SKU dan integritas data.

Lihat [Kategori](08-kategori.md), [Stok](06-stok.md), dan [POS / Checkout](04-pos-checkout.md).
