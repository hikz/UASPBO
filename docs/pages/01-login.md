# 01 — Login operator

Login adalah layar pertama aplikasi. Operator mengisi nama pengguna dan kata sandi, lalu JavaFX berpindah ke Dashboard setelah kredensial cocok dan data toko berhasil dimuat. Untuk presentasi, halaman ini memperkenalkan hubungan antara FXML, controller, model akun, dan navigasi JavaFX.

## Berkas dan tanggung jawab

| Berkas | Tanggung jawab |
| --- | --- |
| [LoginView.fxml](../../src/main/resources/com/toko/view/LoginView.fxml) | Mendefinisikan susunan form, kolom nama pengguna dan kata sandi, label validasi, serta tombol Masuk. |
| [LoginController.java](../../src/main/java/com/toko/controller/LoginController.java) | Membaca input, memeriksa isian, menampilkan pesan, dan memanggil callback setelah akun cocok. |
| [AkunOperator.java](../../src/main/java/com/toko/model/AkunOperator.java) | Menyimpan kredensial demo dan membandingkannya melalui `cocok(...)`. |
| [Launcher.java](../../src/main/java/com/toko/Launcher.java) | Titik masuk Java yang memanggil `Application.launch(MainApp.class, args)`. |
| [MainApp.java](../../src/main/java/com/toko/MainApp.java) | Memuat FXML, menyuntikkan akun, membaca model toko, dan mengganti scene pada stage yang sama. |
| [app.css](../../src/main/resources/com/toko/view/app.css) | Mengatur panel login, fokus kolom, tombol utama, dan pesan validasi. |

## Komponen tampilan

| Elemen | Perilaku |
| --- | --- |
| `TextField namaPengguna` | Menerima nama pengguna. Controller membuang spasi di awal dan akhir dengan `strip()`. |
| `PasswordField kataSandi` | Menyamarkan karakter ketika diketik. Nilai dibandingkan persis, termasuk spasi. |
| `Label pesanValidasi` | Menampilkan pesan ketika isian kurang atau kredensial salah. |
| Tombol **Masuk** | FXML menghubungkannya ke `#masuk`. Karena `defaultButton="true"`, Enter dapat memicu tombol ini. |

## Penjelasan kode

### Memulai scene dan menyuntikkan dependensi

`Launcher.main()` memulai siklus JavaFX. Dalam `MainApp.start(Stage)`, `FXMLLoader` membaca `LoginView.fxml` dan menyiapkan `LoginController`. Anotasi `@FXML` menghubungkan field controller dengan `fx:id` pada FXML. Setelah pemuatan, `MainApp` mengisi dependensinya lewat setter.

```java
LoginController controller = loader.getController();
controller.setAkun(new AkunOperator("operator", "toko-demo"), () -> bukaDashboard(stage));
```

Argumen pertama memberi controller model akun. Argumen kedua adalah `Runnable` yang menentukan tindakan setelah autentikasi. Controller tidak perlu mengetahui bagaimana Dashboard dibangun. Scene login dibuat dengan ukuran awal 1100 × 720. Stage memiliki ukuran minimum 900 × 600.

### Menangani tombol Masuk

1. `masuk()` mengambil nama pengguna yang sudah dirapikan dan kata sandi apa adanya.
2. Jika salah satu kosong, controller mengisi label validasi dan memindahkan fokus ke kolom kosong. Jika keduanya kosong, nama pengguna mendapat fokus terlebih dahulu.
3. Jika keduanya terisi, controller mengosongkan `PasswordField` sebelum memanggil `akun.cocok(nama, sandi)`. Variabel lokal `sandi` masih memegang nilai yang baru dibaca untuk proses perbandingan.
4. `AkunOperator.cocok(...)` menggunakan `String.equals(...)` untuk kedua string. Nama pengguna dan kata sandi peka terhadap huruf besar dan kecil.
5. Jika cocok, controller menghapus pesan dan memanggil `setelahMasuk.run()`. Jika gagal, fokus kembali ke kata sandi untuk percobaan berikutnya.

### Pindah ke Dashboard dan muat data

`bukaDashboard(stage)` memuat `DashboardView.fxml`, membuat satu `TokoModel` dengan referensi kategori dan pemasok bawaan, lalu memanggil `muatDariFile()`. Bila berkas data ditemukan dan valid, daftar yang tersimpan menggantikan keadaan awal model. Bila berkas belum ada, model memakai referensi bawaan dan daftar produk kosong. Bila FXML gagal dimuat atau berkas yang ada gagal dibaca, aplikasi menampilkan `Alert.ERROR` dan tetap di scene login. Jika berhasil, model diteruskan ke `DashboardController` dan `stage.setScene(dashboard)` mengganti isi jendela yang sama.

## Diagram alur login

```mermaid
flowchart TD
    A["Launcher menjalankan aplikasi"] --> B["MainApp membuka scene Login"]
    B --> C["Operator menekan Masuk"]
    C --> D{"Kedua kolom terisi?"}
    D -->|Tidak| E["Tampilkan pesan dan fokus ke kolom kosong"]
    E --> C
    D -->|Ya| F["Kosongkan kolom sandi dan panggil AkunOperator.cocok"]
    F --> G{"Kredensial cocok?"}
    G -->|Tidak| H["Tampilkan pesan kredensial salah"]
    H --> C
    G -->|Ya| I["Siapkan Dashboard dan muat data toko"]
    I --> J{"Pemuatan berhasil?"}
    J -->|Tidak| K["Tampilkan dialog kesalahan dan tetap di Login"]
    K --> C
    J -->|Ya| L["Pasang scene Dashboard pada stage yang sama"]
```

## Contoh demonstrasi

| Langkah | Hasil yang dapat ditunjukkan |
| --- | --- |
| Tekan **Masuk** tanpa mengisi kolom. | Label meminta nama pengguna dan kata sandi. Dashboard belum terbuka. |
| Masukkan `operator` dengan kata sandi sembarang. | Pesan kredensial salah tampil dan kolom kata sandi kosong kembali. |
| Masukkan akun demo `operator` dengan kata sandi `toko-demo`. | Stage yang sama berpindah ke Dashboard. Tab Ringkasan tampil pertama. |

**Poin presentasi.** FXML mengatur tampilan, controller mengelola event, dan model akun mengerjakan perbandingan. Callback memisahkan proses login dari proses membuka Dashboard. Kredensial pada implementasi ini adalah satu akun demo lokal yang didefinisikan di `MainApp`. Penyimpanan toko berisi data operasional setelah login.

Lanjut ke [Ringkasan](02-ringkasan.md).
