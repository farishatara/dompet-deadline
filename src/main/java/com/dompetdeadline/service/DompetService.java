package com.dompetdeadline.service;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.AppRepository;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class DompetService {
    private final AppRepository repo;

    public DompetService() {
        this.repo = new AppRepository();
    }

    public AppRepository getRepo() { return repo; }

    public long hitungSisaUangBulan(YearMonth bulan, List<Transaksi> transaksiList, Map<Integer, Kategori> kategoriMap) {
        long pemasukan = 0;
        long pengeluaran = 0;
        for (Transaksi t : transaksiList) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)) {
                Kategori k = kategoriMap.get(t.getKategoriId());
                if (k != null) {
                    if ("PEMASUKAN".equalsIgnoreCase(k.getJenis())) pemasukan += t.getJumlah();
                    else pengeluaran += t.getJumlah();
                }
            }
        }
        return pemasukan - pengeluaran;
    }

    public long hitungBiayaTugas(int tugasId, List<Transaksi> transaksiList, Map<Integer, Kategori> kategoriMap) {
        long total = 0;
        for (Transaksi t : transaksiList) {
            if (t.getTugasId() != null && t.getTugasId() == tugasId) {
                Kategori k = kategoriMap.get(t.getKategoriId());
                if (k != null && "PENGELUARAN".equalsIgnoreCase(k.getJenis())) {
                    total += t.getJumlah();
                }
            }
        }
        return total;
    }

    public long hitungTotalBiayaTugasAktif(List<Tugas> tugasList, List<Transaksi> transaksiList, Map<Integer, Kategori> kategoriMap) {
        Set<Integer> aktifIds = tugasList.stream()
                .filter(t -> !t.isSelesai())
                .map(Tugas::getId)
                .collect(Collectors.toSet());
        long total = 0;
        for (Transaksi t : transaksiList) {
            if (t.getTugasId() != null && aktifIds.contains(t.getTugasId())) {
                Kategori k = kategoriMap.get(t.getKategoriId());
                if (k != null && "PENGELUARAN".equalsIgnoreCase(k.getJenis())) {
                    total += t.getJumlah();
                }
            }
        }
        return total;
    }

    public List<Tugas> getTigaTenggatTerdekat(List<Tugas> tugasList) {
        return tugasList.stream()
                .filter(t -> !t.isSelesai())
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .limit(3)
                .collect(Collectors.toList());
    }

    public List<Tugas> getTugasMendesak24Jam(List<Tugas> tugasList, LocalDateTime sekarang) {
        return tugasList.stream()
                .filter(t -> !t.isSelesai())
                .filter(t -> {
                    long menit = Duration.between(sekarang, t.getTenggat()).toMinutes();
                    return menit >= 0 && menit <= 24 * 60;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Long> getPengeluaranPerKategori(YearMonth bulan, List<Transaksi> transaksiList, Map<Integer, Kategori> kategoriMap) {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Transaksi t : transaksiList) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)) {
                Kategori k = kategoriMap.get(t.getKategoriId());
                if (k != null && "PENGELUARAN".equalsIgnoreCase(k.getJenis())) {
                    hasil.merge(k.getNama(), t.getJumlah(), Long::sum);
                }
            }
        }
        return hasil;
    }

    public void eksporCsv(File file, List<Transaksi> transaksiList, Map<Integer, Kategori> kategoriMap, Map<Integer, Tugas> tugasMap) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("tanggal,kategori,jenis,jumlah,tugas_terkait,catatan");
            for (Transaksi t : transaksiList) {
                Kategori k = kategoriMap.get(t.getKategoriId());
                Tugas tg = t.getTugasId() != null ? tugasMap.get(t.getTugasId()) : null;
                String namaKat = k != null ? k.getNama() : "-";
                String jenis = k != null ? k.getJenis() : "-";
                String namaTugas = tg != null ? tg.getJudul() : "";
                String catatan = t.getCatatan() != null ? t.getCatatan().replace(",", ";") : "";
                pw.printf("%s,%s,%s,%d,%s,%s%n", t.getTanggal(), namaKat, jenis, t.getJumlah(), namaTugas, catatan);
            }
        }
    }
}