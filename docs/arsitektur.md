# Arsitektur dan Model Domain

## Prinsip rancangan

Rancangan mengikuti materi PBO Pertemuan 3–15, bukan menambah fitur di luar materi. Semua konstruksi OOP yang ditugaskan dipakai pada domain yang memang sudah ada:

- **Model** berisi class domain, aturan bisnis, koleksi, dan penyimpanan. Model tidak mengimpor `javafx.*`.
- **View** adalah berkas FXML dan komponen JavaFX. View hanya menampilkan data dan meneruskan event.
- **Controller** memvalidasi format input, memanggil `TokoModel`, menangkap exception, dan menampilkan alert. Controller tidak membuka file.
- **MainApp** membuat `TokoModel`, memuat data, lalu menyuntikkan model ke controller (dependency injection).

Batas yang dijaga:

1. Tidak ada field publik. Semua field `private`, diakses lewat getter/setter dengan validasi.
2. Model mengembalikan daftar read-only (`Collections.unmodifiableList`) agar tidak bisa diubah dari controller/view.
3. Controller tidak memakai `FileWriter`, `ObjectOutputStream`, atau `Scanner` file.
4. View tidak menghitung total, mengubah stok, atau menyimpan data.
5. Satu objek `TokoModel` dipakai bersama oleh semua controller.

## Struktur paket

```text
projek/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/toko/
    │   │   ├── MainApp.java
    │   │   ├── model/
    │   │   │   ├── Produk.java
    │   │   │   ├── Kategori.java
    │   │   │   ├── Pemasok.java
    │   │   │   ├── Penjualan.java
    │   │   │   ├── ItemPenjualan.java
    │   │   │   ├── ItemKeranjang.java
    │   │   │   ├── PergerakanStok.java
    │   │   │   ├── StokAwal.java
    │   │   │   ├── StokMasuk.java
    │   │   │   ├── PenjualanStok.java
    │   │   │   ├── PenyesuaianStok.java
    │   │   │   ├── DapatDihitung.java
    │   │   │   ├── DapatDitampilkan.java
    │   │   │   ├── TokoModel.java
    │   │   │   └── exception/
    │   │   │       ├── DataTidakValidException.java
    │   │   │       ├── ProdukTidakDitemukanException.java
    │   │   │       ├── StokTidakCukupException.java
    │   │   │       └── PembayaranKurangException.java
    │   │   ├── controller/
    │   │   │   ├── DashboardController.java
    │   │   │   ├── KatalogController.java
    │   │   │   ├── PosController.java
    │   │   │   ├── RiwayatController.java
    │   │   │   ├── StokController.java
    │   │   │   ├── LaporanController.java
    │   │   │   └── FormProdukController.java
    │   │   └── util/
    │   │       └── Format.java
    │   └── resources/com/toko/view/
    │       ├── DashboardView.fxml
    │       └── FormProdukView.fxml
    └── test/java/com/toko/model/
        └── TokoModelTest.java
```

Paket `model` tidak boleh bergantung pada `view` maupun `controller`. Arah ketergantungan: `view → controller → model`.

## Model domain

