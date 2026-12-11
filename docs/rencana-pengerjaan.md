# Rencana Pengerjaan dan Pemetaan Materi

Urutan ini disusun agar setiap tugas kuliah meninggalkan artefak yang bisa dipakai ulang, bukan dibuang. Model dan penyimpanan diselesaikan sebelum banyak layar, sehingga JavaFX tinggal menampilkan data yang sudah benar.

## Alat dan persiapan

- NetBeans 31 dan JDK 26.
- JavaFX SDK 26 (atau dependensi Maven JavaFX).
- Git dan akun GitHub untuk unggahan tugas.
- Struktur proyek mengikuti [arsitektur](arsitektur.md): paket `model`, `controller`, `view` (FXML), dan `test`.

## Tahapan yang disarankan

| Tahap | Hasil yang dapat diperiksa | Materi yang digunakan |
|---|---|---|
| 1. Setup proyek | Proyek NetBeans/Maven berjalan, `MainApp` menampilkan Stage kosong, repo Git dibuat. | Struktur dasar Java, Stage/Scene, Git. |
| 2. Model dasar | `Produk`, `Kategori`, `Pemasok`, `Penjualan`, `ItemPenjualan`, `ItemKeranjang` dengan field `private`, constructor, getter/setter, dan validasi. | Class/object, constructor, `this`, encapsulation, composition. |
| 3. Hierarki pergerakan | `PergerakanStok` abstract + `StokAwal`, `StokMasuk`, `PenjualanStok`, `PenyesuaianStok`; `PenyesuaianStok` mengimplementasikan `DapatDihitung` dan `DapatDitampilkan`; demo `instanceof` di model/test. | Inheritance, `super`, overriding, polymorphism, abstract, interface, `instanceof`. |
| 4. `TokoModel` | Daftar `ArrayList`, indeks `HashMap`, overloading `cariProduk`/`tambahStok`, custom exception, daftar read-only. | Encapsulation, collections, exception, overloading, relasi aggregation/association. |
| 5. Penyimpanan | `simpanKeFile`/`muatDariFile` dengan serialization; log teks dengan `FileWriter`/`Scanner`; `serialVersionUID`; kebijakan gagal simpan. | File I/O, serialization, `try-catch-finally`, `throw`/`throws`. |
| 6. Login, dashboard, dan MVC | `LoginView.fxml` + `LoginController`; `DashboardView.fxml` + `DashboardController`; `MainApp` menyuntikkan `AkunOperator` dan `TokoModel` ke controller terkait. | JavaFX dasar, FXML, event, dependency injection, MVC. |
| 7. Scene form produk | `FormProdukView.fxml` + `FormProdukController`; validasi presence/format/bisnis; 3 Alert + `TextInputDialog`. | Form input, `@FXML`, `initialize()`, validasi, error handling, dialog. |
| 8. Operasi toko | POS/checkout, stok masuk/penyesuaian, riwayat + struk, laporan sederhana; semua memanggil `TokoModel`. | Event handling, collection, exception, relasi object, MVC. |
| 9. Kualitas dan demo | `TokoModelTest`, tabel uji UI, Javadoc, README, data contoh, commit per modul, skrip demo. | Testing, refactoring, dokumentasi, code review. |

Setiap tahap diakhiri commit dengan pesan yang jelas, misalnya `Tugas Praktikum Modul 5 - Inheritance`, `Tugas Praktikum Modul 13 - JavaFX Dasar`, dan `UAP - Final`.

## Pemetaan topik kuliah ke rancangan

Pemetaan ini disusun setelah membaca 14 dokumen di [`materi/`](../materi/README.md), bukan hanya judul folder.

| Pertemuan/topik | Penggunaan praktis dalam aplikasi |
|---|---|
| 2. Struktur dasar Java, tipe data, operator, array, control flow, `Scanner` | Field `String`/`int`/`long`, perhitungan total dan kembalian, `if`/`switch` untuk jenis stok, loop tabel dan pencarian. `Scanner` dipakai membaca log, bukan input utama. |
| 3. Class, object, field, method, constructor, `new` | Semua class domain dan objek `Produk`, `Penjualan`, `PergerakanStok`. |
| 4. Encapsulation, access modifier, getter/setter, `this`, `static`, overloading | Field `private`, setter validasi, `this` di constructor, counter static di `PergerakanStok`, overloading `cariProduk` dan `tambahStok`. |
| 5. Inheritance, `extends`, `super`, overriding | `PergerakanStok` → empat subclass; constructor subclass memanggil `super`; `jumlahBertanda()` dan `deskripsi()` di-override. |
| 6. Polymorphism, upcasting, dynamic binding | `List<PergerakanStok>` berisi semua subclass; loop memanggil `deskripsi()`; parameter/return bertipe superclass. |
| 7. Abstract class/method, interface, multiple implements, `instanceof` | `PergerakanStok` abstract; `PenyesuaianStok implements` `DapatDihitung` dan `DapatDitampilkan`; `instanceof` di demonstrasi/pengujian model. |
| 9. Exception, custom exception, `try-catch-finally`, `ArrayList`, `HashMap` | Empat custom exception; `try-catch` di controller; `finally` saat menutup stream; `ArrayList` untuk daftar; `HashMap` untuk indeks SKU dan penjualan. |
| 10. Association, aggregation, composition | `Penjualan` composition dengan `ItemPenjualan`; `TokoModel` aggregation daftar; checkout association dengan `ItemKeranjang`. |
| 11. File I/O, stream, serialization/deserialization | `ObjectOutputStream`/`ObjectInputStream` untuk `data/toko-komputer.dat`; `FileWriter`/`Scanner` untuk `data/log-transaksi.txt`; `Serializable` + `serialVersionUID`. |
| 13. JavaFX: Stage, Scene, layout, controls, event, FXML | Scene login, dashboard, dan form produk, `BorderPane`/`VBox`/`HBox`/`GridPane`, `PasswordField`/`TableView`/`ComboBox`/`DatePicker`, `ActionEvent`/`KeyEvent`/`MouseEvent`/`WindowEvent`. |
| 14. Form, event parameter, validasi, error, Alert/Dialog | Form produk dan checkout; `@FXML`/`initialize`; tiga jenis validasi; tiga Alert + `TextInputDialog`; `getSource`/`getCode`/`getClickCount`. |
| 15. Separation of concerns, MVC, code quality, testing, dokumentasi | Paket `model`/`view`/`controller`; model bebas `javafx.*`; controller bebas File I/O; dependency injection; unit test; Javadoc; README. |

