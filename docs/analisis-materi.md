# Analisis Materi PBO dan Kesesuaian Rancangan

## Jawaban singkat

**Tidak. Kekurangan yang saya sebut sebelumnya tidak membuat aplikasi ini menjadi "sangat advance".** Sebagian besar justru hal dasar yang memang diajarkan di modul: field `private`, getter/setter dengan validasi, model yang memegang aturan bisnis, `ArrayList`/`HashMap`, custom exception, relasi antar-object, File I/O, FXML, dan MVC.

Yang benar-benar di luar materi kuliah hanya beberapa hal: penulisan file secara atomic, `formatVersion`/migrasi data, rekonsiliasi invariant, dan risk register. Itu boleh ditunda karena tidak dinilai.

Masalah terbesar rancangan saat ini justru kebalikannya: **rancangan menghindari beberapa materi inti yang jelas-jelas ditugaskan**, yaitu inheritance, polymorphism, abstract class/interface, custom exception, `HashMap`, log teks, dan model manager MVC. Jadi fokus perbaikan sebaiknya bukan menambah fitur canggih, tetapi menyesuaikan struktur dengan materi yang sudah dipelajari.

Dokumen ini disusun dari 14 dokumen di folder Drive yang sudah diunduh. File mentahnya ada di [`materi/`](../materi/README.md), dan analisis ini merangkum tuntutan tugasnya.

> **Status revisi:** Rancangan sudah diperbarui mengikuti analisis ini. Lihat [arsitektur](arsitektur.md), [alur proses](alur-proses.md), [ruang lingkup dan layar](ruang-lingkup-dan-layar.md), serta [rencana pengerjaan](rencana-pengerjaan.md). Bagian 3 di bawah mencatat kondisi **sebelum** revisi sebagai dasar keputusan, bukan keadaan rancangan sekarang.

---

## Sumber, metode, dan keterbatasan

- Sumber: <https://drive.google.com/drive/folders/1ohKUzoI4LzDmv5wLIhbkMORHrqvCW0QK>
- Tanggal unduh: 8 Desember 2026
- Metode: ekspor setiap Google Docs ke teks melalui `export?format=txt`
- Jumlah dokumen: 14 (Pertemuan 1–7, 9–11, 13–15, dan MODUL PBO)
- Tidak ada dokumen Pertemuan 8 dan 12 di folder saat diunduh.
- Gambar, screenshot langkah praktikum, dan blok kode yang berupa gambar tidak ikut terekspor. Karena itu, analisis ini fokus pada teks yang tersedia; beberapa langkah praktikum yang hanya berupa screenshot tidak bisa diperiksa detail.
- Dokumen Pertemuan 15 yang terunduh berhenti pada glosarium dan tidak memuat bagian "Tugas" eksplisit. Kemungkinan brief UAP diumumkan terpisah. Karena itu, checklist di bawah disusun dari gabungan Tugas Pertemuan 5–14.

---

## 1. Peta materi