| Kelas | Data/tanggung jawab inti |
|---|---|
| `Produk` | `id`, `sku`, `nama`, `kategoriId`, `pemasokId`, `hargaJual`, `stok`, `stokMinimum`, `aktif`. Harga disimpan sebagai `long` Rupiah. Setter stok tidak publik; perubahan stok lewat `tambahStok`/`kurangiStok` yang memvalidasi. |
| `Kategori` | `id`, `nama`, `aktif`. Satu kategori dipakai banyak produk. |
| `Pemasok` | `id`, `nama`, `kontak`, `aktif`. Satu pemasok dicatat pada banyak produk. |
| `Penjualan` | `id`, `waktu`, `List<ItemPenjualan>`, `total`, `uangDiterima`, `kembalian`. Menyimpan hasil transaksi, bukan menghitung ulang dari katalog. |
| `ItemPenjualan` | `produkId`, `skuSnapshot`, `namaSnapshot`, `hargaSatuanSnapshot`, `kuantitas`, `subtotal`. Snapshot menjaga struk lama tetap sama setelah katalog berubah. |
| `ItemKeranjang` | `produkId`, `kuantitas`. Objek sementara dari POS sebelum checkout; tidak diserialisasi. |
| `PergerakanStok` | Superclass **abstract**: `id`, `produkId`, `waktu`, `alasan`, `penjualanId` opsional. Method abstract `jumlahBertanda()` dan `deskripsi()`. |
| `StokAwal` | Subclass untuk stok pertama saat produk dibuat. |
| `StokMasuk` | Subclass untuk penambahan stok dari pembelian. |
| `PenjualanStok` | Subclass untuk pengurangan stok karena transaksi. |
| `PenyesuaianStok` | Subclass untuk koreksi stok dengan alasan; mengimplementasikan dua interface. |
| `TokoModel` | Model manager: daftar `ArrayList`, indeks `HashMap`, aturan bisnis, custom exception, simpan/muat, dan log teks. |

ID menjadi penghubung antarkelas, bukan indeks posisi. `Penjualan` memiliki `ItemPenjualan` secara **composition**; `TokoModel` mengelola daftar produk/penjualan secara **aggregation**; operasi checkout menerima objek keranjang secara **association**.

```mermaid
classDiagram
    class TokoModel {
        -ArrayList~Produk~ daftarProduk
        -ArrayList~Kategori~ daftarKategori
        -ArrayList~Pemasok~ daftarPemasok
        -ArrayList~Penjualan~ daftarPenjualan
        -ArrayList~PergerakanStok~ daftarPergerakan
        -HashMap~String,Produk~ indeksSku
        -HashMap~String,Penjualan~ indeksPenjualan
        +tambahProduk(Produk)
        +cariProduk(String)
        +cariProduk(String, boolean)
        +tambahStok(String, int)
        +tambahStok(String, int, String)
        +sesuaikanStok(String, int, String)
        +checkout(List~ItemKeranjang~, long)
        +getDaftarProduk()
        +getDaftarPenjualan()
        +getRiwayatPergerakan()
        +simpanKeFile()
        +muatDariFile()
        +catatLog(String)
        +bacaLog()
    }
    class Produk {
        -String id
        -String sku
        -String nama
        -String kategoriId
        -String pemasokId
        -long hargaJual
        -int stok
        -int stokMinimum
        -boolean aktif
    }
    class Kategori {
        -String id
        -String nama
        -boolean aktif
    }
    class Pemasok {
        -String id
        -String nama
        -String kontak
        -boolean aktif
    }
    class Penjualan {
        -String id
        -LocalDateTime waktu
        -ArrayList~ItemPenjualan~ item
        -long total
        -long uangDiterima
        -long kembalian
    }
    class ItemPenjualan {
        -String produkId
        -String skuSnapshot
        -String namaSnapshot
        -long hargaSatuanSnapshot
        -int kuantitas
        -long subtotal
    }
    class PergerakanStok {
        <<abstract>>
        -String id
        -String produkId
        -LocalDateTime waktu
        -String alasan
        -String penjualanId
        -int jumlahDibuat$
        +jumlahBertanda()*
        +deskripsi()*
    }
    TokoModel "1" o-- "*" Produk
    TokoModel "1" o-- "*" Kategori
    TokoModel "1" o-- "*" Pemasok
    TokoModel "1" o-- "*" Penjualan
    TokoModel "1" o-- "*" PergerakanStok
    Kategori "1" --> "0..*" Produk : kategoriId
    Pemasok "1" --> "0..*" Produk : pemasokId
    Penjualan "1" *-- "1..*" ItemPenjualan
    Produk "1" --> "0..*" PergerakanStok : produkId
    Penjualan "0..1" --> "0..*" PergerakanStok : penjualanId
```

### Hierarki `PergerakanStok`

