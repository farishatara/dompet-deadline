package com.dompetdeadline.repository;

import com.dompetdeadline.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AppRepository {

    public List<Kategori> findAllKategori() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis, nama";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(rs.getInt("id"), rs.getString("nama"), rs.getString("jenis")));
            }
        }
        return list;
    }

    public void saveKategori(Kategori k) throws SQLException {
        String sql = k.getId() == 0
                ? "INSERT INTO kategori (nama, jenis) VALUES (?, ?)"
                : "UPDATE kategori SET nama = ?, jenis = ? WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getJenis());
            if (k.getId() != 0) ps.setInt(3, k.getId());
            ps.executeUpdate();
        }
    }

    public void deleteKategori(int id) throws SQLException {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM kategori WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Tugas> findAllTugas() throws SQLException {
        List<Tugas> list = new ArrayList<>();
        String sql = "SELECT id, judul, mata_kuliah, tenggat, prioritas, selesai FROM tugas ORDER BY selesai ASC, tenggat ASC";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Tugas(
                        rs.getInt("id"),
                        rs.getString("judul"),
                        rs.getString("mata_kuliah"),
                        LocalDateTime.parse(rs.getString("tenggat")),
                        rs.getString("prioritas"),
                        rs.getInt("selesai") == 1
                ));
            }
        }
        return list;
    }

    public void saveTugas(Tugas t) throws SQLException {
        String sql = t.getId() == 0
                ? "INSERT INTO tugas (judul, mata_kuliah, tenggat, prioritas, selesai) VALUES (?, ?, ?, ?, ?)"
                : "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, prioritas = ?, selesai = ? WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getJudul());
            ps.setString(2, t.getMataKuliah());
            ps.setString(3, t.getTenggat().toString());
            ps.setString(4, t.getPrioritas());
            ps.setInt(5, t.isSelesai() ? 1 : 0);
            if (t.getId() != 0) ps.setInt(6, t.getId());
            ps.executeUpdate();
        }
    }

    public void deleteTugas(int id) throws SQLException {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tugas WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Transaksi> findAllTransaksi() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT id, tanggal, jumlah, kategori_id, tugas_id, catatan FROM transaksi ORDER BY tanggal DESC, id DESC";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int tId = rs.getInt("tugas_id");
                Integer tugasId = rs.wasNull() ? null : tId;
                list.add(new Transaksi(
                        rs.getInt("id"),
                        LocalDate.parse(rs.getString("tanggal")),
                        rs.getLong("jumlah"),
                        rs.getInt("kategori_id"),
                        tugasId,
                        rs.getString("catatan")
                ));
            }
        }
        return list;
    }

    public void saveTransaksi(Transaksi tr) throws SQLException {
        String sql = tr.getId() == 0
                ? "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)"
                : "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tr.getTanggal().toString());
            ps.setLong(2, tr.getJumlah());
            ps.setInt(3, tr.getKategoriId());
            if (tr.getTugasId() == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, tr.getTugasId());
            ps.setString(5, tr.getCatatan());
            if (tr.getId() != 0) ps.setInt(6, tr.getId());
            ps.executeUpdate();
        }
    }

    public void deleteTransaksi(int id) throws SQLException {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}