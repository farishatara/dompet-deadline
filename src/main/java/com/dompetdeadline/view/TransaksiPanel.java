package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.service.CsvImporter;
import com.dompetdeadline.service.DompetService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class TransaksiPanel extends JPanel {
    private final DompetService service;
    private final Runnable onDataChanged;

    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField txtJumlah = new JTextField(12);
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final JComboBox<TugasItem> cbTugas = new JComboBox<>();
    private final JTextField txtCatatan = new JTextField(15);
    private final JButton btnSimpan = BlueTheme.primaryButton("Simpan");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = 0;

    private record TugasItem(Integer id, String label) {
        @Override public String toString() { return label; }
    }

    public TransaksiPanel(DompetService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(14, 14));
        setBackground(BlueTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(BlueTheme.BG_CARD);
        formCard.setBorder(BlueTheme.cardBorder());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        int row = 0;
        JLabel formTitle = new JLabel("Form Transaksi");
        formTitle.setFont(BlueTheme.FONT_SUBTITLE);
        formTitle.setForeground(BlueTheme.BLUE_PRIMARY);
        gbc.gridy = row++; formCard.add(formTitle, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Tanggal (YYYY-MM-DD):"), gbc);
        gbc.gridy = row++; formCard.add(txtTanggal, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Jumlah (Rp):"), gbc);
        gbc.gridy = row++; formCard.add(txtJumlah, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Kategori:"), gbc);
        gbc.gridy = row++; formCard.add(cbKategori, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Tugas Terkait (Opsional):"), gbc);
        gbc.gridy = row++; formCard.add(cbTugas, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Catatan:"), gbc);
        gbc.gridy = row++; formCard.add(txtCatatan, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setBackground(BlueTheme.BG_CARD);
        JButton btnReset = BlueTheme.secondaryButton("Reset");
        JButton btnHapus = BlueTheme.secondaryButton("Hapus");
        btnHapus.setForeground(BlueTheme.DANGER_RED);
        btnPanel.add(btnSimpan);
        btnPanel.add(btnReset);
        btnPanel.add(btnHapus);

        gbc.gridy = row; gbc.insets = new Insets(12, 4, 4, 4);
        formCard.add(btnPanel, gbc);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(BlueTheme.BG_CARD);
        rightPanel.setBorder(BlueTheme.cardBorder());

        JPanel topRight = new JPanel(new BorderLayout());
        topRight.setBackground(BlueTheme.BG_CARD);
        JLabel lblDaftar = new JLabel("Daftar Transaksi (Klik header kolom untuk mengurutkan)");
        lblDaftar.setFont(BlueTheme.FONT_SUBTITLE);
        lblDaftar.setForeground(BlueTheme.TEXT_DARK);

        JPanel csvBtnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        csvBtnGroup.setBackground(BlueTheme.BG_CARD);
        JButton btnImporCsv = BlueTheme.secondaryButton("Impor CSV");
        JButton btnCsv = BlueTheme.secondaryButton("Ekspor CSV");
        csvBtnGroup.add(btnImporCsv);
        csvBtnGroup.add(btnCsv);

        topRight.add(lblDaftar, BorderLayout.WEST);
        topRight.add(csvBtnGroup, BorderLayout.EAST);

        String[] cols = {"ID", "Tanggal", "Kategori", "Jenis", "Jumlah (Rp)", "Tugas Terkait", "Catatan"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        BlueTheme.styleTable(table);

        rightPanel.add(topRight, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnReset.addActionListener(e -> resetForm());
        btnHapus.addActionListener(e -> hapusTransaksi());
        btnImporCsv.addActionListener(e -> imporCsvAction());
        btnCsv.addActionListener(e -> eksporCsvAction());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                selectedId = (int) tableModel.getValueAt(r, 0);
                txtTanggal.setText(tableModel.getValueAt(r, 1).toString());
                txtJumlah.setText(tableModel.getValueAt(r, 4).toString().replaceAll("[^0-9]", ""));
                txtCatatan.setText(tableModel.getValueAt(r, 6).toString());
            }
        });
    }

    public JButton getDefaultButton() { return btnSimpan; }

    private void simpanTransaksi() {
        try {
            LocalDate tgl = LocalDate.parse(txtTanggal.getText().trim());
            long jumlah = Long.parseLong(txtJumlah.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();

            Kategori kat = (Kategori) cbKategori.getSelectedItem();
            if (kat == null) {
                JOptionPane.showMessageDialog(this, "Pilih kategori terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            TugasItem tItem = (TugasItem) cbTugas.getSelectedItem();
            Integer tugasId = tItem != null ? tItem.id() : null;

            Transaksi tr = new Transaksi(selectedId, tgl, jumlah, kat.getId(), tugasId, txtCatatan.getText().trim());
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    service.getRepo().saveTransaksi(tr);
                    return null;
                }
                @Override protected void done() {
                    resetForm();
                    onDataChanged.run();
                    JOptionPane.showMessageDialog(TransaksiPanel.this, "Transaksi berhasil disimpan!");
                }
            }.execute();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah. Gunakan format YYYY-MM-DD (contoh: 2026-11-30).", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah uang harus berupa angka bulat positif tanpa titik/koma.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTransaksi() {
        if (selectedId == 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi pada tabel yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus transaksi ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int idToDelete = selectedId;
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    service.getRepo().deleteTransaksi(idToDelete);
                    return null;
                }
                @Override protected void done() {
                    resetForm();
                    onDataChanged.run();
                }
            }.execute();
        }
    }

    private void imporCsvAction() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih File CSV Transaksi");
        fc.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileDipilih = fc.getSelectedFile();
            new SwingWorker<Integer, Void>() {
                @Override protected Integer doInBackground() throws Exception {
                    return CsvImporter.imporTransaksi(fileDipilih, service);
                }
                @Override protected void done() {
                    try {
                        int jumlah = get();
                        onDataChanged.run();
                        JOptionPane.showMessageDialog(TransaksiPanel.this,
                                "Berhasil mengimpor " + jumlah + " data transaksi!",
                                "Impor CSV Berhasil", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(TransaksiPanel.this,
                                "Gagal mengimpor CSV: " + ex.getMessage(),
                                "Error Impor CSV", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    private void eksporCsvAction() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("transaksi_dompet_deadline.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                var repo = service.getRepo();
                var katMap = new java.util.HashMap<Integer, Kategori>();
                for (Kategori k : repo.findAllKategori()) katMap.put(k.getId(), k);
                var tgsMap = new java.util.HashMap<Integer, Tugas>();
                for (Tugas t : repo.findAllTugas()) tgsMap.put(t.getId(), t);

                service.eksporCsv(fc.getSelectedFile(), repo.findAllTransaksi(), katMap, tgsMap);
                JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke CSV!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = 0;
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        txtCatatan.setText("");
        table.clearSelection();
    }

    public void updateData(List<Kategori> kategoriList, List<Tugas> tugasList, List<Transaksi> transaksiList, Map<Integer, Kategori> katMap, Map<Integer, Tugas> tugasMap) {
        cbKategori.removeAllItems();
        for (Kategori k : kategoriList) cbKategori.addItem(k);

        cbTugas.removeAllItems();
        cbTugas.addItem(new TugasItem(null, "Tidak ada (Pengeluaran Umum)"));
        for (Tugas t : tugasList) cbTugas.addItem(new TugasItem(t.getId(), t.getJudul()));

        tableModel.setRowCount(0);
        for (Transaksi tr : transaksiList) {
            Kategori k = katMap.get(tr.getKategoriId());
            Tugas tg = tr.getTugasId() != null ? tugasMap.get(tr.getTugasId()) : null;
            tableModel.addRow(new Object[]{
                    tr.getId(),
                    tr.getTanggal(),
                    k != null ? k.getNama() : "-",
                    k != null ? k.getJenis() : "-",
                    BlueTheme.formatRupiah(tr.getJumlah()),
                    tg != null ? tg.getJudul() : "-",
                    tr.getCatatan()
            });
        }
    }
}