Hierarki ini dipilih karena setiap perubahan stok memang punya perilaku berbeda, sehingga inheritance tidak dipaksakan. Semua subclass berada dalam satu `List<PergerakanStok>` dan dipanggil secara polimorfis.

```mermaid
classDiagram
    class PergerakanStok {
        <<abstract>>
        -String id
        -String produkId
        -LocalDateTime waktu
        -String alasan
        -String penjualanId
        -int jumlahDibuat$
        +PergerakanStok(String, String, String)
        +jumlahBertanda()* int
        +deskripsi()* String
        +hitungDampakStok() int
        +teksRingkasan() String
        +getProdukId() String
        +getWaktu() LocalDateTime
    }
    class StokAwal {
        -int jumlah
        +jumlahBertanda() int
        +deskripsi() String
    }
    class StokMasuk {
        -int jumlah
        +jumlahBertanda() int
        +deskripsi() String
    }
    class PenjualanStok {
        -int kuantitas
        +jumlahBertanda() int
        +deskripsi() String
    }
    class PenyesuaianStok {
        -int perubahan
        +jumlahBertanda() int
        +deskripsi() String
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
    PergerakanStok <|-- PenjualanStok
    PergerakanStok <|-- PenyesuaianStok
    PenyesuaianStok ..|> DapatDihitung
    PenyesuaianStok ..|> DapatDitampilkan
```

Hanya `PenyesuaianStok` yang mengimplementasikan `DapatDihitung` dan `DapatDitampilkan`. Ini menghindari deklarasi interface berulang pada superclass dan subclass, sekaligus memperlihatkan dengan jelas subclass yang mengimplementasikan dua interface. Method `jumlahBertanda()` dan `deskripsi()` tetap menyediakan perilaku polimorfis untuk seluruh jenis pergerakan. Semua field tetap `private`; subclass mengakses data lewat getter/protected method, bukan field langsung.

### Peran konstruksi OOP

| Konsep | Penerapan konkret |
|---|---|
| Class, object, constructor | Semua class domain; constructor memvalidasi nilai awal. |
| Encapsulation | Field `private`; getter read-only; setter memvalidasi; daftar dikembalikan `unmodifiableList`. |
| Inheritance | `PergerakanStok` → `StokAwal`, `StokMasuk`, `PenjualanStok`, `PenyesuaianStok`. |
| `super` | Constructor subclass memanggil `super(id, produkId, alasan)`. |
| `this` | Setter dan constructor memakai `this.nama = nama`. |
| Overriding | `jumlahBertanda()` dan `deskripsi()` di setiap subclass. |
| Polymorphism | `List<PergerakanStok>` diisi semua subclass; loop memanggil `deskripsi()`. |
| Dynamic binding | Method yang dieksekusi mengikuti objek aktual, bukan tipe referensi. |
| Abstract class/method | `PergerakanStok` abstract; dua method abstract. |
| Interface | `DapatDihitung`, `DapatDitampilkan`; `PenyesuaianStok` implements keduanya. |
| `instanceof` | Demonstrasi atau pengujian model memeriksa tipe objek, misalnya `pergerakan instanceof PenyesuaianStok`; tampilan riwayat memakai `deskripsi()` secara polimorfis. |
| Static | `PergerakanStok.jumlahDibuat` sebagai counter; `getJumlahDibuat()` static. |
| Overloading | `cariProduk(String)` vs `cariProduk(String, boolean)`; `tambahStok(String, int)` vs `tambahStok(String, int, String)`. |
| Composition | `Penjualan` membuat dan memiliki `ItemPenjualan`. |
| Aggregation | `TokoModel` menyimpan daftar produk/penjualan yang objeknya dibuat di luar. |
| Association | `checkout(List<ItemKeranjang>, long)` menerima objek dari controller. |
| Collection | `ArrayList` untuk daftar; `HashMap` untuk indeks SKU dan ID penjualan. |
| Custom exception | Empat exception di paket `model.exception`. |
| File I/O | Serialisasi objek dan log teks. |

