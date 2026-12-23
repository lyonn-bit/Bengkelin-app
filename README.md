# Bengkelin App

Aplikasi desktop Java Swing Bengkelin. Akses database dilakukan melalui `bengkelin-api`; aplikasi tidak membuka koneksi JDBC langsung.

## 🔗 Related Repositories

Project **Bengkelin** dikembangkan menggunakan arsitektur terpisah yang terdiri dari tiga komponen utama yang saling terintegrasi:

| Komponen | Repository |
|---|---|
| Desktop Application (Java Swing) | [Bengkelin App](https://github.com/lyonn-bit/Bengkelin-app) |
| Backend API | [Bengkelin API](https://github.com/lyonn-bit/Bengkelin-api) |
| Realtime Communication | [Bengkelin WebSocket](https://github.com/lyonn-bit/Bengkelin-websocket) |

### Architecture Overview

- **Bengkelin App:** Antarmuka desktop yang digunakan oleh pengguna untuk mengakses fitur aplikasi.
- **Bengkelin API:** Menangani komunikasi antara aplikasi desktop dan database.
- **Bengkelin WebSocket:** Menangani komunikasi realtime untuk pembaruan informasi dan status pelayanan.

Ketiga repository tersebut merupakan bagian dari satu ekosistem aplikasi Bengkelin.

## Prasyarat

- JDK 17 atau lebih baru.
- Apache dan MySQL XAMPP aktif.
- Migrasi database yang diperlukan sudah diterapkan, termasuk
  `bengkelin-api/database/migrations/003_soft_cancel_transactions.sql` untuk fitur
  pembatalan transaksi.
- Server `bengkelin-websocket` aktif untuk pembaruan realtime (API tetap berfungsi jika WebSocket sedang mati).

## Build dan jalankan (PowerShell)

Dari folder proyek `bengkelin-app`:

```powershell
javac -encoding UTF-8 -cp "lib\*" -d build (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp "build;lib\*" App
```

Default API: `http://localhost/bengkelin-api/public`. Set environment `BENGKELIN_API_URL` untuk mengganti URL tersebut dan `BENGKELIN_WS_URL` untuk mengganti alamat WebSocket (`ws://127.0.0.1:8080` secara default).

Login menggunakan akun yang sudah tersimpan pada tabel `user` di database Bengkelin.

## Modul pelayanan dan transaksi

Menu **Pelayanan & Pergantian Ban** menyediakan pendaftaran, antrean, proses pergantian,
monitoring, dan notifikasi realtime. Menu **Transaksi Penjualan** menyediakan pembuatan
transaksi dari pelayanan selesai, perhitungan, pembayaran, riwayat, dan cetak bukti.
Keduanya ditampilkan sesuai hak akses `pelayanan` dan `transaksi`.

Modul desktop menggunakan endpoint berikut pada `bengkelin-api`:

- `GET api/pelayanan` untuk daftar pelayanan; `POST api/pelayanan` untuk pendaftaran
  (payload: `id_pelanggan`, `id_kendaraan`, `id_produk`, `qty`, `nomor_antrean`).
- `PUT api/pelayanan` untuk memperbarui status pelayanan
  (payload: `id_pelayanan`, `status`; status yang dipakai: `Dikerjakan` dan `Selesai`).
- `GET api/transaksi` untuk riwayat transaksi; `POST api/transaksi` untuk membuat
  transaksi (payload: `id_pelanggan`, opsional `id_pelayanan`, dan `items` berisi
  `id_produk` serta `qty`).
- `PUT api/transaksi` untuk konfirmasi pembayaran
  (payload: `id_transaksi`, `metode_pembayaran`, `uang_diterima`, dan
  `status_pembayaran: "Lunas"`).
- `DELETE api/transaksi?id={id}` untuk membatalkan transaksi belum lunas. Data
  tetap tersimpan dengan status `Dibatalkan`; transaksi lunas tidak dapat dibatalkan.

Respons daftar menggunakan format `{ "success": true, "data": [...] }`. Data transaksi
sebaiknya menyertakan `id_transaksi`, `id_pelayanan`, `total_bayar` (atau `total`),
`status_pembayaran`, dan `metode_pembayaran`; endpoint update perlu menerbitkan
notifikasi realtime untuk menjaga layar tetap mutakhir.
