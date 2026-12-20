# Bengkelin App

Aplikasi desktop Java Swing Bengkelin. Akses database dilakukan melalui `bengkelin-api`; aplikasi tidak membuka koneksi JDBC langsung.

## Prasyarat

- JDK 17 atau lebih baru.
- Apache dan MySQL XAMPP aktif.
- Migrasi database di `bengkelin-api/database/migrations/001_extend_bengkelin_for_app.sql` sudah diterapkan.
- Server `bengkelin-websocket` aktif untuk pembaruan realtime (API tetap berfungsi jika WebSocket sedang mati).

## Build dan jalankan (PowerShell)

Dari folder proyek `bengkelin-app`:

```powershell
javac -encoding UTF-8 -cp "lib\*" -d build (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp "build;lib\*" App
```

Default API: `http://localhost/bengkelin-api/public`. Set environment `BENGKELIN_API_URL` untuk mengganti URL tersebut dan `BENGKELIN_WS_URL` untuk mengganti alamat WebSocket (`ws://127.0.0.1:8080` secara default).

Login menggunakan akun yang sudah tersimpan pada tabel `user` di database Bengkelin.