| Pertemuan | Fokus materi | Tugas / kriteria penting |
|---|---|---|
| 1 | Kontrak kuliah, pengenalan OOP vs prosedural, ekosistem Java | Bobot: Pretest/Postest 15%, Tugas 30%, Kuis 15%, UTP 20%, UAP 20%. Tools: NetBeans 31 + JDK 26. |
| 2 | Struktur dasar Java, JDK/JRE/JVM, tipe data, operator, `Scanner`, `JOptionPane`, `BufferedReader`, array, `if`/`switch`/loop | Membangun CLI `SmartLibrary` sederhana dengan array, menu, `while`, `switch`, dan `Scanner`. |
| 3 | Class, object, field, method, constructor, `new` | Mengubah array buku menjadi class `Buku`; membuat field, constructor, method, dan instansiasi. |
| 4 | Encapsulation, access modifier, getter/setter, `this`, overloading, `static` | Field `private`; getter/setter dengan validasi; `this`; static counter; overloading pencarian. |
| 5 | Inheritance, superclass/subclass, `extends`, `super`, overriding | Tugas: minimal 1 superclass + 2 subclass, semua field `private`, getter/setter validasi, `this`/`super`, minimal 1 static, overloading + overriding, CLI, 3–5 objek, GitHub. |
| 6 | Polymorphism compile-time/runtime, upcasting, dynamic binding | Tugas: tambah minimal 1 subclass baru (total 3 bentuk), array bertipe superclass, loop memanggil method overriding, method dengan parameter superclass, overloading, CLI, GitHub. |
| 7 | Abstract class, abstract method, interface, `implements`, multiple interface, `instanceof` | Tugas: superclass jadi abstract, minimal 1 abstract method, 2 interface, minimal 1 subclass implements 2 interface, pengecekan `instanceof`, 3–5 objek, CLI, GitHub. |
| 9 | Exception handling (`try/catch/finally`, `throw`, `throws`), custom exception, `ArrayList`, `HashMap` | Tugas: minimal 1 custom exception, `throw`/`throws`, `try-catch-finally`, ArrayList bertipe superclass, HashMap dengan `put`/`containsKey`/`get`, 3–5 objek + 2–3 data HashMap, CLI, GitHub. |
| 10 | Association, aggregation, composition, relasi antar-object | Tugas: 1 composition (komponen dibuat `new` di constructor induk), aggregation (ArrayList/HashMap di kelas induk, objek dibuat di luar), association (class transaksi/layanan dengan parameter objek), simulasi transaksi, CLI, GitHub. |
| 11 | File I/O teks, stream, `FileWriter`, `Scanner`, serialization/deserialization, `Serializable`, `serialVersionUID` | Tugas: log teks dengan `FileWriter` + `Scanner`, `implements Serializable`, `ObjectOutputStream`/`ObjectInputStream`, 3–5 objek + 1–2 log, buktikan data termuat setelah aplikasi dijalankan ulang, CLI, GitHub. |
| 13 | JavaFX: Stage, Scene, Layout, Controls, Event; programmatic dan FXML | Tugas: properti Stage, minimal 2 Scene dalam 1 Stage, 3–4 layout, 4 controls, 2–3 jenis event, integrasi dengan model/data, 3–5 objek di GUI, GitHub. |
| 14 | Form input, FXML + controller, `@FXML`/`initialize`, event parameter, validasi, error handling, Alert/Dialog | Tugas: minimal 1 form FXML + controller, 4–5 jenis input, event parameter (`getSource`, `getCode`, `getClickCount`, `consume`), 3 jenis validasi, `try-catch`, 3 jenis Alert + 1 Dialog, uji data valid dan invalid, GitHub. |
| 15 | Separation of Concerns, MVC, model manager + File I/O, code quality, code smell, refactoring, code review, debugging, testing, Javadoc, README | Tidak ada bagian tugas eksplisit di file. Materi menuntut paket `model`/`view`/`controller`, model bebas `javafx.*`, controller bebas File I/O, dependency injection, `Collections.unmodifiableList`, unit/integration/UI testing, Javadoc, README. |

### Alur keterampilan yang dibangun

Materi tidak berhenti di "membuat class". Alurnya jelas:

1. Array + menu CLI.
2. Array diganti class.
3. Class dienkapsulasi.
4. Class diturunkan (inheritance).
5. Turunan dipanggil secara polimorfis.
6. Superclass dijadikan abstract dan dilengkapi interface.
7. Error ditangani dengan custom exception.
8. Data dinamis memakai `ArrayList` dan `HashMap`.
9. Relasi object dimodelkan (composition, aggregation, association).
10. Data disimpan ke file teks dan file serialisasi.
11. Tampilan dipindah ke JavaFX.
12. Form, validasi, error, dan dialog ditambahkan.
13. Semua dipecah ke MVC, diuji, didokumentasikan, dan diunggah ke GitHub.

Rancangan aplikasi toko komputer saat ini baru kuat di langkah 1–4 dan 10–13 secara konsep. Langkah 5–9, yang justru menjadi nilai inti tugas PBO, belum terlihat di model.

---

