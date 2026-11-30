package com.dompetdeadline.repository;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_PATH = System.getProperty("user.home") + File.separator + "dompet_deadline.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initDatabase() {
        String sqlKategori = """
            CREATE TABLE IF NOT EXISTS kategori (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                jenis TEXT NOT NULL
            );
        """;
        String sqlTugas = """
            CREATE TABLE IF NOT EXISTS tugas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                judul TEXT NOT NULL,
                mata_kuliah TEXT NOT NULL,
                tenggat TEXT NOT NULL,
                prioritas TEXT NOT NULL,
                selesai INTEGER NOT NULL DEFAULT 0
            );
        """;
        String sqlTransaksi = """
            CREATE TABLE IF NOT EXISTS transaksi (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tanggal TEXT NOT NULL,
                jumlah INTEGER NOT NULL,
                kategori_id INTEGER NOT NULL,
                tugas_id INTEGER,
                catatan TEXT,
                FOREIGN KEY (kategori_id) REFERENCES kategori(id),
                FOREIGN KEY (tugas_id) REFERENCES tugas(id) ON DELETE SET NULL
            );
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(sqlKategori);
            stmt.execute(sqlTugas);
            stmt.execute(sqlTransaksi);

            var rs = stmt.executeQuery("SELECT COUNT(*) FROM kategori");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO kategori (nama, jenis) VALUES " +
                        "('Uang Saku', 'PEMASUKAN'), " +
                        "('Beasiswa / Honor', 'PEMASUKAN'), " +
                        "('Makan & Minum', 'PENGELUARAN'), " +
                        "('Print & Fotokopi', 'PENGELUARAN'), " +
                        "('Buku & Alat Tulis', 'PENGELUARAN'), " +
                        "('Kuota & Internet', 'PENGELUARAN');");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}