## `TokoModel`

`TokoModel` menggantikan wadah pasif `DataToko`. Model ini memegang data, aturan bisnis, dan penyimpanan; controller tidak boleh menghitung stok atau total sendiri.

### Data yang dikelola

- `ArrayList<Produk>`, `ArrayList<Kategori>`, `ArrayList<Pemasok>`, `ArrayList<Penjualan>`, `ArrayList<PergerakanStok>`.
- `HashMap<String, Produk> indeksSku` untuk pencarian SKU O(1).
- `HashMap<String, Penjualan> indeksPenjualan` untuk membuka detail berdasarkan ID.
- Kedua map bertanda `transient`; setelah `muatDariFile()` indeks dibangun ulang dengan `bangunIndeks()` agar tidak ada data ganda di berkas.

### Operasi utama

| Method | Perilaku | Exception |
|---|---|---|
| `tambahProduk(Produk)` | Validasi field, SKU unik, simpan, perbarui indeks. | `DataTidakValidException`, `IOException` |
| `cariProduk(String sku)` | Cari lewat `indeksSku`. | `ProdukTidakDitemukanException` |
| `cariProduk(String kataKunci, boolean hanyaAktif)` | Overloading; pencarian nama/SKU dengan loop dan filter aktif. | – |
| `tambahStok(String, int)` | Delegasi ke versi tiga argumen dengan alasan "Pembelian". | – |
| `tambahStok(String, int, String)` | Buat `StokMasuk`, tambah stok, simpan, log. | `ProdukTidakDitemukanException`, `DataTidakValidException`, `IOException` |
| `sesuaikanStok(String, int, String)` | Buat `PenyesuaianStok`; stok akhir tidak boleh negatif. | `StokTidakCukupException`, `ProdukTidakDitemukanException`, `IOException` |
| `checkout(List<ItemKeranjang>, long)` | Validasi semua item, bentuk `Penjualan`, buat `PenjualanStok`, simpan, log, kembalikan transaksi. | `StokTidakCukupException`, `PembayaranKurangException`, `ProdukTidakDitemukanException`, `DataTidakValidException`, `IOException` |
| `getDaftarProduk()` dan daftar lain | Kembalikan `Collections.unmodifiableList(...)`. | – |
| `simpanKeFile()` | Serialisasi seluruh model ke `data/toko-komputer.dat`. | `IOException` |
| `muatDariFile()` | Deserialisasi dan bangun ulang indeks. | `IOException`, `ClassNotFoundException` |
| `catatLog(String)` | Tambah satu baris ke `data/log-transaksi.txt` dengan `FileWriter` mode append. | `IOException` |
| `bacaLog()` | Baca log dengan `Scanner`. | `IOException` |

### Custom exception

| Exception | Kapan dilempar |
|---|---|
| `DataTidakValidException` | Nama/SKU kosong, harga negatif, jumlah nol, data referensi tidak valid. |
| `ProdukTidakDitemukanException` | SKU/ID tidak ada di katalog. |
| `StokTidakCukupException` | Kuantitas melebihi stok atau penyesuaian membuat stok negatif. |
| `PembayaranKurangException` | Uang diterima kurang dari total. |

Semua exception diturunkan dari `Exception` (checked) agar controller wajib menanganinya. Controller menangkap exception lalu memetakan ke Alert: `WARNING` untuk kesalahan input, `ERROR` untuk kegagalan penyimpanan.

## Alur MVC dan dependency injection

`MainApp` memuat `LoginView.fxml` saat aplikasi dibuka dan menyuntikkan `AkunOperator` ke `LoginController`. Model akun memeriksa kredensial. Setelah login berhasil, `MainApp` membuka dashboard dan membuat satu `TokoModel` untuk alur toko.

```text
MainApp
  ├─ new TokoModel()
  ├─ model.muatDariFile()
  ├─ FXMLLoader.load("DashboardView.fxml")
  ├─ DashboardController controller = loader.getController()
  └─ controller.setModel(model)
```