## 2. Apa yang sebenarnya dituntut untuk nilai

| Komponen | Tuntutan minimal | Bukti yang harus terlihat |
|---|---|---|
| OOP dasar | Class, object, field, constructor, method | `Produk`, `Kategori`, `Pemasok`, `Penjualan`, `ItemPenjualan`, `PergerakanStok` |
| Encapsulation | Semua field `private`, getter/setter dengan validasi | Tidak ada field publik; setter menolak nilai tidak valid |
| Inheritance | 1 superclass + minimal 2 subclass, `extends`, `super` | Hierarki nyata, bukan class hiasan |
| Polymorphism | Referensi superclass, array/List superclass, overriding, dynamic binding | Loop `List<PergerakanStok>` memanggil method yang dioverride |
| Abstract/interface | Abstract class + abstract method, 2 interface, multiple implements, `instanceof` | `PergerakanStok` abstract; `PenyesuaianStok` implements dua interface; `instanceof` pada demonstrasi/pengujian model |
| Exception | Custom exception, `throw`, `throws`, `try-catch-finally` | `StokTidakCukupException`, `ProdukTidakDitemukanException`, dll. |
| Collection | `ArrayList` dan `HashMap` | Daftar produk/penjualan + indeks SKU/ID |
| Relasi | Composition, aggregation, association | `Penjualan` memiliki `ItemPenjualan`; `TokoModel` mengelola daftar; service transaksi menerima objek |
| File I/O | File teks + serialization/deserialization | `log-transaksi.txt` + `data-toko.dat` |
| JavaFX | Stage, 2 Scene, 3–4 layout, 4 controls, 2–3 event | Dashboard + form; `BorderPane`/`VBox`/`HBox`/`GridPane`; `ActionEvent`/`KeyEvent`/`MouseEvent` |
| Form/validasi | FXML + controller, 4–5 input, 3 validasi, 3 Alert + 1 Dialog | Form produk/POS dengan pesan error dan konfirmasi |
| MVC | Paket model/view/controller, model manager, DI, tanpa `javafx.*` di model | `MainApp` menyuntikkan `TokoModel` ke controller |
| Kualitas | Refactoring, code review, unit/integration/UI test, Javadoc, README | `TokoModelTest`, tabel uji UI, dokumentasi |

---

## 3. Kesesuaian rancangan sebelum revisi

Status: **Sesuai** = sudah ada dan cukup; **Sebagian** = ada konsepnya tetapi belum memenuhi tuntutan; **Belum** = belum ada. Tabel ini merekam kondisi **sebelum** revisi; kolom terakhir menunjukkan perubahan yang sudah diterapkan pada dokumen rancangan.

| Materi | Rancangan sebelum revisi | Status saat itu | Tindakan yang sudah diterapkan |
|---|---|---|---|
| Class/object/constructor | Model domain sudah dirancang | Sesuai | Pertahankan; tambahkan validasi di constructor |
| Encapsulation | Dokumen menyebut getter/setter, tetapi diagram menulis field `+` publik | Sebagian | Semua field `private`; getter read-only; setter dengan validasi |
| Inheritance | Secara eksplisit disebut "tidak dibutuhkan" | Belum | Wajib dibuat hierarki yang natural |
| Polymorphism | Disebut "tidak dibutuhkan" | Belum | List superclass + overriding + dynamic binding |
| Abstract/interface | Disebut "tidak wajib" | Belum | Abstract class + 2 interface + `instanceof` |
| Exception | Hanya menyebut kegagalan I/O | Sebagian | Custom exception, `throw`/`throws`, `finally` |
| ArrayList | Direncanakan | Sesuai | Pastikan dipakai untuk produk, penjualan, pergerakan |
| HashMap | Disebut opsional | Sebagian | Wajib dipakai untuk indeks SKU/ID |
| Association/aggregation/composition | Relasi domain sudah digambarkan | Sebagian | Implementasikan eksplisit dan beri nama di dokumen |
| File I/O serialization | Direncanakan | Sesuai | Tambahkan `serialVersionUID` |
| File I/O teks | Tidak ada | Belum | Tambahkan log transaksi `.txt` |
| JavaFX dasar | 9 layar direncanakan | Sebagian | Tentukan 2 scene + tab, 4 layout, 4 controls, 3 event |
| FXML + controller | Belum diputuskan | Belum | Minimal 1 form FXML + `@FXML`/`initialize` |
| Validasi/error/alert | Aturan validasi sudah ada | Sebagian | 3 jenis validasi, 3 Alert + 1 Dialog, error per field |
| MVC | Konsep MVC sudah ada, tetapi `DataToko` hanya wadah data | Sebagian | Tambahkan `TokoModel` sebagai manager + aturan + persistence |
| Dependency injection | Belum dijelaskan | Belum | `MainApp` membuat model, controller menerima `setModel()` |
| Testing | Hanya skenario manual | Sebagian | Unit/integration test model + tabel uji UI |
| Dokumentasi | README sudah ada | Sebagian | Tambahkan Javadoc dan panduan menjalankan |
| Git/GitHub | Belum ada repo | Belum | Init repo, commit per modul sesuai tugas |