## Checklist tuntutan tugas

| Tuntutan | Artefak | Bukti saat demo |
|---|---|---|
| 1 superclass + minimal 2 subclass | `PergerakanStok` + 4 subclass | Class diagram dan kode `extends`. |
| Semua field `private` + getter/setter validasi | Semua class model | Kode dan penolakan nilai tidak valid. |
| `this`, `super`, `static` | Constructor/setter, subclass, counter | Kode dan jumlah pergerakan yang bertambah. |
| Overloading + overriding | `cariProduk`, `tambahStok`, `deskripsi` | Dua pemanggilan berbeda dan hasil polimorfis. |
| Array/List bertipe superclass + upcasting | `List<PergerakanStok>` | Tabel riwayat berisi campuran subclass. |
| Abstract class + abstract method | `PergerakanStok` | Tidak bisa `new PergerakanStok(...)`. |
| 2 interface + multiple implements | `DapatDihitung`, `DapatDitampilkan` | `PenyesuaianStok implements` keduanya. |
| `instanceof` | Demonstrasi atau pengujian model | Memeriksa tipe subclass; tampilan riwayat menggunakan `deskripsi()` polimorfis. |
| Custom exception + `throw`/`throws` | Empat exception | Checkout stok kurang/uang kurang ditolak. |
| `try-catch-finally` | Controller dan penyimpanan | Pesan error dan stream tertutup. |
| `ArrayList` + `HashMap` | `TokoModel` | Daftar dan pencarian SKU cepat. |
| Composition, aggregation, association | `Penjualan`, `TokoModel`, `checkout` | Struk tetap ada setelah produk diubah. |
| File teks + serialization | `.dat` dan `.txt` | Data dan log masih ada setelah restart. |
| Minimal 2 Scene, 4 layout, 4 controls, 3 event | FXML + controller | Perpindahan Login → Dashboard ↔ Form Produk. |
| Form FXML + `@FXML`/`initialize` | `FormProdukView.fxml` | Form terbuka dan tersimpan. |
| 3 validasi + 3 Alert + 1 Dialog | Form/checkout/stok | Uji input kosong, angka salah, stok kurang. |
| MVC + dependency injection | Paket dan `MainApp` | Model yang sama dipakai semua controller. |
| Testing + Javadoc + README | `TokoModelTest`, dokumentasi | Perintah uji dan penjelasan proyek. |
| Git/GitHub | Repo dan commit | Riwayat commit per modul. |

## Skenario uji penerimaan demonstrasi

Sebelum mencoba fitur toko, buka aplikasi dan pastikan kolom kosong serta kredensial salah menampilkan pesan di login. Masuk dengan akun demo untuk membuka dashboard.

1. Tambahkan kategori dan pemasok, lalu buat produk dengan SKU unik. Produk muncul di katalog.
2. Coba simpan SKU duplikat, harga negatif, dan form wajib kosong; aplikasi menolak dengan Alert `WARNING` dan tidak menyimpan.
3. Catat stok masuk dan penyesuaian; stok akhir benar, `StokMasuk`/`PenyesuaianStok` muncul di riwayat, dan alasan penyesuaian tercatat.
4. Buat penjualan berhasil; stok berkurang, `PenjualanStok` tercatat, item menyimpan snapshot, dan total/kembalian benar.
5. Coba checkout dengan stok kurang, kuantitas tidak valid, serta uang kurang; tidak ada stok atau transaksi parsial yang tersimpan.
6. Ubah nama/harga produk setelah transaksi; struk lama tetap menampilkan snapshot.
7. Tampilkan riwayat pergerakan; `deskripsi()` tiap subclass menghasilkan ringkasan melalui dynamic binding. Tunjukkan `instanceof` terpisah pada demonstrasi atau pengujian model.
8. Tutup dan jalankan ulang aplikasi; data dari `.dat` dan log `.txt` masih ada.
9. Tampilkan ringkasan dashboard dan laporan untuk rentang tanggal yang memiliki transaksi.
10. Jalankan `TokoModelTest`; uji positif, negatif, dan integration simpan-muat lulus.

## Catatan pengerjaan

- Jangan menambah layar penuh baru sebelum model dan penyimpanan stabil.
- Jangan memindahkan aturan stok/total ke controller demi mempercepat UI; semua aturan tetap di `TokoModel`.
- Jika waktu terbatas, prioritaskan tahap 2–5, lalu scene 1 + form. Tahap 8 bisa disederhanakan, tetapi checkout dan stok tidak boleh dihilangkan.
- Simpan salinan `data/toko-komputer.dat` sebelum demo dan sebelum mengubah struktur class.
