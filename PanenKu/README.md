# PanenKu

Aplikasi Android untuk mencatat **biaya tanam/pakan, hasil panen, dan penjualan** hasil kebun atau ternak kecil, lalu menghitung untung atau rugi secara otomatis.

Proyek Kelompok Inovasi Aplikasi, UAS Mobile Programming, Universitas Aisyah Pringsewu.
Subtema: Pemberdayaan Masyarakat (UMKM).

## Anggota Kelompok 5

| No | Nama | NPM | Peran |
|----|------|-----|-------|
| 1 | Muhamad Adi Winata | 240201004 | Analisis masalah, solusi, dan UI/UX (layout XML, tema) |
| 2 | Muhamad Rafi Maulana | 240201001 | Data layer dan RecyclerView |
| 3 | M. Arifur Rokhman | 240201032 | ViewModel dan Navigation |
| 4 | Reza Artikamevia | 240201048 | WorkManager, pengujian, dan dokumentasi |

## Cara Menjalankan

**Memasang APK di HP Android**
1. Salin file APK ke HP, lalu buka file tersebut.
2. Izinkan pemasangan dari sumber lain bila diminta, lalu pasang.
3. Saat diminta, izinkan notifikasi (Android 13 ke atas).

**Menjalankan dari source code**
1. Buka folder proyek PanenKu (hasil clone atau unduhan) di Android Studio (File > Open).
2. Tunggu Gradle sync selesai (butuh internet pada sync pertama).
3. Jalankan di emulator atau HP (minSdk 24) dengan tombol Run.
4. Membuat APK: Build > Build Bundle(s) / APK(s) > Build APK(s).

## Daftar Fitur
- Tambah catatan: jenis (Biaya, Hasil panen, Penjualan), kategori (Kebun, Ternak), nama, jumlah, satuan, nominal, dan tanggal, dengan validasi formulir.
- Daftar catatan dengan filter Semua/Kebun/Ternak dan hapus catatan.
- Rekap total biaya, total penjualan, dan selisih untung/rugi.
- Pengingat harian pemupukan/pakan (pukul 07.00) dan rekap mingguan (pukul 08.00) lewat notifikasi.
- Data tersimpan offline di perangkat.
- Status tampilan: loading, data kosong, dan error.
- Tombol "Isi data contoh" dan "Hapus semua catatan" untuk keperluan demo.

## Teknologi dan Arsitektur
Kotlin, layout XML, Navigation Component (3 layar), ViewModel dan LiveData, Room, WorkManager, RecyclerView dengan ListAdapter dan DiffUtil, Material Components.

Alur data: `Fragment -> PanenViewModel (LiveData) -> CatatanRepository -> CatatanDao -> Room`.
CatatanRepository menjadi satu-satunya pintu data; worker di background juga memakai repository yang sama.

## Sumber dan Alat Bantu
- Pola Room, ViewModel, Navigation, dan RecyclerView mengacu pada codelab Android Kotlin Fundamentals (Google).
- Kode awal dan sebagian tampilan dibuat dengan bantuan AI (Claude, Anthropic), kemudian dipelajari, diuji, dan disesuaikan oleh kelompok.
- Ikon bawaan Android dan Material Components (Google).