### Kesimpulan tabel

Rancangan sebelum revisi sudah bagus untuk **model data toko**: ID, snapshot, relasi, dan rencana serialisasi. Yang belum ada adalah bagian yang paling banyak dinilai di PBO: **hierarki class, polymorphism, abstract/interface, custom exception, HashMap, log teks, FXML, dan model manager MVC**. Semua bagian itu sudah dimasukkan ke dokumen rancangan yang baru.

---

## 4. Klasifikasi kekurangan: mana yang "advance", mana yang dasar

| Temuan sebelumnya | Apakah fitur advance? | Diajarkan di materi? | Keputusan untuk UAS |
|---|---|---|---|
| Field publik dan setter bebas | Bukan. Ini justru pelanggaran encapsulation. | Ya, Pertemuan 4 dan 15 | **Wajib diperbaiki** |
| Aturan bisnis tersebar di controller | Bukan. Ini pelanggaran MVC. | Ya, Pertemuan 15 | **Wajib diperbaiki** dengan `TokoModel` |
| Belum ada inheritance | Bukan. Ini materi inti. | Ya, Pertemuan 5 | **Wajib ditambahkan** |
| Belum ada polymorphism | Bukan. Ini materi inti. | Ya, Pertemuan 6 | **Wajib ditambahkan** |
| Belum ada abstract/interface | Bukan. Ini materi inti. | Ya, Pertemuan 7 | **Wajib ditambahkan** |
| Belum ada custom exception | Bukan. Ini materi inti. | Ya, Pertemuan 9 | **Wajib ditambahkan** |
| `HashMap` belum dipakai | Bukan. Ini materi inti. | Ya, Pertemuan 9 | **Wajib ditambahkan** |
| Log teks belum ada | Bukan. Ini materi inti. | Ya, Pertemuan 11 | **Wajib ditambahkan** |
| FXML/DI belum diputuskan | Bukan. Ini materi inti. | Ya, Pertemuan 13–15 | **Wajib ditambahkan** |
| 9 layar terpisah | Bukan advance, tetapi over-scope. | Tidak diminta secara spesifik | **Sederhanakan** jadi 2 scene + tab/dialog |
| Dashboard dan laporan kompleks | Bukan advance, tetapi menambah waktu. | Tidak wajib sedetail itu | **Sederhanakan** |
| Berkas sementara + penggantian setelah serialisasi, `formatVersion`, migrasi data | Penggantian berkas sederhana menambah sedikit kode; versioning/migrasi adalah engineering lanjutan. | Tidak diajarkan | **Gunakan berkas sementara** agar kegagalan tulis tidak langsung merusak berkas utama; tunda versioning/migrasi |
| Pemulihan keadaan setelah simpan gagal | Perlu salinan keadaan sebelum mutasi; tidak perlu memuat ulang berkas. | Bukan tuntutan materi langsung | **Pulihkan snapshot memori** dan lempar `IOException` |
| Rekonsiliasi invariant stok | Sebagian lanjutan. | Tidak diajarkan | **Opsional**; cukup validasi dasar |
| Risk register, estimasi formal | Bukan fitur aplikasi, tapi manajemen proyek. | Tidak diajarkan | **Opsional** |
| Unit test, Javadoc, README | Bukan advance. Ini standar kualitas. | Ya, Pertemuan 15 | **Wajib** |
| Git/GitHub | Bukan advance. Ini ketentuan tugas. | Ya, semua tugas | **Wajib** |

