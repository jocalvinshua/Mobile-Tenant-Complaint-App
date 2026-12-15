# Mobile Tenant Complaint App

## 1. Deskripsi Project

Aplikasi ini dirancang untuk mempermudah penghuni kost dalam menyampaikan dan mengelola laporan pengaduan terkait kondisi kamar maupun fasilitas kost. Aplikasi ini bertujuan untuk menggantikan proses pengaduan secara manual yang sering kali kurang terorganisir. Melalui aplikasi, penghuni dapat membuat laporan, melihat detail pengaduan, serta memantau perkembangan penanganan laporan berdasarkan status yang tersedia.

Scoope project ini berpusat pada pengelolaan data pengaduan secara sederhana dengan memanfaatkan penyimpanan lokal pada perangkat Android.

## 2. Tujuan Aplikasi

Tujuan utama pengembangan:
- Mempermudah penghuni kost dalam menyampaikan keluhan atau kerusakan fasilitas.
- Membantu pencatatan laporan pengaduan agar lebih terstruktur.
- Memudahkan pemantauan status dan perkembangan setiap pengaduan.
- Menyediakan sistem pengelolaan pengaduan yang sederhana dan mudah digunakan.

## 3. Fitur Utama

Beberapa fitur utama yang tersedia meliputi:

- **Tambah Pengaduan:** Membuat laporan baru dengan mengisi nama pelapor, judul, deskripsi, dan nomor kamar.
- **Lihat Pengaduan:** Menampilkan daftar laporan pengaduan yang telah tersimpan.
- **Detail Pengaduan:** Melihat informasi lengkap dari setiap laporan.
- **Edit Pengaduan:** Memperbarui informasi laporan yang sudah dibuat.
- **Hapus Pengaduan:** Menghapus laporan yang tidak diperlukan melalui konfirmasi.
- **Status Pengaduan:** Memantau perkembangan laporan melalui tiga status, yaitu Pending, Ongoing, dan Done.

## 4. Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Kotlin | Bahasa pemrograman utama |
| Jetpack Compose | Membangun antarmuka aplikasi |
| Material 3 | Komponen dan desain antarmuka |
| Room Database | Penyimpanan data secara lokal |
| Kotlin Coroutines | Menjalankan proses asynchronous |
| Flow & StateFlow | Mengelola perubahan dan aliran data |
| ViewModel | Mengelola state dan logika aplikasi |
| Navigation Compose | Mengatur navigasi antarhalaman |
| KSP | Pemrosesan anotasi untuk Room |

## 5. Arsitektur Aplikasi

Aplikasi ini menerapkan pola arsitektur **MVVM (Model-View-ViewModel)** untuk memisahkan tampilan, logika aplikasi, dan pengelolaan data.

Alur arsitektur aplikasi:

```text
Jetpack Compose (UI)
        |
        v
    ViewModel
  (StateFlow)
        |
        v
    Repository
        |
        v
       DAO
        |
        v
   Room Database
```

Setiap komponen memiliki tanggung jawab masing-masing:
- **UI:** Menampilkan halaman dan menerima interaksi pengguna.
- **ViewModel:** Mengelola state serta menghubungkan UI dengan data.
- **Repository:** Menjadi perantara antara ViewModel dan sumber data.
- **DAO:** Menyediakan operasi untuk mengakses dan mengelola data.
- **Room Database:** Menyimpan data pengaduan secara lokal pada perangkat.

## 6. Struktur Data

KostCare menggunakan Room Database dengan Entity `Complaint` untuk menyimpan informasi pengaduan.

Data yang disimpan meliputi:

| Atribut | Keterangan |
|---|---|
| id | Identitas unik pengaduan |
| reporterName | Nama penghuni atau pelapor |
| title | Judul pengaduan |
| description | Deskripsi permasalahan |
| roomNumber | Nomor kamar penghuni |
| createdAt | Waktu pembuatan laporan |
| status | Status penanganan pengaduan |

Status pengaduan terdiri dari:
- **Pending:** Laporan telah dibuat dan menunggu penanganan.
- **Ongoing:** Laporan sedang dalam proses penanganan.
- **Done:** Laporan telah selesai ditangani.

## 7. Implementasi Aplikasi

Aplikasi memiliki tiga halaman utama:

1. **Complaint List:** Menampilkan daftar pengaduan yang tersimpan.
2. **Complaint Detail:** Menampilkan informasi lengkap dari pengaduan yang dipilih.
3. **Complaint Form:** Digunakan untuk menambahkan maupun mengubah data pengaduan.

Navigasi antarhalaman menggunakan Navigation Compose, sedangkan pengelolaan data dilakukan melalui ViewModel dan Room Database.

Aplikasi juga menerapkan validasi input, konfirmasi penghapusan menggunakan AlertDialog, serta pengelolaan perubahan data agar informasi yang tersimpan dapat ditampilkan kembali ketika aplikasi digunakan.

## 8. Pengujian

Pengujian dilakukan untuk memastikan fungsi utama aplikasi berjalan sesuai kebutuhan,

Link Presentasi: https://www.canva.com/design/DAHdzGVpR0k/tjplqUqccIZfOkEJe_F9Fw/
