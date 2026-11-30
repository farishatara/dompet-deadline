package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.DompetService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final JLabel lblSisaUang = new JLabel("Rp 0");
    private final JLabel lblBiayaTugasAktif = new JLabel("Rp 0");
    private final JLabel lblJumlahTugasAktif = new JLabel("0 Tugas Mendesak");

    private final JPanel listTenggatBox = new JPanel();
    private final JPanel listTransaksiBox = new JPanel();
    private final GrafikBatangPanel grafikPanel = new GrafikBatangPanel();
    private final JComboBox<YearMonth> cbBulan = new JComboBox<>();

    private static final Color[] PILL_COLORS = {
            new Color(0xFF9F1C), // Amber Orange
            new Color(0x2EC4B6), // Emerald Teal
            new Color(0x9B5DE5), // Soft Violet
            new Color(0x1677FF), // Electric Blue
            new Color(0xF15BB5)  // Coral Pink
    };

    public DashboardPanel(Runnable onBulanChanged) {
        setLayout(new BorderLayout(14, 14));
        setOpaque(false);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        // Baris atas: subjudul & filter bulan grafik
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel subTitle = new JLabel("Ringkasan Keuangan & Tenggat Kuliah");
        subTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        subTitle.setForeground(BlueTheme.TEXT_MUTED);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        JLabel lblPilihBulan = new JLabel("Bulan Grafik:");
        lblPilihBulan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPilihBulan.setForeground(BlueTheme.TEXT_DARK);

        YearMonth now = YearMonth.now();
        for (int i = 0; i < 6; i++) {
            cbBulan.addItem(now.minusMonths(i));
        }
        cbBulan.addActionListener(e -> onBulanChanged.run());
        filterPanel.add(lblPilihBulan);
        filterPanel.add(cbBulan);

        topBar.add(subTitle, BorderLayout.WEST);
        topBar.add(filterPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Grid Utama: Atas 3 Kartu, Bawah 2 Kartu (Grafik + Transaksi Terakhir)
        JPanel mainGrid = new JPanel(new GridLayout(2, 1, 14, 14));
        mainGrid.setOpaque(false);

        // --- BARIS ATAS: 3 KARTU ---
        JPanel topCards = new JPanel(new GridLayout(1, 3, 14, 14));
        topCards.setOpaque(false);

        // Kartu 1: Sisa Uang Bulan Ini
        JPanel cardSaldo = buatKartuDasar("SISA UANG BULAN INI");
        lblSisaUang.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblSisaUang.setForeground(BlueTheme.TEXT_DARK);
        JLabel lblSaldoHint = new JLabel("Pemasukan dikurangi pengeluaran bulan ini");
        lblSaldoHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSaldoHint.setForeground(BlueTheme.TEXT_MUTED);
        cardSaldo.add(lblSisaUang, BorderLayout.CENTER);
        cardSaldo.add(lblSaldoHint, BorderLayout.SOUTH);

        // Kartu 2: Total Biaya Tugas Aktif
        JPanel cardTugas = buatKartuDasar("TOTAL BIAYA TUGAS AKTIF");
        lblBiayaTugasAktif.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblBiayaTugasAktif.setForeground(BlueTheme.BLUE_PRIMARY);

        JPanel badgeTugasWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeTugasWrap.setOpaque(false);
        lblJumlahTugasAktif.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblJumlahTugasAktif.setForeground(new Color(0x09223B));
        lblJumlahTugasAktif.setOpaque(true);
        lblJumlahTugasAktif.setBackground(new Color(0x4CF2FF));
        lblJumlahTugasAktif.setBorder(new EmptyBorder(5, 12, 5, 12));
        badgeTugasWrap.add(lblJumlahTugasAktif);

        cardTugas.add(lblBiayaTugasAktif, BorderLayout.CENTER);
        cardTugas.add(badgeTugasWrap, BorderLayout.SOUTH);

        // Kartu 3: 3 Tenggat Terdekat dengan Pill Badge
        JPanel cardTenggat = buatKartuDasar("3 TENGGAT TERDEKAT");
        listTenggatBox.setLayout(new BoxLayout(listTenggatBox, BoxLayout.Y_AXIS));
        listTenggatBox.setOpaque(false);
        listTenggatBox.setBorder(new EmptyBorder(6, 0, 0, 0));
        cardTenggat.add(listTenggatBox, BorderLayout.CENTER);

        topCards.add(cardSaldo);
        topCards.add(cardTugas);
        topCards.add(cardTenggat);

        // --- BARIS BAWAH: GRAFIK (KIRI) + TRANSAKSI TERAKHIR (KANAN) ---
        JPanel bottomCards = new JPanel(new GridBagLayout());
        bottomCards.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 14);
        bottomCards.add(grafikPanel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        JPanel cardTransaksi = buatKartuDasar("TRANSAKSI TERAKHIR");
        listTransaksiBox.setLayout(new BoxLayout(listTransaksiBox, BoxLayout.Y_AXIS));
        listTransaksiBox.setOpaque(false);
        listTransaksiBox.setBorder(new EmptyBorder(8, 0, 0, 0));
        cardTransaksi.add(listTransaksiBox, BorderLayout.CENTER);
        bottomCards.add(cardTransaksi, gbc);

        mainGrid.add(topCards);
        mainGrid.add(bottomCards);
        add(mainGrid, BorderLayout.CENTER);
    }

    private JPanel buatKartuDasar(String judul) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(BlueTheme.BG_CARD);
        card.setBorder(BlueTheme.cardBorder());
        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(BlueTheme.TEXT_MUTED);
        card.add(lblTitle, BorderLayout.NORTH);
        return card;
    }

    public void updateData(DompetService service, List<Tugas> tugasList, List<Transaksi> transaksiList, Map<Integer, Kategori> kategoriMap) {
        YearMonth bulanSekarang = YearMonth.now();
        long sisa = service.hitungSisaUangBulan(bulanSekarang, transaksiList, kategoriMap);
        long biayaAktif = service.hitungTotalBiayaTugasAktif(tugasList, transaksiList, kategoriMap);

        lblSisaUang.setText(BlueTheme.formatRupiah(sisa));
        lblBiayaTugasAktif.setText(BlueTheme.formatRupiah(biayaAktif));

        // Render 3 Tenggat Terdekat
        listTenggatBox.removeAll();
        List<Tugas> terdekat = service.getTigaTenggatTerdekat(tugasList);
        lblJumlahTugasAktif.setText(terdekat.size() + " Tenggat Terdekat");

        if (terdekat.isEmpty()) {
            JLabel kosong = new JLabel("Semua tugas sudah selesai!");
            kosong.setFont(BlueTheme.FONT_BODY);
            kosong.setForeground(BlueTheme.TEXT_MUTED);
            listTenggatBox.add(kosong);
        } else {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM HH:mm", new Locale("id", "ID"));
            for (int i = 0; i < terdekat.size(); i++) {
                Tugas t = terdekat.get(i);
                Color pillColor = PILL_COLORS[i % PILL_COLORS.length];
                String matkul = bacaTeksAman(t, "Mata Kuliah", "getMataKuliah", "getMatkul", "getPrioritas");
                listTenggatBox.add(buatItemTenggat(t.getJudul(), matkul, t.getTenggat().format(fmt), pillColor));
                if (i < terdekat.size() - 1) {
                    listTenggatBox.add(Box.createVerticalStrut(8));
                }
            }
        }
        listTenggatBox.revalidate();
        listTenggatBox.repaint();

        // Render 4 Transaksi Terakhir
        listTransaksiBox.removeAll();
        if (transaksiList == null || transaksiList.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada catatan transaksi.");
            kosong.setFont(BlueTheme.FONT_BODY);
            kosong.setForeground(BlueTheme.TEXT_MUTED);
            listTransaksiBox.add(kosong);
        } else {
            int limit = Math.min(4, transaksiList.size());
            for (int i = 0; i < limit; i++) {
                Transaksi tr = transaksiList.get(i);
                int katId = bacaAngkaAman(tr, "getKategoriId", "getIdKategori");
                Kategori kat = kategoriMap.get(katId);
                String namaKat = (kat != null) ? bacaTeksAman(kat, "Umum", "getNama", "getNamaKategori") : "Umum";
                String desc = bacaTeksAman(tr, "Transaksi", "getDeskripsi", "getKeterangan", "getJudul", "getCatatan");
                String tgl = bacaTanggalAman(tr);
                Color pillColor = PILL_COLORS[Math.abs(namaKat.hashCode()) % PILL_COLORS.length];

                listTransaksiBox.add(buatItemTransaksi(desc, namaKat, tgl, pillColor));
                if (i < limit - 1) {
                    listTransaksiBox.add(Box.createVerticalStrut(8));
                }
            }
        }
        listTransaksiBox.revalidate();
        listTransaksiBox.repaint();

        YearMonth bulanGrafik = (YearMonth) cbBulan.getSelectedItem();
        if (bulanGrafik == null) {
            bulanGrafik = bulanSekarang;
        }
        grafikPanel.setData(service.getPengeluaranPerKategori(bulanGrafik, transaksiList, kategoriMap));
    }

    private String bacaTeksAman(Object obj, String fallback, String... methodNames) {
        if (obj == null) return fallback;
        for (String name : methodNames) {
            try {
                Method m = obj.getClass().getMethod(name);
                Object val = m.invoke(obj);
                if (val != null && !val.toString().trim().isEmpty()) {
                    return val.toString();
                }
            } catch (Exception ignored) {
            }
        }
        return fallback;
    }

    private int bacaAngkaAman(Object obj, String... methodNames) {
        if (obj == null) return -1;
        for (String name : methodNames) {
            try {
                Method m = obj.getClass().getMethod(name);
                Object val = m.invoke(obj);
                if (val instanceof Number) {
                    return ((Number) val).intValue();
                }
            } catch (Exception ignored) {
            }
        }
        return -1;
    }

    private String bacaTanggalAman(Object obj) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM", new Locale("id", "ID"));
        for (String name : new String[]{"getTanggal", "getWaktu", "getCreatedAt"}) {
            try {
                Method m = obj.getClass().getMethod(name);
                Object val = m.invoke(obj);
                if (val instanceof LocalDate) {
                    return ((LocalDate) val).format(fmt);
                } else if (val instanceof LocalDateTime) {
                    return ((LocalDateTime) val).format(fmt);
                } else if (val != null) {
                    String s = val.toString();
                    return s.length() >= 10 ? s.substring(0, 10) : s;
                }
            } catch (Exception ignored) {
            }
        }
        return "-";
    }

    private JPanel buatItemTenggat(String judul, String matkul, String waktu, Color badgeColor) {
        JPanel row = new JPanel(new BorderLayout(6, 2));
        row.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblJudul.setForeground(BlueTheme.TEXT_DARK);

        JLabel lblWaktu = new JLabel(waktu);
        lblWaktu.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblWaktu.setForeground(BlueTheme.TEXT_MUTED);

        top.add(lblJudul, BorderLayout.WEST);
        top.add(lblWaktu, BorderLayout.EAST);

        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillWrap.setOpaque(false);
        pillWrap.add(buatPillBadge(matkul, badgeColor));

        row.add(top, BorderLayout.NORTH);
        row.add(pillWrap, BorderLayout.SOUTH);
        return row;
    }

    private JPanel buatItemTransaksi(String deskripsi, String kategori, String tanggal, Color badgeColor) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(true);
        row.setBackground(BlueTheme.BLUE_SOFT);
        row.setBorder(new EmptyBorder(7, 12, 7, 12));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JLabel lblDesc = new JLabel(deskripsi);
        lblDesc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDesc.setForeground(BlueTheme.TEXT_DARK);
        left.add(lblDesc);
        left.add(buatPillBadge(kategori, badgeColor));

        JLabel lblTgl = new JLabel(tanggal);
        lblTgl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTgl.setForeground(BlueTheme.TEXT_MUTED);

        row.add(left, BorderLayout.WEST);
        row.add(lblTgl, BorderLayout.EAST);
        return row;
    }

    private JLabel buatPillBadge(String text, Color bg) {
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(new Font("Segoe UI", Font.BOLD, 10));
        pill.setForeground(Color.WHITE);
        pill.setBorder(new EmptyBorder(2, 8, 2, 8));
        return pill;
    }
}