**Kesimpulan:** prioritas tetap materi inti PBO. Rancangan kini memakai berkas sementara sebagai langkah praktis agar kegagalan serialisasi tidak langsung menimpa data tersimpan; versioning, migrasi, dan invariant kompleks tetap ditunda.

---

## 5. Rancangan ulang minimal agar sesuai materi

### 5.1 Hierarki class untuk demonstrasi OOP

Cara paling aman adalah membuat hierarki dari **pergerakan stok**, karena sudah ada di domain dan tidak menambah fitur baru.

```mermaid
classDiagram
    class PergerakanStok {
        <<abstract>>
        -String id
        -String produkId
        -LocalDateTime waktu
        -String alasan
        -String penjualanId
        +int jumlahBertanda()*
        +String deskripsi()*
    }
    class StokAwal {
        -int jumlah
        +int jumlahBertanda()
        +String deskripsi()
    }
    class StokMasuk {
        -int jumlah
        +int jumlahBertanda()
        +String deskripsi()
    }
    class PenjualanStok {
        -int kuantitas
        +int jumlahBertanda()
        +String deskripsi()
    }
    class PenyesuaianStok {
        -int perubahan
        +int jumlahBertanda()
        +String deskripsi()
    }
    PergerakanStok <|-- StokAwal
    PergerakanStok <|-- StokMasuk
    PergerakanStok <|-- PenjualanStok
    PergerakanStok <|-- PenyesuaianStok
```

Dengan desain ini:

- **Inheritance**: `PergerakanStok` menjadi superclass, empat class menjadi subclass.
- **Abstract class/method**: `PergerakanStok` abstract; `jumlahBertanda()` dan `deskripsi()` abstract.
- **Overriding**: setiap subclass mengisi `jumlahBertanda()` dan `deskripsi()`.
- **Polymorphism**: `List<PergerakanStok> daftarPergerakan` diisi semua subclass.
- **Dynamic binding**: loop `for (PergerakanStok p : daftar) { p.deskripsi(); }` memanggil versi subclass.
- **Super**: constructor subclass memanggil `super(id, produkId, waktu, alasan, penjualanId)`.
- **`instanceof`**: demonstrasi atau pengujian model memeriksa tipe, misalnya `pergerakan instanceof PenyesuaianStok`. Tampilan riwayat memakai `deskripsi()` secara polimorfis.
- **Static**: `private static int totalPergerakanDibuat` untuk counter demonstrasi.
- **Overloading**: `cariProduk(String sku)` dan `cariProduk(String kataKunci, boolean hanyaAktif)`; atau `tambahStok(int jumlah)` dan `tambahStok(int jumlah, String alasan)`.

Interface yang bisa dipakai:

```mermaid
classDiagram
    class DapatDihitung {
        <<interface>>
        +int hitungDampakStok()
    }
    class DapatDitampilkan {
        <<interface>>
        +String teksRingkasan()
    }
    PenyesuaianStok ..|> DapatDihitung
    PenyesuaianStok ..|> DapatDitampilkan
```

Hanya `PenyesuaianStok` yang mengimplementasikan kedua interface. Ini menghindari deklarasi berulang dan tetap menunjukkan multiple implements pada satu subclass. Seluruh subclass tetap menyediakan `deskripsi()` untuk penyajian riwayat melalui polymorphism.