1. View mengirim event (tombol, Enter, double-click) ke controller.
2. Controller memeriksa format input dan memanggil method `TokoModel`.
3. Model memvalidasi aturan bisnis, mengubah data, menyimpan, dan mencatat log.
4. Controller menampilkan hasil: dialog struk, Alert sukses, atau pesan kesalahan.
5. Setelah operasi berhasil, controller meminta ulang daftar read-only dan memperbarui tabel.

`MainApp` juga menyuntikkan model yang sama ke controller lain saat berpindah scene. Tidak ada controller yang membuat `new TokoModel()` sendiri.

**Urutan inisialisasi controller:** `FXMLLoader.load()` memanggil `initialize()` sebelum `MainApp` sempat memanggil `setModel()`. Karena itu, `initialize()` hanya menyiapkan kolom tabel, pilihan ComboBox, dan event; `setModel(TokoModel)` menyimpan referensi model lalu memuat data ke tabel. Jangan mengakses model dari `initialize()` sebelum model disuntikkan.

## Penyimpanan lokal

| Berkas | Isi | Mekanisme |
|---|---|---|
| `data/toko-komputer.dat` | Seluruh keadaan `TokoModel` (produk, kategori, pemasok, penjualan, pergerakan). | `ObjectOutputStream` / `ObjectInputStream`. |
| `data/log-transaksi.txt` | Riwayat aktivitas: tambah produk, stok masuk, penyesuaian, checkout. | `FileWriter` append + `Scanner` untuk membaca. |

Aturan:

- Semua class yang diserialisasi memakai `implements Serializable` dan `private static final long serialVersionUID = 1L;`.
- `TokoModel` juga `Serializable`; map indeks `transient` dan dibangun ulang setelah muat.
- Simpan dilakukan setelah setiap operasi yang mengubah data, bukan hanya saat aplikasi ditutup.
- Jika berkas belum ada, aplikasi mulai dengan daftar kosong dan data contoh yang ditandai sebagai demonstrasi.
- Jika baca gagal, tampilkan error dan jangan diam-diam mengganti dengan data kosong.
- Sebelum demo, salin `data/toko-komputer.dat` sebagai cadangan manual.

### Kebijakan kegagalan simpan

Checkout dan perubahan stok memakai urutan **validasi dulu, ubah kemudian**. Sebelum mutasi, model menyimpan salinan keadaan yang akan berubah. Data baru ditulis ke berkas sementara; berkas utama baru diganti setelah serialisasi selesai. Jika penulisan atau penggantian gagal, keadaan di memori dipulihkan dari salinan tadi, berkas sementara dibersihkan, lalu model melempar `IOException`. Dengan begitu pemulihan tidak bergantung pada `muatDariFile()` atau keberadaan file sebelumnya.

Controller menampilkan Alert `ERROR` dan tidak menampilkan struk/sukses. Penggantian berkas memakai `Files.move` dengan `REPLACE_EXISTING` dan mencoba `ATOMIC_MOVE`; bila atomic move tidak didukung, gunakan penggantian biasa. Ini melindungi berkas utama dari kegagalan serialisasi sebelum proses penggantian, tetapi bukan transaksi database dan tidak menjamin pemulihan dari kerusakan perangkat atau listrik mati pada semua sistem berkas. Log teks dicatat setelah data utama berhasil disimpan; kegagalan log dilaporkan terpisah.

## Batasan yang disengaja

- Satu akun operator demo lokal pada satu komputer. Kredensial demo ditentukan di `MainApp`. Jaringan, basis data, dan pengelolaan akun berada di luar cakupan.
- Serialisasi satu berkas; bukan pengganti database.
- Tidak ada retur, pembayaran elektronik, barcode, atau cetak perangkat keras.
- Tidak ada versioning berkas atau migrasi data.
- Fokus kualitas ada pada pemisahan MVC, validasi, exception, pengujian model, Javadoc, dan riwayat Git.
