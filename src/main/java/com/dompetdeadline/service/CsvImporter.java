package com.dompetdeadline.service;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.AppRepository;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

public class CsvImporter {

    public static int imporTransaksi(File fileCsv, DompetService service) throws Exception {
        AppRepository repo = service.getRepo();
        List<Kategori> daftarKategori = repo.findAllKategori();
        List<Tugas> daftarTugas = repo.findAllTugas();
        int berhasil = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(fileCsv, StandardCharsets.UTF_8))) {
            String baris;
            boolean header = true;

            while ((baris = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                if (baris.trim().isEmpty()) continue;

                String pemisah = baris.contains(";") ? ";" : ",";
                String[] kolom = baris.split(pemisah, -1);

                if (kolom.length >= 4) {
                    LocalDate tanggal = LocalDate.parse(kolom[0].trim());
                    String namaKategori = kolom[1].trim();
                    String jenis = kolom[2].trim().toUpperCase();
                    long jumlah = Long.parseLong(kolom[3].trim().replace(".", "").replace(",", ""));
                    String namaTugas = kolom.length >= 5 ? kolom[4].trim() : "";
                    String catatan = kolom.length >= 6 ? kolom[5].trim() : "";

                    int kategoriId = cariAtauBuatKategori(repo, daftarKategori, namaKategori, jenis);
                    Integer tugasId = cariTugasId(daftarTugas, namaTugas);

                    Transaksi tr = new Transaksi(0, tanggal, jumlah, kategoriId, tugasId, catatan);
                    repo.saveTransaksi(tr);
                    berhasil++;
                }
            }
        }
        return berhasil;
    }

    private static int cariAtauBuatKategori(AppRepository repo, List<Kategori> list, String nama, String jenis) throws Exception {
        for (Kategori k : list) {
            if (k.getNama().equalsIgnoreCase(nama) && k.getJenis().equalsIgnoreCase(jenis)) {
                return k.getId();
            }
        }
        Kategori baru = new Kategori(0, nama, jenis);
        repo.saveKategori(baru);
        List<Kategori> terbaru = repo.findAllKategori();
        list.clear();
        list.addAll(terbaru);
        for (Kategori k : list) {
            if (k.getNama().equalsIgnoreCase(nama) && k.getJenis().equalsIgnoreCase(jenis)) {
                return k.getId();
            }
        }
        return list.isEmpty() ? 1 : list.get(0).getId();
    }

    private static Integer cariTugasId(List<Tugas> list, String judulTugas) {
        if (judulTugas == null || judulTugas.isEmpty()) return null;
        for (Tugas t : list) {
            if (t.getJudul().equalsIgnoreCase(judulTugas)) {
                return t.getId();
            }
        }
        return null;
    }
}