**Alternatif hierarchy**: `ItemKatalog` abstract dengan subclass `ProdukFisik` dan `Layanan` (jasa instalasi/servis). Ini juga natural untuk toko komputer, tetapi menambah aturan stok untuk layanan. Hierarki `PergerakanStok` lebih aman karena tidak mengubah alur penjualan.

### 5.2 Model manager `TokoModel`

Pada rancangan sebelum revisi, `DataToko` hanya wadah daftar. Materi MVC menuntut model yang memegang data, aturan bisnis, dan persistence. Rancangan sekarang memakai `TokoModel` dengan tanggung jawab:

- Menyimpan `ArrayList<Produk>`, `ArrayList<Kategori>`, `ArrayList<Pemasok>`, `ArrayList<Penjualan>`, `ArrayList<PergerakanStok>`.
- Menyimpan `HashMap<String, Produk> indeksSku` dan `HashMap<String, Penjualan> indeksPenjualan`.
- Menyediakan method:
  - `tambahProduk(Produk)`
  - `cariProduk(String sku)` dan `cariProduk(String kataKunci, boolean hanyaAktif)`
  - `tambahStok(String produkId, int jumlah, String alasan)`
  - `sesuaikanStok(String produkId, int perubahan, String alasan)`
  - `checkout(List<ItemKeranjang>, long uangDiterima)`
  - `getDaftarProduk()` mengembalikan `Collections.unmodifiableList(...)`
  - `simpanKeFile()` dan `muatDariFile()`
  - `catatLog(String aktivitas)` dan `bacaLog()`
- Melempar custom exception:
  - `StokTidakCukupException`
  - `ProdukTidakDitemukanException`
  - `PembayaranKurangException`
  - `DataTidakValidException`
- Tidak mengimpor `javafx.*` sama sekali.
- Semua class yang diserialisasi memakai `implements Serializable` dan `private static final long serialVersionUID = 1L;`.

Ini bukan "advanced"; ini persis pola `PerpustakaanModel` di Pertemuan 15.

### 5.3 MVC dan struktur package

Struktur yang disarankan:

```text
src/main/java/com/toko/
├── MainApp.java
├── model/
│   ├── Produk.java
│   ├── Kategori.java
│   ├── Pemasok.java
│   ├── Penjualan.java
│   ├── ItemPenjualan.java
│   ├── PergerakanStok.java
│   ├── StokAwal.java
│   ├── StokMasuk.java
│   ├── PenjualanStok.java
│   ├── PenyesuaianStok.java
│   ├── TokoModel.java
│   └── exception/
│       ├── StokTidakCukupException.java
│       ├── ProdukTidakDitemukanException.java
│       └── PembayaranKurangException.java
├── controller/
│   ├── DashboardController.java
│   ├── FormProdukController.java
│   ├── PosController.java
│   └── ...
└── resources/com/toko/view/
    ├── DashboardView.fxml
    ├── FormProdukView.fxml
    └── ...
```

Aturan yang harus dijaga:

1. **Model** tidak boleh mengimpor `javafx.scene.*` atau `javafx.fxml.*`.
2. **Controller** tidak boleh membuka `FileOutputStream`, `FileWriter`, atau `ObjectOutputStream`.
3. **View** tidak boleh menghitung total, mengubah stok, atau menyimpan file.
4. `MainApp` membuat `TokoModel`, memuat data, lalu menyuntikkan model ke controller melalui `setModel()`.
5. Controller memvalidasi format input, memanggil method model, menangkap exception, dan menampilkan Alert.
6. Model mengembalikan daftar read-only agar tidak bisa dimutasi dari luar.

Alur sederhananya:

```text
MainApp
  ├─ new TokoModel()
  ├─ model.muatDariFile()
  ├─ FXMLLoader.load(DashboardView.fxml)
  ├─ controller = loader.getController()
  └─ controller.setModel(model)
```

### 5.4 JavaFX: dua scene + tab, bukan sembilan layar terpisah

Materi Pertemuan 13 hanya menuntut minimal 2 Scene, 3–4 layout, 4 controls, dan 2–3 event. Sembilan layar penuh tidak salah, tetapi menambah risiko dan waktu. Cara yang lebih aman:

