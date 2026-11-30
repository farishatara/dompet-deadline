# Dompet Deadline

Aplikasi desktop berbasis Java untuk mencatat keuangan harian sekaligus memantau tenggat tugas kuliah. Semua data disimpan secara lokal menggunakan database SQLite sehingga bisa langsung dipakai tanpa koneksi internet.

![Dashboard Dompet Deadline](screenshot.png)

## Fitur Utama

- **Dashboard Ringkasan** — Menampilkan sisa saldo bulan ini, total estimasi biaya dari tugas yang belum selesai, 3 deadline terdekat, dan riwayat transaksi terakhir.
- **Grafik Pengeluaran** — Visualisasi diagram batang untuk melihat pengeluaran terbanyak berdasarkan kategori setiap bulannya.
- **Catat Transaksi & CSV** — Tambah pemasukan atau pengeluaran yang bisa dihubungkan ke tugas tertentu. Dilengkapi fitur pencarian, filter kategori/jenis, serta impor dan ekspor file `.csv`.
- **Daftar Tugas Kuliah** — Kelola jadwal deadline tugas, tingkat prioritas, estimasi biaya pengerjaan, dan status selesai/belum.
- **Kategori Kustom** — Tambah atau ubah kategori pemasukan dan pengeluaran lengkap dengan label warnanya.
- **Mode Terang & Gelap** — Tampilan bisa diganti langsung antara tema terang dan gelap dari menu navigasi.

## Tampilan Lainnya

| Halaman Transaksi | Halaman Tugas |
| :---: | :---: |
| ![Halaman Transaksi](screenshot-transaksi.png) | ![Halaman Tugas](screenshot-tugas.png) |

| Halaman Kategori | Mode Gelap |
| :---: | :---: |
| ![Halaman Kategori](screenshot-kategori.png) | ![Mode Gelap](screenshot-darkmode.png) |

## Teknologi

- Java 17+ (Java Swing)
- FlatLaf (Tema UI)
- SQLite (Database)
- Apache Maven

## Cara Menjalankan

### Cara 1: Langsung dari File `.jar`
1. Unduh file **`dompet-deadline.jar`** di halaman [Releases](https://github.com/farishatara/dompet-deadline/releases).
2. Pastikan Java (JDK/JRE 17 ke atas) sudah terpasang di laptop.
3. Klik dua kali file `dompet-deadline.jar`, atau jalankan lewat terminal:
   ```bash
   java -jar dompet-deadline.jar
   ```

### Cara 2: Jalankan dari Source Code
```bash
git clone [https://github.com/farishatara/dompet-deadline.git](https://github.com/farishatara/dompet-deadline.git)
cd dompet-deadline
mvn compile exec:java -Dexec.mainClass="com.dompetdeadline.Main"
```

## Struktur Proyek

```text
dompet-deadline/
├── src/main/java/com/dompetdeadline/
│   ├── Main.java          # Titik awal aplikasi
│   ├── model/             # Class data (Kategori, Tugas, Transaksi)
│   ├── repository/        # Koneksi SQLite & query database
│   ├── service/           # Perhitungan saldo, deadline, dan CSV
│   └── view/              # Tampilan antarmuka (Swing)
├── pom.xml                # Konfigurasi dependency Maven
└── README.md
```

## Dibuat Oleh

**Farisha Tara Ushna Dinatama** — [@farishatara](https://github.com/farishatara)