- **Scene 1: Dashboard** (`BorderPane`) dengan sidebar (`VBox`) dan area konten.
  - Tab/menu: Katalog, POS, Riwayat, Stok, Laporan, Kategori/Pemasok.
- **Scene 2: Form Produk** (`GridPane` di dalam `VBox`).
- **Dialog**: Detail Transaksi/Struk memakai `Alert` atau dialog FXML.

Dengan pemetaan ini, semua fungsi tetap ada, tetapi jumlah scene dan navigasi jauh lebih sederhana. Jika rubrik meminta lebih dari 2 scene, pecah POS atau Riwayat menjadi scene sendiri.

Layout yang dipakai:

- `BorderPane` untuk kerangka dashboard.
- `VBox` untuk sidebar dan form vertikal.
- `HBox` untuk toolbar, baris tombol, dan status bar.
- `GridPane` untuk form produk dan form checkout.

Controls yang dipakai:

- `Label`, `TextField`, `ComboBox`, `Button`, `TableView`, `DatePicker`, `TextArea`, `Alert`.

Event yang dipakai:

- `ActionEvent` untuk tombol simpan/checkout.
- `KeyEvent` untuk Enter di kolom pencarian atau `Ctrl+S`.
- `MouseEvent` untuk double-click baris tabel membuka detail.
- `WindowEvent` untuk konfirmasi/auto-save saat jendela ditutup.

FXML minimal satu form:

- `FormProdukView.fxml` dengan `fx:controller`, `fx:id`, dan `onAction`.
- `FormProdukController` dengan `@FXML` dan `initialize()`.
- Jika memakai `module-info.java`, tambahkan `opens com.toko.controller to javafx.fxml;`.

Login tidak wajib jika rubrik tidak memintanya. Dua scene bisa berupa Dashboard dan Form Produk. Jika dosen memberi contoh Login → Dashboard, tambahkan scene login sederhana tanpa autentikasi berat.

### 5.5 Validasi, error, dan Alert

Minimal tiga jenis validasi yang bisa ditunjukkan:

1. **Presence**: nama/SKU tidak boleh kosong setelah `.trim()`.
2. **Type/range**: harga dan stok harus angka; stok tidak boleh negatif; uang diterima ≥ total.
3. **Business rule**: SKU unik; stok cukup; produk aktif; kategori/pemasok valid.

Tambahkan:

- `try-catch` untuk `NumberFormatException`, `IOException`, `ClassNotFoundException`, dan custom exception.
- `finally` untuk menutup stream atau scanner.
- 3 jenis `Alert`: `INFORMATION` (sukses), `WARNING` (validasi), `ERROR` (exception).
- 1 dialog tambahan: `TextInputDialog` untuk alasan penyesuaian stok, atau `ChoiceDialog` untuk memilih kategori.
- `Optional<ButtonType>` untuk konfirmasi checkout/hapus.

### 5.6 Pengujian, dokumentasi, dan Git

Materi Pertemuan 15 secara eksplisit menuntut kualitas kode, testing, dan dokumentasi. Minimal:

- `TokoModelTest` dengan:
  - Positive: tambah produk valid.
  - Negative: SKU duplikat, stok negatif, uang kurang.
  - Integration: simpan ke `.dat`, buat model baru, muat, pastikan data ada.
- Tabel uji UI black-box: skenario valid, kolom kosong, angka salah, stok kurang, pembayaran kurang.
- Javadoc pada class model dan method publik.
- README berisi JDK, JavaFX, Maven, dan cara menjalankan (`mvn clean javafx:run`).
- Git commit per tahap, misalnya "Tugas Praktikum Modul 13", "Tugas Praktikum Modul 14", "UAP".

---

## 6. Yang sebaiknya ditunda

Hal-hal berikut bagus untuk aplikasi nyata, tetapi tidak sepadan dengan waktu UAS dan tidak diajarkan:

- Atomic write dengan file sementara dan `ATOMIC_MOVE`.
- `formatVersion` dan migrasi file antar versi class.
- Rekonsiliasi invariant stok yang kompleks.
- Rollback deep copy seluruh `DataToko`.
- Sembilan layar penuh dengan navigator sendiri.
- Dashboard dan laporan dengan banyak metrik.
- Risk register dan estimasi formal.
- Multi-user, login/role, database, dan integrasi pembayaran.

Untuk UAS, cukup:

- Simpan ulang file setiap operasi berhasil.
- Jika gagal, tampilkan Alert dan jangan klaim sukses.
- Backup manual sebelum demo.
- Data seed yang bisa di-reset.

---

## 7. Rencana aksi ringkas

| Urutan | Pekerjaan | Bukti yang dihasilkan |
|---|---|---|
| 1 | Refactor model: `private`, constructor validasi, getter/setter, `PergerakanStok` abstract + 4 subclass | Class diagram dan kode hierarki |
| 2 | Buat `TokoModel` dengan ArrayList, HashMap, custom exception, file I/O, log teks | `TokoModel.java`, `*.dat`, `log-transaksi.txt` |
| 3 | Buat `MainApp` + FXML Dashboard/Form Produk + controller + DI | `MainApp.java`, `.fxml`, controller |
| 4 | Implementasi POS/checkout, stok, validasi, dan Alert | Alur transaksi dan bukti validasi |
| 5 | Implementasi riwayat/struk dan laporan sederhana | Tabel riwayat, struk, ringkasan |
| 6 | Tambah test model, tabel uji UI, Javadoc, README | `TokoModelTest`, dokumen uji, dokumentasi |
| 7 | Rapikan Git, commit per modul, siapkan data demo | Repo GitHub dan demo |

---

## 8. Kesimpulan

Rancangan awal aplikasi toko komputer ini **tidak terlalu advance**. Sebaliknya, ia kurang memakai materi yang diajarkan. Setelah revisi, rancangan sudah memasukkan:

- Hierarki `PergerakanStok` dengan inheritance, polymorphism, abstract class/method, dua interface, dan `instanceof`.
- Custom exception, `HashMap`, dan log teks.
- `TokoModel` sebagai model manager MVC yang memegang aturan bisnis dan penyimpanan.
- Dua scene FXML, controller, validasi, Alert/Dialog, dan dependency injection.
- Rencana unit test, tabel uji UI, Javadoc, README, dan commit Git per modul.

Kekurangan yang saya sebut sebelumnya tetap perlu dipilah:

- **Wajib, karena dasar dan dinilai:** private field, getter/setter validasi, model manager, custom exception, collections, relasi object, File I/O, FXML, MVC, testing, dokumentasi, Git.
- **Disederhanakan:** berkas sementara untuk simpan aman; versioning, migrasi, invariant kompleks, dan risk register tetap opsional.
- **Dikurangi:** sembilan layar terpisah dan dashboard/laporan dengan terlalu banyak metrik. Revisi memakai dua scene + tab + dialog.

Kalau waktu terbatas, prioritaskan hierarki `PergerakanStok`, `TokoModel`, FXML dashboard + form, dan custom exception. Empat hal itu sudah menunjukkan sebagian besar materi inti PBO sekaligus memperkuat aplikasi.

---

## Lampiran: catatan per dokumen

- **MODUL PBO** yang terunduh memuat kontrak kuliah dan Pertemuan 1–3. Dokumen pertemuan lain terpisah.
- **Pertemuan 5–7** adalah rangkaian tugas yang saling melanjutkan: inheritance → polymorphism → abstract/interface. Ketiganya harus terlihat di proyek yang sama.
- **Pertemuan 9–11** menambahkan exception, collections, relasi, dan persistence. Tugasnya masih CLI, tetapi class modelnya harus bisa dipakai ulang di JavaFX.
- **Pertemuan 13–15** memindahkan proyek ke GUI, form, validasi, dan MVC. Di sinilah model manager dan dependency injection menjadi penting.
- **Tidak ada brief UAP eksplisit** di folder. Gunakan gabungan Tugas 5–15 sebagai checklist minimum.
